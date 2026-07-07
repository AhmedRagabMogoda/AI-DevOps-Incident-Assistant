package com.ahmed.devopsassistant.module.incident.mapper;

import com.ahmed.devopsassistant.module.ai.dto.AiAnalysisResponse;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.incident.dto.IncidentEventResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.IncidentEvent;
import com.ahmed.devopsassistant.module.user.entity.User;
import org.springframework.stereotype.Component;

/**
 * Hand-written mapper (see MonitoredServiceMapper for the rationale over
 * MapStruct). Centralizes the null-safe "who acknowledged/resolved this"
 * flattening, plus (Phase 4) the AI analysis embed, so neither is duplicated
 * across every place an Incident is turned into a response.
 */
@Component
public class IncidentMapper {

    public IncidentResponse toResponse(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getService().getId(),
                incident.getService().getName(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getRawLogExcerpt(),
                incident.getErrorType(),
                incident.getOccurrenceCount(),
                userName(incident.getAcknowledgedBy()),
                userName(incident.getResolvedBy()),
                incident.getDetectedAt(),
                incident.getAcknowledgedAt(),
                incident.getResolvedAt(),
                incident.getCreatedAt(),
                toAiAnalysisResponse(incident.getAiAnalysis()));
    }

    public IncidentEventResponse toEventResponse(IncidentEvent event) {
        return new IncidentEventResponse(
                event.getId(),
                event.getEventType(),
                event.getDescription(),
                userName(event.getActor()),
                event.getCreatedAt());
    }

    private AiAnalysisResponse toAiAnalysisResponse(AiAnalysis analysis) {
        if (analysis == null) {
            return null;
        }
        return new AiAnalysisResponse(
                analysis.getRootCause(),
                analysis.getSummary(),
                analysis.getSuggestedSolution(),
                analysis.getConfidenceScore(),
                analysis.getClassification(),
                analysis.getAiStatus().name(),
                analysis.getAnalyzedAt());
    }

    private String userName(User user) {
        return user != null ? user.getFullName() : null;
    }
}
