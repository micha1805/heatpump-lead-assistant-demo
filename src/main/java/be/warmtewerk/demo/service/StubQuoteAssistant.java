package be.warmtewerk.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import be.warmtewerk.demo.domain.AnalysisOrigin;
import be.warmtewerk.demo.domain.Lead;
import be.warmtewerk.demo.domain.QuoteAnalysis;

/**
 * Canned replies for offline demos and for when a model call fails.
 * Looks for a few obvious clues in the message. It does not invent prices.
 */
public class StubQuoteAssistant implements QuoteAssistant {

    private static final Pattern SURFACE = Pattern.compile(
            "(\\d{2,4})\\s*(m²|m2|m\\^2|vierkante|mètres|metres)", Pattern.CASE_INSENSITIVE);
    private static final Pattern YEAR = Pattern.compile("\\b(19|20)\\d{2}\\b");

    private static final String[][] HOUSE = {
            {"halfopen", "halfopen bebouwing", "habitation semi-ouverte"},
            {"open bebouwing", "open bebouwing", "habitation ouverte"},
            {"4 faç", "open bebouwing", "maison 4 façades"},
            {"4 fac", "open bebouwing", "maison 4 façades"},
            {"3 faç", "halfopen bebouwing", "maison 3 façades"},
            {"3 fac", "halfopen bebouwing", "maison 3 façades"},
            {"rijwoning", "rijwoning", "maison de rangée"},
            {"rijhuis", "rijwoning", "maison de rangée"},
            {"appartement", "appartement", "appartement"},
            {"villa", "villa", "villa"},
            {"maison de rang", "rijwoning", "maison de rangée"},
            {"mitoyenne", "rijwoning", "maison mitoyenne"}
    };

    private static final String[][] HEATING = {
            {"stookolie", "stookolieketel", "chaudière au mazout"},
            {"mazout", "stookolieketel", "chaudière au mazout"},
            {"fioul", "stookolieketel", "chaudière au fioul"},
            {"gasketel", "gasketel", "chaudière au gaz"},
            {"chaudière au gaz", "gasketel", "chaudière au gaz"},
            {"chaudiere au gaz", "gasketel", "chaudière au gaz"},
            {"pellet", "pelletkachel", "poêle à pellets"},
            {"elektr", "elektrische verwarming", "chauffage électrique"},
            {"électr", "elektrische verwarming", "chauffage électrique"},
            {"gaz", "verwarming op gas", "chauffage au gaz"},
            {"gas", "verwarming op gas", "chauffage au gaz"}
    };

    private final LlmStatus status;

    public StubQuoteAssistant(LlmStatus status) {
        this.status = status;
    }

    @Override
    public LlmStatus status() {
        return status;
    }

    @Override
    public PreparedAnalysis analyse(Lead lead) {
        return new PreparedAnalysis(draftAnalysis(lead), AnalysisOrigin.OFFLINE);
    }

    @Override
    public PreparedFollowUp draftFollowUp(Lead lead, String visitSlotLabel) {
        return new PreparedFollowUp(draftFollowUpText(lead, visitSlotLabel), AnalysisOrigin.OFFLINE);
    }

