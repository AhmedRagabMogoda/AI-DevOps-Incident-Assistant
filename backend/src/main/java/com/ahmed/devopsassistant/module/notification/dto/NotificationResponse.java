package com.ahmed.devopsassistant.module.notification.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID incidentId,
        String incidentTitle,
        String channel,
        String status,
        String errorMessage,
        Instant sentAt
) {
}
