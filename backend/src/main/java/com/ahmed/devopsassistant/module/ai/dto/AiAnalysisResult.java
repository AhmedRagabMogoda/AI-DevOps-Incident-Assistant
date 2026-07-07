package com.ahmed.devopsassistant.module.ai.dto;

/** Parsed, provider-agnostic result of an AI analysis call. */
public record AiAnalysisResult(
        String rootCause,
        String summary,
        String suggestedSolution,
        double confidenceScore,
        String classification
) {
}
