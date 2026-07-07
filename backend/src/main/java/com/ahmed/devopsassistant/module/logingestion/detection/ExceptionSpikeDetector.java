package com.ahmed.devopsassistant.module.logingestion.detection;

import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import com.ahmed.devopsassistant.module.logingestion.dto.LogLevel;
import java.util.Optional;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * First link in the chain: any ERROR/FATAL log with a recognizable
 * exception pattern is an anomaly candidate. Severity is a simple keyword
 * heuristic — good enough for a hackathon demo; a production system would
 * likely feed this into a small classifier instead of a static pattern list.
 */
@Component
@Order(1)
public class ExceptionSpikeDetector implements AnomalyDetector {

    private static final Set<String> CRITICAL_PATTERNS = Set.of(
            "OutOfMemoryError", "StackOverflowError", "Database connection", "Connection refused", "Deadlock");
    private static final Set<String> HIGH_PATTERNS = Set.of(
            "NullPointerException", "Timeout", "IllegalStateException");

    @Override
    public Optional<DetectionResult> detect(LogEntryRequest entry) {
        if (entry.level() != LogLevel.ERROR && entry.level() != LogLevel.FATAL) {
            return Optional.empty();
        }

        String haystack = (entry.exceptionType() != null ? entry.exceptionType() : "") + " " + entry.message();

        Severity severity;
        if (CRITICAL_PATTERNS.stream().anyMatch(haystack::contains)) {
            severity = Severity.CRITICAL;
        } else if (HIGH_PATTERNS.stream().anyMatch(haystack::contains)) {
            severity = Severity.HIGH;
        } else {
            severity = Severity.MEDIUM;
        }

        String title = "Exception in " + entry.serviceName()
                + (entry.exceptionType() != null ? ": " + entry.exceptionType() : "");

        return Optional.of(new DetectionResult(severity, title, entry.exceptionType(), null));
    }
}
