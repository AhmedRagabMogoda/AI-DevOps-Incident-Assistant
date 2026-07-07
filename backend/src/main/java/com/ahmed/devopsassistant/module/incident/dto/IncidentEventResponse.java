package com.ahmed.devopsassistant.module.incident.dto;

import com.ahmed.devopsassistant.module.incident.entity.IncidentEventType;
import java.time.Instant;
import java.util.UUID;

public record IncidentEventResponse(
        UUID id,
        IncidentEventType eventType,
        String description,
        String actorName,
        Instant createdAt
) {
}
