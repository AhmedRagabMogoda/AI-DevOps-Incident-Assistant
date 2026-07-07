package com.ahmed.devopsassistant.module.logingestion.controller;

import com.ahmed.devopsassistant.common.response.ApiResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import com.ahmed.devopsassistant.module.logingestion.service.LogIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ingestion endpoint for the "System" actor (SRS 1.5): a log-generator,
 * log shipper, or future Loki-polling scheduler posts individual log
 * events here, and each one runs through the anomaly detection chain.
 *
 * Currently requires the same JWT auth as every other endpoint. A
 * service-account / API-key auth path for machine-to-machine calls is a
 * reasonable Phase 7 hardening item, not implemented here to keep this
 * phase's scope focused on the detection logic itself.
 */
@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
@Tag(name = "Log Ingestion", description = "Receives application log events and runs anomaly detection")
public class LogIngestionController {

    private final LogIngestionService logIngestionService;

    @PostMapping("/ingest")
    @Operation(summary = "Ingest a log event", description = "Runs the entry through the detection chain; creates an incident if anomalous")
    public ResponseEntity<ApiResponse<IncidentResponse>> ingest(@Valid @RequestBody LogEntryRequest request) {
        return logIngestionService.ingest(request)
                .map(incident -> ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(incident)))
                .orElseGet(() -> ResponseEntity.ok(ApiResponse.success(null)));
    }
}
