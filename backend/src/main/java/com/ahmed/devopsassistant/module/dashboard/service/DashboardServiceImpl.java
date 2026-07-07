package com.ahmed.devopsassistant.module.dashboard.service;

import com.ahmed.devopsassistant.module.dashboard.dto.DailyCount;
import com.ahmed.devopsassistant.module.dashboard.dto.IncidentStatsResponse;
import com.ahmed.devopsassistant.module.dashboard.dto.SystemHealthResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.incident.mapper.IncidentMapper;
import com.ahmed.devopsassistant.module.incident.repository.IncidentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final int TREND_DAYS = 14;
    private static final String HTTP_TIMER_NAME = "http.server.requests";

    private final IncidentRepository incidentRepository;
    private final IncidentMapper incidentMapper;
    private final SystemHealthProvider systemHealthProvider;
    private final MeterRegistry meterRegistry;

    @Override
    public IncidentStatsResponse getSummary() {
        Map<Severity, Long> bySeverity = new EnumMap<>(Severity.class);
        for (Severity s : Severity.values()) {
            bySeverity.put(s, 0L);
        }
        for (Object[] row : incidentRepository.countGroupedBySeverity()) {
            bySeverity.put((Severity) row[0], (Long) row[1]);
        }

        Map<IncidentStatus, Long> byStatus = new EnumMap<>(IncidentStatus.class);
        for (IncidentStatus s : IncidentStatus.values()) {
            byStatus.put(s, 0L);
        }
        for (Object[] row : incidentRepository.countGroupedByStatus()) {
            byStatus.put((IncidentStatus) row[0], (Long) row[1]);
        }

        long total = bySeverity.values().stream().mapToLong(Long::longValue).sum();
        long criticalOpen = incidentRepository.countBySeverityAndStatusNot(Severity.CRITICAL, IncidentStatus.RESOLVED);

        List<IncidentResponse> recent = incidentRepository.findTop5ByOrderByDetectedAtDesc().stream()
                .map(incidentMapper::toResponse)
                .toList();

        return new IncidentStatsResponse(total, criticalOpen, bySeverity, byStatus, buildTrend(), recent);
    }

    private List<DailyCount> buildTrend() {
        Instant since = Instant.now().minus(Duration.ofDays(TREND_DAYS));
        List<Instant> detectedTimestamps = incidentRepository.findDetectedAtSince(since);

        // Seed every day in the window with 0 so the chart has no gaps for quiet days.
        Map<LocalDate, Long> counts = new TreeMap<>();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int i = 0; i < TREND_DAYS; i++) {
            counts.put(today.minusDays(i), 0L);
        }

        for (Instant ts : detectedTimestamps) {
            LocalDate day = ts.atZone(ZoneOffset.UTC).toLocalDate();
            counts.merge(day, 1L, Long::sum);
        }

        return counts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new DailyCount(e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public SystemHealthResponse getSystemHealth() {
        List<Timer> timers = meterRegistry.find(HTTP_TIMER_NAME).timers().stream().toList();

        long requestCount = (long) timers.stream().mapToDouble(Timer::count).sum();
        long errorCount = (long) meterRegistry.find(HTTP_TIMER_NAME).tag("outcome", "SERVER_ERROR")
                .timers().stream().mapToDouble(Timer::count).sum();

        double totalTimeMs = timers.stream().mapToDouble(t -> t.totalTime(TimeUnit.MILLISECONDS)).sum();
        double avgResponseTimeMs = requestCount > 0 ? totalTimeMs / requestCount : 0;
        double errorRatePercent = requestCount > 0 ? (errorCount / (double) requestCount) * 100 : 0;

        return new SystemHealthResponse(
                round2(systemHealthProvider.cpuUsagePercent()),
                round2(systemHealthProvider.heapUsedMb()),
                round2(systemHealthProvider.heapMaxMb()),
                systemHealthProvider.uptimeSeconds(),
                requestCount,
                errorCount,
                round2(errorRatePercent),
                round2(avgResponseTimeMs));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
