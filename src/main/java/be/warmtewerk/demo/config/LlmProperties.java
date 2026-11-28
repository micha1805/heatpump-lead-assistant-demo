package be.warmtewerk.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.llm")
public record LlmProperties(String apiKey, String baseUrl, String model) {

    public boolean enabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String resolvedBaseUrl() {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://api.x.ai";
        }
        String trimmed = baseUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    public String resolvedModel() {
        if (model == null || model.isBlank()) {
            return "grok-4.7";
        }
        return model.trim();
    }
}
