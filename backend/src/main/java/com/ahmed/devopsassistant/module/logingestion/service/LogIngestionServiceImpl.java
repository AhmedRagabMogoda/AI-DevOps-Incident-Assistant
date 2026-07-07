package com.ahmed.devopsassistant.module.logingestion.service;

import com.ahmed.devopsassistant.common.exception.ResourceNotFoundException;
import com.ahmed.devopsassistant.module.incident.dto.IncidentCreateRequest;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.service.IncidentService;
import com.ahmed.devopsassistant.module.logingestion.detection.AnomalyDetector;
import com.ahmed.devopsassistant.module.logingestion.detection.DetectionResult;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import com.ahmed.devopsassistant.module.service.entity.MonitoredService;
import com.ahmed.devopsassistant.module.service.repository.MonitoredServiceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Runs each ingested log entry through the ordered AnomalyDetector chain
 * and, on the first match, creates an Incident via IncidentService — the
 * same creation path a human uses via IncidentController, so every incident
 * (manual or auto-detected) goes through identical validation and event
 * publishing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LogIngestionServiceImpl implements LogIngestionService {

    // Spring injects this in ascending @Order: ExceptionSpikeDetector,
    // RepeatedFailureDetector, LatencyAnomalyDetector.
    private final List<AnomalyDetector> detectors;
    private final MonitoredServiceRepository monitoredServiceRepository;
    private final IncidentService incidentService;

    @Override
    public Optional<IncidentResponse> ingest(LogEntryRequest entry) {
        MonitoredService service = monitoredServiceRepository.findByName(entry.serviceName())
                .orElseThrow(() -> new ResourceNotFoundException("Service", entry.serviceName()));

        for (AnomalyDetector detector : detectors) {
            Optional<DetectionResult> detected = detector.detect(entry);
            if (detected.isPresent()) {
                DetectionResult detection = detected.get();

                IncidentCreateRequest request = new IncidentCreateRequest(
                        service.getId(),
                        detection.title(),
                        detection.severity(),
                        entry.message(),
                        detection.errorType(),
                        detection.occurrenceCount(),
                        entry.timestamp());

                IncidentResponse incident = incidentService.create(request);
                log.info("{} flagged an anomaly; created incident {}", detector.getClass().getSimpleName(), incident.id());
                return Optional.of(incident);
            }
        }

        return Optional.empty();
    }
}
