package be.warmtewerk.demo.domain;

public enum AnalysisOrigin {
    /** Produced by the configured model. */
    LLM,
    /** Canned text because no API key is set. */
    OFFLINE,
    /** Canned text because the model call failed. */
    FALLBACK,
    /** Hand-written sample, loaded at startup. */
    SAMPLE
}
