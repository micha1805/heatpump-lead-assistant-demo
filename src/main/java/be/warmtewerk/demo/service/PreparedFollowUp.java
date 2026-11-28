package be.warmtewerk.demo.service;

import be.warmtewerk.demo.domain.AnalysisOrigin;

public record PreparedFollowUp(String message, AnalysisOrigin origin) {
}
