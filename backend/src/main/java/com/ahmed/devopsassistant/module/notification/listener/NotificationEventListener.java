package com.ahmed.devopsassistant.module.notification.listener;

import com.ahmed.devopsassistant.common.metrics.IncidentMetricsRecorder;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.ai.repository.AiAnalysisRepository;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.incident.event.IncidentAnalyzedEvent;
import com.ahmed.devopsassistant.module.incident.repository.IncidentRepository;
import com.ahmed.devopsassistant.module.notification.entity.Notification;
import com.ahmed.devopsassistant.module.notification.entity.NotificationChannel;
import com.ahmed.devopsassistant.module.notification.entity.NotificationStatus;
import com.ahmed.devopsassistant.module.notification.repository.NotificationRepository;
import com.ahmed.devopsassistant.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to IncidentAnalyzedEvent (not IncidentCreatedEvent directly) so a
 * CRITICAL incident's email always includes whatever AI analysis finished
 * with — success or the graceful-degradation fallback — instead of racing
 * the AI call and sending "pending" emails that would need a follow-up.
 *
 * A send failure (bad SMTP credentials, network issue, etc.) is caught and
 * recorded as a FAILED Notification row rather than propagating — a
 * misconfigured mail server should never surface as a 500 anywhere, since
 * this runs entirely out-of-band from any HTTP request.
 *
 * Phase 5: records notifications.sent (tagged by status) for Grafana.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventListener {

    private final IncidentRepository incidentRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final IncidentMetricsRecorder metricsRecorder;

    @Async("aiAndNotificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional
    public void onIncidentAnalyzed(IncidentAnalyzedEvent event) {
        Incident incident = incidentRepository.findById(event.incidentId()).orElse(null);
        if (incident == null) {
            log.warn("Incident {} not found for notification (may have been deleted)", event.incidentId());
            return;
        }

        if (incident.getSeverity() != Severity.CRITICAL) {
            log.debug("Incident {} is not CRITICAL; skipping email notification", incident.getId());
            return;
        }

        AiAnalysis analysis = aiAnalysisRepository.findByIncidentId(incident.getId()).orElse(null);

        Notification notification = Notification.builder()
                .incident(incident)
                .channel(NotificationChannel.EMAIL)
                .build();

        try {
            notificationService.sendCriticalIncidentAlert(incident, analysis);
            notification.setStatus(NotificationStatus.SENT);
        } catch (Exception ex) {
            log.error("Failed to send critical incident email for incident {}: {}", incident.getId(), ex.getMessage());
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(ex.getMessage());
        }

        notificationRepository.save(notification);
        metricsRecorder.recordNotificationSent(notification.getStatus());
    }
}
