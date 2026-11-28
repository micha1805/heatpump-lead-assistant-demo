package be.warmtewerk.demo.service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import be.warmtewerk.demo.domain.AnalysisOrigin;
import be.warmtewerk.demo.domain.Lead;
import be.warmtewerk.demo.domain.LeadStatus;
import be.warmtewerk.demo.domain.QuoteAnalysis;
import be.warmtewerk.demo.repo.LeadRepository;

/**
 * Three obviously fictional leads so the dashboard is not empty.
 * Names, phones and example.test addresses are made up.
 */
@Component
public class SampleLeadSeeder implements ApplicationRunner {

    private final LeadRepository repository;
    private final Clock clock;

    public SampleLeadSeeder(LeadRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.isEmpty()) {
            return;
        }
        Instant now = Instant.now(clock);
        repository.save(sample(
                "Nora Niemand",
                "nora.niemand@example.test",
                "0400 00 00 01",
                "9000",
                "Sint-Amandsberg",
                "nl",
                """
                        Goedemiddag, wij willen onze gasketel uit 2012 laten vervangen door een warmtepomp. \
                        Het gaat om een halfopen bebouwing in Sint-Amandsberg, ongeveer 160 m², bouwjaar 1998. \
                        We denken aan een budget rond 15.000 euro, maar dat is ons eigen richtcijfer. \
                        Wanneer kunnen jullie eens komen kijken?""",
                now.minus(26, ChronoUnit.HOURS),
                new QuoteAnalysis(
                        """
                                Beste Nora Niemand,

                                Bedankt voor uw aanvraag. Een halfopen bebouwing van ongeveer 160 m² uit 1998, met een gasketel uit 2012, is een duidelijk vertrekpunt voor een warmtepomp in Sint-Amandsberg.

                                Om de offerte juist te maken, ontvangen we graag nog foto's van de huidige ketel of installatie en van de woning (de gevel en, als het kan, de technische ruimte).

                                Met vriendelijke groeten,
                                WarmteWerk Gent""",
                        List.of(
                                "Halfopen bebouwing in Sint-Amandsberg (9000)",
                                "Ongeveer 160 m², bouwjaar 1998",
                                "Gasketel uit 2012, aan vervanging toe",
                                "De klant noemt zelf een richtbudget van ongeveer 15.000 euro"),
                        List.of("Foto's van de huidige ketel of installatie en van de woning"),
                        86,
                        "serious",
                        "Concrete vervanging, met woningtype, oppervlakte, bouwjaar en een eigen richtbudget. Alleen foto's ontbreken nog.",
                        premiumNl())));
        repository.save(sample(
                "Camille Fictif",
                "camille.fictif@example.test",
                "",
                "9050",
                "Gentbrugge",
                "fr",
                """
                        Bonjour, je me demande si une pompe à chaleur serait intéressante pour notre maison \
                        à Gentbrugge. Pouvez-vous me donner une idée de prix ? Merci d'avance.""",
                now.minus(5, ChronoUnit.HOURS),
                new QuoteAnalysis(
                        """
                                Bonjour Camille Fictif,

                                Merci pour votre message. Nous regardons volontiers si une pompe à chaleur convient à votre maison à Gentbrugge. Nous ne donnons pas de prix ferme avant de connaître le bâtiment.

                                Pour avancer, il nous manque encore :
                                - le type de logement (4 façades, 3 façades, maison de rangée ou appartement)
                                - la surface habitable (m²)
                                - l'année de construction
                                - le chauffage actuel
                                - un budget indicatif
                                - des photos de la chaudière ou de l'installation actuelle et de la maison

                                Bien à vous,
                                WarmteWerk Gent""",
                        List.of(
                                "Maison à Gentbrugge (9050)",
                                "Souhaite une idée de prix pour une pompe à chaleur"),
                        List.of(
                                "Type de logement",
                                "Surface habitable (m²)",
                                "Année de construction",
                                "Chauffage actuel",
                                "Budget indicatif",
                                "Photos de l'installation actuelle et de la maison"),
                        28,
                        "curious",
                        "Demande de prix générale, sans caractéristiques du bâtiment.",
                        premiumFr())));
        repository.save(sample(
                "Piet Proef",
                "piet.proef@example.test",
                "0400 00 00 02",
                "9030",
                "Mariakerke",
                "nl",
                """
                        Onze stookolieketel is versleten en moet eruit. Rijwoning in Mariakerke. \
                        Het bouwjaar ken ik niet precies, ergens in de jaren 70. Graag een offerte voor een warmtepomp.""",
                now.minus(40, ChronoUnit.MINUTES),
                new QuoteAnalysis(
                        """
                                Beste Piet Proef,

                                Bedankt voor uw bericht. Een versleten stookolieketel in een rijwoning in Mariakerke is een duidelijke aanleiding. Een vast bedrag kunnen we nog niet geven.

                                Om de offerte te richten, hebben we nog dit nodig:
                                - het exacte bouwjaar (u vermeldt de jaren 70)
                                - de bewoonbare oppervlakte (m²)
                                - een richtbudget
                                - foto's van de huidige ketel en van de woning

                                Met vriendelijke groeten,
                                WarmteWerk Gent""",
                        List.of(
                                "Rijwoning in Mariakerke (9030)",
                                "Stookolieketel aan vervanging toe",
                                "Bouwjaar alleen bij benadering (jaren 70)"),
                        List.of(
                                "Exact bouwjaar",
                                "Bewoonbare oppervlakte (m²)",
                                "Richtbudget",
                                "Foto's van de ketel en van de woning"),
                        58,
                        "curious",
                        "Duidelijke vervangingswens, maar oppervlakte, exact bouwjaar, budget en foto's ontbreken nog.",
                        premiumNl())));
    }

    private static Lead sample(String name, String email, String phone, String postcode, String municipality,
            String language, String message, Instant receivedAt, QuoteAnalysis analysis) {
        Lead lead = new Lead(UUID.randomUUID(), name, email, phone, postcode, municipality,
                message.trim(), language, receivedAt, true);
        lead.setStatus(LeadStatus.NEW);
        lead.setAnalysisOrigin(AnalysisOrigin.SAMPLE);
        lead.setAnalysis(AnalysisNormalizer.sanitise(analysis, language));
        return lead;
    }

    private static String premiumNl() {
        return "Indicatief en niet-bindend. Voor een warmtepomp in een bestaande woning in Vlaanderen komt "
                + "Mijn VerbouwPremie mogelijk in aanmerking. Dit bevestigt geen recht en geen bedrag. "
                + "Voorwaarden en eventuele bedragen moeten nagekeken worden op " + AnalysisNormalizer.PREMIUM_URL;
    }

    private static String premiumFr() {
        return "Indicatif et non contraignant. Pour une pompe à chaleur dans un logement existant en Flandre, "
                + "Mijn VerbouwPremie peut entrer en ligne de compte. Ceci ne confirme ni un droit ni un montant. "
                + "Les conditions et les éventuels montants sont à vérifier sur " + AnalysisNormalizer.PREMIUM_URL;
    }
}
