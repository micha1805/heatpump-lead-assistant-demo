package be.warmtewerk.demo.domain;

import java.time.Instant;
import java.util.UUID;

public class Lead {

    private final UUID id;
    private final String name;
    private final String email;
    private final String phone;
    private final String postcode;
    private final String municipality;
    private final String message;
    private final String preferredLanguage;
    private final Instant receivedAt;
    private final boolean sample;

    private LeadStatus status = LeadStatus.NEW;
    private QuoteAnalysis analysis;
    private AnalysisOrigin analysisOrigin;
    private FollowUpDraft followUp;

    public Lead(UUID id, String name, String email, String phone, String postcode, String municipality,
            String message, String preferredLanguage, Instant receivedAt, boolean sample) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone == null ? "" : phone;
        this.postcode = postcode;
        this.municipality = municipality;
        this.message = message;
        this.preferredLanguage = preferredLanguage;
        this.receivedAt = receivedAt;
        this.sample = sample;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPostcode() {
        return postcode;
    }

    public String getMunicipality() {
        return municipality;
    }

    public String getMessage() {
        return message;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public boolean isSample() {
        return sample;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public QuoteAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(QuoteAnalysis analysis) {
        this.analysis = analysis;
    }

    public AnalysisOrigin getAnalysisOrigin() {
        return analysisOrigin;
    }

    public void setAnalysisOrigin(AnalysisOrigin analysisOrigin) {
        this.analysisOrigin = analysisOrigin;
    }

    public FollowUpDraft getFollowUp() {
        return followUp;
    }

    public void setFollowUp(FollowUpDraft followUp) {
        this.followUp = followUp;
    }
}
