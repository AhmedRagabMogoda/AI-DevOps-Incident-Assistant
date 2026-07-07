package com.ahmed.devopsassistant.common.metrics;

import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.notification.entity.NotificationStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Centralizes custom business metrics (as opposed to Spring Boot's
 * auto-instrumented HTTP/JVM metrics) so metric names, tags, and
 * descriptions live in one place rather than scattered Micrometer calls
 * throughout the incident/AI/notification listeners.
 *
 * Exposed via /actuator/prometheus (see application.yml) and visualized in
 * the provisioned Grafana dashboard (infra/grafana/provisioning).
 */
@Component
@RequiredArgsConstructor
public class IncidentMetricsRecorder {

    private final MeterRegistry meterRegistry;

    public void recordIncidentCreated(Severity severity) {
        Counter.builder("incidents.created")
                .description("Number of incidents created")
                .tag("severity", severity.name())
                .register(meterRegistry)
                .increment();
    }

    public void recordAiAnalysisDuration(long durationMillis, boolean success) {
        Timer.builder("ai.analysis.duration")
                .description("Duration of AI analysis calls")
                .tag("outcome", success ? "success" : "failure")
                .register(meterRegistry)
                .record(durationMillis, TimeUnit.MILLISECONDS);
    }

    public void recordNotificationSent(NotificationStatus status) {
        Counter.builder("notifications.sent")
                .description("Number of notification delivery attempts")
                .tag("status", status.name())
                .register(meterRegistry)
                .increment();
    }
}
