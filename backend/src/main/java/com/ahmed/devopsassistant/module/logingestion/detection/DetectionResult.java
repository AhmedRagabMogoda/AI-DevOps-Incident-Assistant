package com.ahmed.devopsassistant.module.logingestion.detection;

import com.ahmed.devopsassistant.module.incident.entity.Severity;

/**
 * occurrenceCount is null unless a detector (e.g. RepeatedFailureDetector)
 * has an actual repeat count to report — IncidentCreateRequest treats a
 * null occurrenceCount as 1.
 */
public record DetectionResult(
        Severity severity,
        String title,
        String errorType,
        Integer occurrenceCount
) {
}
