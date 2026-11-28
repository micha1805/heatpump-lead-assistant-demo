package be.warmtewerk.demo.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FollowUpMessage(
        @JsonPropertyDescription("Follow-up message in the customer's language. Plain text. Include the visit slot exactly as given. Do not say the message was sent.")
        String message
) {
}
