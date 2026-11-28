package be.warmtewerk.demo.domain;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * Structured model output for one quote request. Contractor-facing fields and
 * the customer reply are both in the customer's language. {@code seriousnessLabel}
 * stays {@code serious} or {@code curious}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record QuoteAnalysis(
        @JsonPropertyDescription("Polite reply to the customer, in the customer's language only. Ask only qualifying questions that are still missing.")
        String customerReply,
        @JsonPropertyDescription("Short facts the customer actually stated. Do not invent any.")
        List<String> keyFacts,
        @JsonPropertyDescription("Qualifying points that are still missing, as short bullets.")
        List<String> missingInfo,
        @JsonPropertyDescription("Integer from 0 to 100. Higher means a more concrete project.")
        Integer seriousnessScore,
        @JsonPropertyDescription("Exactly serious or curious.")
        String seriousnessLabel,
        @JsonPropertyDescription("One sentence explaining the score, in the customer's language.")
        String seriousnessJustification,
        @JsonPropertyDescription("Indicative, non-binding note on Flemish renovation premiums, especially Mijn VerbouwPremie. Include the official URL. Do not state euro amounts as fact.")
        String premiumNote
) {
}
