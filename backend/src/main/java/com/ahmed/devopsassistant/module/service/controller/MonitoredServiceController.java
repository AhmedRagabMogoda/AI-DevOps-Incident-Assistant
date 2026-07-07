package com.ahmed.devopsassistant.module.service.controller;

import com.ahmed.devopsassistant.common.response.ApiResponse;
import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceCreateRequest;
import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceResponse;
import com.ahmed.devopsassistant.module.service.service.MonitoredServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Tag(name = "Monitored Services", description = "Applications/services being monitored for incidents")
public class MonitoredServiceController {

    private final MonitoredServiceService monitoredServiceService;

    @GetMapping
    @Operation(summary = "List monitored services")
    public ResponseEntity<ApiResponse<List<MonitoredServiceResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.success(monitoredServiceService.listAll()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new monitored service", description = "Admin-only: adds a service that incidents can be attributed to")
    public ResponseEntity<ApiResponse<MonitoredServiceResponse>> create(@Valid @RequestBody MonitoredServiceCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(monitoredServiceService.create(request)));
    }
}
