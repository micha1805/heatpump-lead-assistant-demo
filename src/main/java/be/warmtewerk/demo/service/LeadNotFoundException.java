package be.warmtewerk.demo.service;

import java.util.UUID;

public class LeadNotFoundException extends RuntimeException {

    public LeadNotFoundException(UUID id) {
        super("No lead " + id);
    }
}
