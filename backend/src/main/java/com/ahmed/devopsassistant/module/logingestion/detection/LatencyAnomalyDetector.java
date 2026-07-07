package com.ahmed.devopsassistant.module.logingestion.detection;

import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.logingestion.config.DetectionProperties;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Third link: flags a single log event that self-reports a response time
 * over the configured threshold. Runs last since latency alone is a softer
 * signal than an actual exception.
 */
@Component
@Order(3)
@RequiredArgsConstructor
public class LatencyAnomalyDetector implements AnomalyDetector {

    private final DetectionProperties properties;

    @Override
    public Optional<DetectionResult> detect(LogEntryRequest entry) {
        if (entry.responseTimeMs() == null || entry.responseTimeMs() < properties.getLatencyThresholdMs()) {
            return Optional.empty();
        }

        String title = "High latency in " + entry.serviceName() + " (" + entry.responseTimeMs() + "ms)";
        return Optional.of(new DetectionResult(Severity.MEDIUM, title, "HighLatency", null));
    }
}
