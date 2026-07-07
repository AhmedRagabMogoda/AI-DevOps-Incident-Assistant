package com.ahmed.devopsassistant.module.dashboard.controller;

import com.ahmed.devopsassistant.common.response.ApiResponse;
import com.ahmed.devopsassistant.module.dashboard.dto.IncidentStatsResponse;
import com.ahmed.devopsassistant.module.dashboard.dto.SystemHealthResponse;
import com.ahmed.devopsassistant.module.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregate incident statistics and live system health")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Incident statistics summary",
            description = "Counts by severity/status, 14-day trend, and the 5 most recent incidents")
    public ResponseEntity<ApiResponse<IncidentStatsResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary()));
    }

    @GetMapping("/health")
    @Operation(summary = "Live system health snapshot",
            description = "CPU, memory, uptime, and HTTP request/error rates")
    public ResponseEntity<ApiResponse<SystemHealthResponse>> getHealth() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSystemHealth()));
    }
}
