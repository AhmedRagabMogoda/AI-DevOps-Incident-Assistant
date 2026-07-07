package com.ahmed.devopsassistant.module.incident.dto;

import com.ahmed.devopsassistant.module.incident.entity.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.UUID;

/**
 * Used both by an authenticated caller creating an incident manually and —
 * from Phase 4 onward — by the internal log-detection pipeline. detectedAt
 * and occurrenceCount are optional: null means "now" and "1" respectively.
 */
public record IncidentCreateRequest(

        @NotNull(message = "Service ID is required")
        UUID serviceId,

        @NotBlank(message = "Title is required")
        String title,

        @NotNull(message = "Severity is required")
        Severity severity,

        String rawLogExcerpt,

        String errorType,

        @Positive(message = "Occurrence count must be positive")
        Integer occurrenceCount,

        Instant detectedAt
) {
}
