package com.ahmed.devopsassistant.module.dashboard.dto;

import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import java.util.List;
import java.util.Map;

public record IncidentStatsResponse(
        long totalIncidents,
        long criticalOpenCount,
        Map<Severity, Long> countBySeverity,
        Map<IncidentStatus, Long> countByStatus,
        List<DailyCount> trend,
        List<IncidentResponse> recentIncidents
) {
}
