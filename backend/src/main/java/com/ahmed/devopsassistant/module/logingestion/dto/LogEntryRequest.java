package com.ahmed.devopsassistant.module.logingestion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * A single ingested log event. Sent by the demo log-generator (or a real
 * app's log shipper) and run through the anomaly detection chain.
 */
public record LogEntryRequest(

        @NotBlank(message = "Service name is required")
        String serviceName,

        @NotNull(message = "Log level is required")
        LogLevel level,

        @NotBlank(message = "Message is required")
        String message,

        String exceptionType,

        Long responseTimeMs,

        Instant timestamp
) {
}
