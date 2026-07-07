package com.ahmed.devopsassistant.module.incident.service;

import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentCreateRequest;
import com.ahmed.devopsassistant.module.incident.dto.IncidentEventResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface IncidentService {

    IncidentResponse create(IncidentCreateRequest request);

    IncidentResponse getById(UUID id);

    PageResponse<IncidentResponse> list(Severity severity, IncidentStatus status, UUID serviceId,
                                         Instant from, Instant to, String search, Pageable pageable);

    IncidentResponse acknowledge(UUID id, String actingUserEmail);

    IncidentResponse resolve(UUID id, String actingUserEmail);

    List<IncidentEventResponse> getTimeline(UUID id);
}
