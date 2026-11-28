package be.warmtewerk.demo.service;

import be.warmtewerk.demo.domain.AnalysisOrigin;
import be.warmtewerk.demo.domain.QuoteAnalysis;

public record PreparedAnalysis(QuoteAnalysis analysis, AnalysisOrigin origin) {
}
