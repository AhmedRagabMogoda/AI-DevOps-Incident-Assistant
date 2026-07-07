package com.ahmed.devopsassistant.module.dashboard.dto;

public record SystemHealthResponse(
        double cpuUsagePercent,
        double memoryUsedMb,
        double memoryMaxMb,
        long uptimeSeconds,
        long requestCount,
        long errorCount,
        double errorRatePercent,
        double avgResponseTimeMs
) {
}
