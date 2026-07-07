package com.ahmed.devopsassistant.module.incident.controller;

import com.ahmed.devopsassistant.common.response.ApiResponse;
import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentCreateRequest;
import com.ahmed.devopsassistant.module.incident.dto.IncidentEventResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.incident.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
@Tag(name = "Incidents", description = "Incident creation, lifecycle, search, and timeline")
public class IncidentController {

    private final IncidentService incidentService;

    @GetMapping
    @Operation(summary = "List incidents", description = "Paginated, filterable by severity/status/service/date range/free-text search")
    public ResponseEntity<ApiResponse<PageResponse<IncidentResponse>>> list(
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) UUID serviceId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "detectedAt") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.success(
                incidentService.list(severity, status, serviceId, from, to, q, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get incident detail")
    public ResponseEntity<ApiResponse<IncidentResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getById(id)));
    }

    @GetMapping("/{id}/timeline")
    @Operation(summary = "Get incident timeline", description = "Full audit trail: created, acknowledged, resolved, etc.")
    public ResponseEntity<ApiResponse<List<IncidentEventResponse>>> getTimeline(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getTimeline(id)));
    }

    @PostMapping
    @Operation(summary = "Create an incident", description = "Used by the log-detection pipeline (Phase 4) and available for manual creation")
    public ResponseEntity<ApiResponse<IncidentResponse>> create(@Valid @RequestBody IncidentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(incidentService.create(request)));
    }

    @PatchMapping("/{id}/acknowledge")
    @Operation(summary = "Acknowledge an incident")
    public ResponseEntity<ApiResponse<IncidentResponse>> acknowledge(@PathVariable UUID id,
                                                                      @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.acknowledge(id, principal.getUsername())));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Resolve an incident")
    public ResponseEntity<ApiResponse<IncidentResponse>> resolve(@PathVariable UUID id,
                                                                  @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.resolve(id, principal.getUsername())));
    }
}
