package com.ahmed.devopsassistant.module.dashboard.service;

import com.ahmed.devopsassistant.module.dashboard.dto.IncidentStatsResponse;
import com.ahmed.devopsassistant.module.dashboard.dto.SystemHealthResponse;

public interface DashboardService {

    IncidentStatsResponse getSummary();

    SystemHealthResponse getSystemHealth();
}
