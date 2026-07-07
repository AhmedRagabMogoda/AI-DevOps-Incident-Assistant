package com.ahmed.devopsassistant.module.logingestion.detection;

import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.logingestion.config.DetectionProperties;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import com.ahmed.devopsassistant.module.logingestion.dto.LogLevel;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Second link: flags a service+error-type combination that recurs past a
 * threshold within a sliding window, even if no single occurrence is
 * individually severe (e.g. repeated WARN-level retries indicating a
 * degrading dependency).
 */
@Component
@Order(2)
@RequiredArgsConstructor
public class RepeatedFailureDetector implements AnomalyDetector {

    private final FailureOccurrenceTracker tracker;
    private final DetectionProperties properties;

    @Override
    public Optional<DetectionResult> detect(LogEntryRequest entry) {
        if (entry.level() != LogLevel.ERROR && entry.level() != LogLevel.WARN) {
            return Optional.empty();
        }

        String key = entry.serviceName() + "::" + (entry.exceptionType() != null ? entry.exceptionType() : "generic-error");
        int count = tracker.recordAndCount(key, Duration.ofMinutes(properties.getRepeatedFailureWindowMinutes()));

        if (count < properties.getRepeatedFailureThreshold()) {
            return Optional.empty();
        }

        String title = "Repeated failures in " + entry.serviceName() + " (" + count + " occurrences)";
        return Optional.of(new DetectionResult(Severity.HIGH, title, entry.exceptionType(), count));
    }
}
