package com.ahmed.devopsassistant.module.incident.event;

import java.util.UUID;

/**
 * Published after AI analysis for an incident completes (successfully or
 * not). The notification listener reacts to this rather than to
 * IncidentCreatedEvent directly, so a CRITICAL incident's email always
 * includes whatever AI analysis is available instead of racing it.
 */
public record IncidentAnalyzedEvent(UUID incidentId) {
}
