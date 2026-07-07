package com.ahmed.devopsassistant.module.ai.listener;

import com.ahmed.devopsassistant.common.metrics.IncidentMetricsRecorder;
import com.ahmed.devopsassistant.module.ai.dto.AiAnalysisResult;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.ai.entity.AiStatus;
import com.ahmed.devopsassistant.module.ai.repository.AiAnalysisRepository;
import com.ahmed.devopsassistant.module.ai.service.AiAnalysisService;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.event.IncidentAnalyzedEvent;
import com.ahmed.devopsassistant.module.incident.event.IncidentCreatedEvent;
import com.ahmed.devopsassistant.module.incident.repository.IncidentRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Reacts to IncidentCreatedEvent by running AI analysis in the background.
 *
 * @TransactionalEventListener(AFTER_COMMIT) instead of a plain @EventListener:
 * the incident row must actually be committed before this (async, different
 * thread) listener tries to read it, or it risks a race against the
 * publisher's own transaction. @Async moves the AI call off the request
 * thread; @Transactional here opens a fresh transaction to persist the
 * AiAnalysis update.
 *
 * Phase 5: records ai.analysis.duration (tagged success/failure) so AI
 * latency and failure rate are visible in Grafana.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiAnalysisEventListener {

    private final IncidentRepository incidentRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final AiAnalysisService aiAnalysisService;
    private final ApplicationEventPublisher eventPublisher;
    private final IncidentMetricsRecorder metricsRecorder;

    @Async("aiAndNotificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional
    public void onIncidentCreated(IncidentCreatedEvent event) {
        Incident incident = incidentRepository.findById(event.incidentId()).orElse(null);
        if (incident == null) {
            log.warn("Incident {} not found for AI analysis (may have been deleted)", event.incidentId());
            return;
        }

        AiAnalysis analysis = aiAnalysisRepository.findByIncidentId(incident.getId())
                .orElseGet(() -> AiAnalysis.builder().incident(incident).aiStatus(AiStatus.PENDING).build());

        long start = System.currentTimeMillis();
        boolean success;

        try {
            AiAnalysisResult result = aiAnalysisService.analyze(incident);
            analysis.setRootCause(result.rootCause());
            analysis.setSummary(result.summary());
            analysis.setSuggestedSolution(result.suggestedSolution());
            analysis.setConfidenceScore(result.confidenceScore());
            analysis.setClassification(result.classification());
            analysis.setAiStatus(AiStatus.COMPLETED);
            success = true;
        } catch (Exception ex) {
            log.warn("AI analysis failed for incident {}: {}", incident.getId(), ex.getMessage());
            analysis.setAiStatus(AiStatus.FAILED);
            analysis.setSummary("AI analysis could not be completed automatically. Manual investigation required.");
            success = false;
        }

        metricsRecorder.recordAiAnalysisDuration(System.currentTimeMillis() - start, success);

        analysis.setAnalyzedAt(Instant.now());
        aiAnalysisRepository.save(analysis);

        eventPublisher.publishEvent(new IncidentAnalyzedEvent(incident.getId()));
    }
}