    public QuoteAnalysis draftAnalysis(Lead lead) {
        String lang = AnalysisNormalizer.language(lead.getPreferredLanguage());
        String text = lead.getMessage() == null ? "" : lead.getMessage().toLowerCase(Locale.ROOT);
        String house = firstLabel(text, HOUSE, lang);
        String heating = firstLabel(text, HEATING, lang);
        String surface = surfaceFact(lead.getMessage(), lang);
        boolean year = mentionsYear(text);
        boolean budget = text.contains("budget") || text.contains("euro") || text.contains("€")
                || text.contains("prix") || text.contains("prijs");
        boolean photos = text.contains("foto") || text.contains("photo");

        int known = count(house != null, surface != null, year, heating != null, budget, photos);
        int score = 16 + known * 12;
        if (lead.getMessage() != null && lead.getMessage().length() > 160) {
            score += 6;
        }
        if (!lead.getPhone().isBlank()) {
            score += 4;
        }
        score = Math.clamp(score, 0, 100);
        String label = score >= 60 ? "serious" : "curious";

        List<String> facts = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        if ("fr".equals(lang)) {
            facts.add("Commune : " + lead.getMunicipality() + " (" + lead.getPostcode() + ")");
            addFact(facts, house, "Type de logement : " + house);
            addFact(facts, surface, surface);
            addFact(facts, year ? "year" : null, "Année ou période mentionnée");
            addFact(facts, heating, "Chauffage actuel : " + heating);
            addFact(facts, budget ? "budget" : null, "Le client indique lui-même un budget");
            addMissing(missing, house == null, "Type de logement (4 façades, 3 façades, maison de rangée ou appartement)");
            addMissing(missing, surface == null, "Surface habitable (m²)");
            addMissing(missing, !year, "Année de construction");
            addMissing(missing, heating == null, "Chauffage actuel");
            addMissing(missing, !budget, "Budget indicatif");
            addMissing(missing, !photos, "Photos de la chaudière ou de l'installation actuelle et de la maison");
        }
        else {
            facts.add("Gemeente: " + lead.getMunicipality() + " (" + lead.getPostcode() + ")");
            addFact(facts, house, "Type woning: " + house);
            addFact(facts, surface, surface);
            addFact(facts, year ? "year" : null, "Bouwjaar of periode vermeld");
            addFact(facts, heating, "Huidige verwarming: " + heating);
            addFact(facts, budget ? "budget" : null, "De klant noemt zelf een richtbudget");
            addMissing(missing, house == null, "Type woning (open, halfopen, rijwoning of appartement)");
            addMissing(missing, surface == null, "Bewoonbare oppervlakte (m²)");
            addMissing(missing, !year, "Bouwjaar");
            addMissing(missing, heating == null, "Huidige verwarming");
            addMissing(missing, !budget, "Richtbudget");
            addMissing(missing, !photos, "Foto's van de huidige ketel of installatie en van de woning");
        }

        String why = justification(lang, label, known);
        String reply = reply(lead, lang, facts, missing);
        String premium = premium(lang);
        return AnalysisNormalizer.sanitise(
                new QuoteAnalysis(reply, facts, missing, score, label, why, premium), lang);
    }

    public String draftFollowUpText(Lead lead, String visitSlotLabel) {
        String lang = AnalysisNormalizer.language(lead.getPreferredLanguage());
        List<String> missing = lead.getAnalysis() == null ? List.of() : lead.getAnalysis().missingInfo();
        String reminder = String.join("; ", missing.stream().limit(3).toList());
        if ("fr".equals(lang)) {
            String extra = reminder.isBlank()
                    ? "Si vous avez des photos de l'installation actuelle et de la maison, elles nous aident."
                    : "Il nous manque encore : " + reminder + ".";
            return """
                    Bonjour %s,

                    Nous n'avons pas encore eu de nouvelles au sujet de votre demande pour une pompe à chaleur à %s. Ce n'est pas grave si ce n'est pas urgent.

                    %s Nous pouvons passer le %s.

                    Bien à vous,
                    WarmteWerk Gent
                    """.formatted(lead.getName(), lead.getMunicipality(), extra, visitSlotLabel).trim();
        }
        String extra = reminder.isBlank()
                ? "Foto's van de huidige installatie en van de woning helpen ons verder."
                : "We missen nog: " + reminder + ".";
        return """
                Beste %s,

                We hebben nog niets gehoord over uw aanvraag voor een warmtepomp in %s. Geen probleem als het nog niet dringend is.

                %s We kunnen langskomen op %s.

                Met vriendelijke groeten,
                WarmteWerk Gent
                """.formatted(lead.getName(), lead.getMunicipality(), extra, visitSlotLabel).trim();
    }

