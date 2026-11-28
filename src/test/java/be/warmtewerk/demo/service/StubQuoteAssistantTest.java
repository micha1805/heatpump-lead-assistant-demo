package be.warmtewerk.demo.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import be.warmtewerk.demo.domain.Lead;
import be.warmtewerk.demo.domain.QuoteAnalysis;

class StubQuoteAssistantTest {

    private final StubQuoteAssistant assistant = new StubQuoteAssistant(new LlmStatus(false, "grok-4.7", "https://api.x.ai"));

    @Test
    void vagueFrenchRequestStaysCuriousAndAsksWhatIsMissing() {
        Lead lead = lead("fr", "Camille Fictif", "",
                "Bonjour, est-ce qu'une pompe à chaleur serait intéressante pour notre maison ?");

        QuoteAnalysis analysis = assistant.draftAnalysis(lead);

        assertThat(analysis.seriousnessLabel()).isEqualTo("curious");
        assertThat(analysis.seriousnessScore()).isLessThan(60);
        assertThat(analysis.customerReply()).contains("Bonjour Camille Fictif");
        assertThat(analysis.missingInfo()).anyMatch(item -> item.contains("Surface"));
        assertThat(analysis.missingInfo()).anyMatch(item -> item.toLowerCase().contains("budget"));
        assertThat(analysis.premiumNote()).contains(AnalysisNormalizer.PREMIUM_URL);
        assertThat(analysis.premiumNote().toLowerCase()).contains("indicatif");
        assertThat(analysis.customerReply()).doesNotContain("€");
    }

    @Test
    void concreteDutchRequestIsSeriousAndDoesNotReaskKnownFacts() {
        Lead lead = lead("nl", "Nora Niemand", "0400 00 00 01",
                "Wij willen onze gasketel uit 2012 vervangen. Halfopen bebouwing, ongeveer 160 m², bouwjaar 1998. "
                        + "Budget rond 15.000 euro, dat is ons eigen richtcijfer. Wanneer kunnen jullie langskomen om dit te bekijken?");

        QuoteAnalysis analysis = assistant.draftAnalysis(lead);

        assertThat(analysis.seriousnessLabel()).isEqualTo("serious");
        assertThat(analysis.customerReply()).contains("Beste Nora Niemand");
        assertThat(analysis.customerReply()).contains("160");
        assertThat(analysis.customerReply()).contains("gasketel");
        assertThat(analysis.missingInfo()).noneMatch(item -> item.contains("Type woning"));
        assertThat(analysis.missingInfo()).anyMatch(item -> item.contains("Foto"));
        assertThat(analysis.keyFacts()).anyMatch(item -> item.contains("halfopen"));
        assertThat(analysis.keyFacts()).anyMatch(item -> item.contains("160"));
        assertThat(analysis.premiumNote().toLowerCase()).contains("indicatief");
    }

    private static Lead lead(String language, String name, String phone, String message) {
        return new Lead(UUID.randomUUID(), name, "person@example.test", phone, "9000", "Gent",
                message, language, Instant.parse("2026-11-28T10:00:00Z"), false);
    }
}
