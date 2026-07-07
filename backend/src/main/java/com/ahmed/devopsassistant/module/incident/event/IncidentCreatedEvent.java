package com.ahmed.devopsassistant.module.incident.event;

import java.util.UUID;

/**
 * Published after an incident row is committed. Carries only the ID —
 * async listeners refetch the entity themselves rather than receiving a
 * potentially-detached JPA entity across a thread boundary.
 */
public record IncidentCreatedEvent(UUID incidentId) {
}
