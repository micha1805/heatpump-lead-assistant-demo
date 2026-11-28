package be.warmtewerk.demo.service;

public record LlmStatus(boolean live, String model, String baseUrl) {

    public LlmStatus offlineCopy() {
        return new LlmStatus(false, model, baseUrl);
    }
}
