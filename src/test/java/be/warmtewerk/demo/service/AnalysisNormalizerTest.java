package be.warmtewerk.demo.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import be.warmtewerk.demo.domain.QuoteAnalysis;

class AnalysisNormalizerTest {

    @Test
    void clampsScoreAndForcesIndicativePremiumNote() {
        QuoteAnalysis raw = new QuoteAnalysis(
                "Bonjour",
                Arrays.asList("  Maison  ", " ", null),
                null,
                140,
                "HOT",
                "  ",
                "Peut-être une prime");

        QuoteAnalysis clean = AnalysisNormalizer.sanitise(raw, "fr");

        assertThat(clean.seriousnessScore()).isEqualTo(100);
        assertThat(clean.seriousnessLabel()).isEqualTo("serious");
        assertThat(clean.keyFacts()).containsExactly("Maison");
        assertThat(clean.missingInfo()).isEmpty();
        assertThat(clean.premiumNote()).contains(AnalysisNormalizer.PREMIUM_URL);
        assertThat(clean.premiumNote().toLowerCase()).contains("indicatif");
        assertThat(clean.seriousnessJustification()).isNotBlank();
    }

    @Test
    void keepsExplicitCuriousLabel() {
        QuoteAnalysis raw = new QuoteAnalysis("Dag", List.of(), List.of(), 90, "curious", "Vaag.", "Indicatief. " + AnalysisNormalizer.PREMIUM_URL);
        QuoteAnalysis clean = AnalysisNormalizer.sanitise(raw, "nl");
        assertThat(clean.seriousnessLabel()).isEqualTo("curious");
        assertThat(clean.premiumNote()).startsWith("Indicatief");
    }
}
