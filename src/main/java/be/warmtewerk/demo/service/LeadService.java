package be.warmtewerk.demo.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import be.warmtewerk.demo.domain.FollowUpDraft;
import be.warmtewerk.demo.domain.Lead;
import be.warmtewerk.demo.domain.LeadStatus;
import be.warmtewerk.demo.domain.VisitSlot;
import be.warmtewerk.demo.repo.LeadRepository;
import be.warmtewerk.demo.web.QuoteForm;

@Service
public class LeadService {

    private final LeadRepository repository;
    private final QuoteAssistant assistant;
    private final VisitCalendar calendar;
    private final Clock clock;

    public LeadService(LeadRepository repository, QuoteAssistant assistant, VisitCalendar calendar, Clock clock) {
        this.repository = repository;
        this.assistant = assistant;
        this.calendar = calendar;
        this.clock = clock;
    }

    /**
     * Stores the request and drafts a reply. Nothing is emailed.
     */
    public Lead submit(QuoteForm form) {
        Lead lead = new Lead(
                UUID.randomUUID(),
                form.getName().trim(),
                form.getEmail().trim(),
                form.getPhone() == null ? "" : form.getPhone().trim(),
                form.getPostcode().trim(),
                form.getMunicipality().trim(),
                form.getMessage().trim(),
                AnalysisNormalizer.language(form.getPreferredLanguage()),
                Instant.now(clock),
                false);
        PreparedAnalysis prepared = assistant.analyse(lead);
        lead.setAnalysis(prepared.analysis());
        lead.setAnalysisOrigin(prepared.origin());
        lead.setStatus(LeadStatus.NEW);
        repository.save(lead);
        return lead;
    }

    /**
     * Drafts a follow-up and reserves the next fake weekday slot.
     * A second call keeps the same draft. Nothing is emailed or booked for real.
     */
    public Lead draftFollowUp(UUID id) {
        Lead lead = get(id);
        if (lead.getFollowUp() != null) {
            return lead;
        }
        VisitSlot slot = calendar.bookNext();
        String label = slot.label(lead.getPreferredLanguage());
        PreparedFollowUp prepared = assistant.draftFollowUp(lead, label);
        lead.setFollowUp(new FollowUpDraft(prepared.message(), slot, prepared.origin()));
        lead.setStatus(LeadStatus.FOLLOW_UP_DRAFTED);
        repository.save(lead);
        return lead;
    }

    public Lead get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new LeadNotFoundException(id));
    }

    public List<Lead> all() {
        return repository.findAllNewestFirst();
    }
}
