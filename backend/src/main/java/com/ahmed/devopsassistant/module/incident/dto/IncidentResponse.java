package com.ahmed.devopsassistant.module.incident.dto;

import com.ahmed.devopsassistant.module.ai.dto.AiAnalysisResponse;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        UUID serviceId,
        String serviceName,
        String title,
        Severity severity,
        IncidentStatus status,
        String rawLogExcerpt,
        String errorType,
        int occurrenceCount,
        String acknowledgedByName,
        String resolvedByName,
        Instant detectedAt,
        Instant acknowledgedAt,
        Instant resolvedAt,
        Instant createdAt,
        AiAnalysisResponse aiAnalysis
) {
}
