package com.ahmed.devopsassistant.module.service.dto;

import java.time.Instant;
import java.util.UUID;

public record MonitoredServiceResponse(
        UUID id,
        String name,
        String environment,
        Instant createdAt
) {
}
