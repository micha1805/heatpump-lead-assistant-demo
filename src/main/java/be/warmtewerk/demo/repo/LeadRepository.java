package be.warmtewerk.demo.repo;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import be.warmtewerk.demo.domain.Lead;

/**
 * Process-local store. Leads disappear when the application stops.
 */
@Repository
public class LeadRepository {

    private final ConcurrentMap<UUID, Lead> leads = new ConcurrentHashMap<>();

    public void save(Lead lead) {
        leads.put(lead.getId(), lead);
    }

    public Optional<Lead> findById(UUID id) {
        return Optional.ofNullable(leads.get(id));
    }

    public List<Lead> findAllNewestFirst() {
        return leads.values().stream()
                .sorted(Comparator.comparing(Lead::getReceivedAt).reversed())
                .toList();
    }

    public boolean isEmpty() {
        return leads.isEmpty();
    }
}
