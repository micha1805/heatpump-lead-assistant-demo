package be.warmtewerk.demo.service;

import be.warmtewerk.demo.domain.Lead;

public interface QuoteAssistant {

    LlmStatus status();

    PreparedAnalysis analyse(Lead lead);

    PreparedFollowUp draftFollowUp(Lead lead, String visitSlotLabel);
}
