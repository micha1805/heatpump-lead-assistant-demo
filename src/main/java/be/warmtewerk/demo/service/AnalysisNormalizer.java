package be.warmtewerk.demo.service;

import java.util.List;
import java.util.Locale;

import be.warmtewerk.demo.domain.QuoteAnalysis;

public final class AnalysisNormalizer {

    public static final String PREMIUM_URL = "https://www.vlaanderen.be/mijn-verbouwpremie";

    private AnalysisNormalizer() {
    }

    public static String language(String code) {
        return code != null && code.equalsIgnoreCase("fr") ? "fr" : "nl";
    }

    public static QuoteAnalysis sanitise(QuoteAnalysis raw, String language) {
        String lang = language(language);
        int score = raw == null || raw.seriousnessScore() == null
                ? 0
                : Math.clamp(raw.seriousnessScore(), 0, 100);
        String label = normaliseLabel(raw == null ? null : raw.seriousnessLabel(), score);
        String reply = raw == null || raw.customerReply() == null ? "" : raw.customerReply().trim();
        String why = raw == null ? "" : blank(raw.seriousnessJustification());
        if (why.isBlank()) {
            why = "fr".equals(lang)
                    ? "Pas de justification fournie."
                    : "Geen toelichting meegegeven.";
        }
        return new QuoteAnalysis(
                reply,
                clean(raw == null ? null : raw.keyFacts()),
                clean(raw == null ? null : raw.missingInfo()),
                score,
                label,
                why,
                ensurePremium(raw == null ? null : raw.premiumNote(), lang));
    }

    private static String normaliseLabel(String label, int score) {
        if (label != null) {
            String value = label.trim().toLowerCase(Locale.ROOT);
            if ("serious".equals(value) || "curious".equals(value)) {
                return value;
            }
        }
        return score >= 60 ? "serious" : "curious";
    }

    static String ensurePremium(String note, String language) {
        String text = note == null ? "" : note.trim();
        String lower = text.toLowerCase(Locale.ROOT);
        if (!lower.contains("indicat")) {
            String disclaimer = "fr".equals(language)
                    ? "Indicatif et non contraignant : ceci ne confirme ni un droit ni un montant. À vérifier sur la page officielle."
                    : "Indicatief en niet-bindend: dit bevestigt geen recht en geen bedrag. Nakijken op de officiële pagina.";
            text = disclaimer + (text.isEmpty() ? "" : " " + text);
        }
        if (!text.contains(PREMIUM_URL)) {
            text = (text + " " + PREMIUM_URL).trim();
        }
        return text;
    }

    private static List<String> clean(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .limit(8)
                .toList();
    }

    private static String blank(String value) {
        return value == null ? "" : value.trim();
    }
}
