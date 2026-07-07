package com.ahmed.devopsassistant.module.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MonitoredServiceCreateRequest(

        @NotBlank(message = "Service name is required")
        @Size(max = 255, message = "Service name must not exceed 255 characters")
        String name,

        @NotBlank(message = "Environment is required")
        @Size(max = 50, message = "Environment must not exceed 50 characters")
        String environment
) {
}
