package com.ahmed.devopsassistant.module.ai.dto;

import java.time.Instant;

/** Embedded inside IncidentResponse so incident detail includes AI insight in one call. */
public record AiAnalysisResponse(
        String rootCause,
        String summary,
        String suggestedSolution,
        Double confidenceScore,
        String classification,
        String aiStatus,
        Instant analyzedAt
) {
}