    private static String reply(Lead lead, String lang, List<String> facts, List<String> missing) {
        String noted = facts.size() <= 1
                ? ""
                : ("fr".equals(lang)
                        ? "Nous avons déjà noté : " + String.join("; ", facts.subList(1, facts.size())) + ".\n\n"
                        : "We noteerden al: " + String.join("; ", facts.subList(1, facts.size())) + ".\n\n");
        if ("fr".equals(lang)) {
            String questions = missing.isEmpty()
                    ? "Nous avons assez d'éléments pour préparer une visite. Vous ne devez rien payer pour cette demande."
                    : "Pour préparer une offre utile, il nous manque encore :\n- " + String.join("\n- ", missing);
            return """
                    Bonjour %s,

                    Merci pour votre message au sujet d'une pompe à chaleur à %s (%s). Nous ne donnons pas de prix ferme avant d'avoir vu la situation.

                    %s%s

                    Bien à vous,
                    WarmteWerk Gent
                    """.formatted(lead.getName(), lead.getMunicipality(), lead.getPostcode(), noted, questions).trim();
        }
        String questions = missing.isEmpty()
                ? "We hebben genoeg om een bezoek voor te bereiden. Aan deze aanvraag hangt geen kost vast."
                : "Om een nuttige offerte te maken, missen we nog:\n- " + String.join("\n- ", missing);
        return """
                Beste %s,

                Bedankt voor uw bericht over een warmtepomp in %s (%s). We geven geen vaste prijs voor we de situatie kennen.

                %s%s

                Met vriendelijke groeten,
                WarmteWerk Gent
                """.formatted(lead.getName(), lead.getMunicipality(), lead.getPostcode(), noted, questions).trim();
    }

    private static String surfaceFact(String message, String lang) {
        if (message == null) {
            return null;
        }
        Matcher matcher = SURFACE.matcher(message);
        if (!matcher.find()) {
            return null;
        }
        String amount = matcher.group(1);
        return "fr".equals(lang)
                ? "Surface habitable : environ " + amount + " m²"
                : "Bewoonbare oppervlakte: ongeveer " + amount + " m²";
    }

    private static String premium(String lang) {
        if ("fr".equals(lang)) {
            return "Indicatif et non contraignant. Pour une pompe à chaleur dans un logement existant en Flandre, "
                    + "Mijn VerbouwPremie peut entrer en ligne de compte. Ceci ne confirme ni un droit ni un montant. "
                    + "Les conditions changent et sont à vérifier sur " + AnalysisNormalizer.PREMIUM_URL;
        }
        return "Indicatief en niet-bindend. Voor een warmtepomp in een bestaande woning in Vlaanderen komt "
                + "Mijn VerbouwPremie mogelijk in aanmerking. Dit bevestigt geen recht en geen bedrag. "
                + "Voorwaarden wijzigen en moeten nagekeken worden op " + AnalysisNormalizer.PREMIUM_URL;
    }

    private static String justification(String lang, String label, int known) {
        if ("fr".equals(lang)) {
            return "serious".equals(label)
                    ? "La demande contient déjà des éléments concrets (" + known + " des 6 points utiles)."
                    : "La demande reste vague ou incomplète (" + known + " des 6 points utiles).";
        }
        return "serious".equals(label)
                ? "De aanvraag bevat al concrete gegevens (" + known + " van 6 aandachtspunten)."
                : "De aanvraag is nog vaag of onvolledig (" + known + " van 6 aandachtspunten).";
    }

    private static boolean mentionsYear(String lower) {
        if (YEAR.matcher(lower).find()) {
            return true;
        }
        return lower.contains("jaren 60") || lower.contains("jaren 70") || lower.contains("jaren 80")
                || lower.contains("jaren 90") || lower.contains("années 60") || lower.contains("années 70")
                || lower.contains("années 80") || lower.contains("années 90")
                || lower.contains("annees 60") || lower.contains("annees 70")
                || lower.contains("annees 80") || lower.contains("annees 90");
    }

    private static String firstLabel(String lower, String[][] table, String lang) {
        int column = "fr".equals(lang) ? 2 : 1;
        for (String[] row : table) {
            if (hasTerm(lower, row[0])) {
                return row[column];
            }
        }
        return null;
    }

    /** Match a clue at a word start so "gaz" does not fire inside "magazijn". */
    private static boolean hasTerm(String lower, String term) {
        int from = 0;
        while (true) {
            int at = lower.indexOf(term, from);
            if (at < 0) {
                return false;
            }
            if (at == 0 || !Character.isLetter(lower.charAt(at - 1))) {
                return true;
            }
            from = at + 1;
        }
    }

    private static int count(boolean... flags) {
        int total = 0;
        for (boolean flag : flags) {
            if (flag) {
                total++;
            }
        }
        return total;
    }

    private static void addFact(List<String> facts, String present, String line) {
        if (present != null) {
            facts.add(line);
        }
    }

    private static void addMissing(List<String> missing, boolean absent, String line) {
        if (absent) {
            missing.add(line);
        }
    }
}
