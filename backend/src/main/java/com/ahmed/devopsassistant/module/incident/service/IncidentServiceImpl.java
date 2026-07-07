package com.ahmed.devopsassistant.module.incident.service;

import com.ahmed.devopsassistant.common.exception.IncidentStateException;
import com.ahmed.devopsassistant.common.exception.ResourceNotFoundException;
import com.ahmed.devopsassistant.common.metrics.IncidentMetricsRecorder;
import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.ai.entity.AiStatus;
import com.ahmed.devopsassistant.module.ai.repository.AiAnalysisRepository;
import com.ahmed.devopsassistant.module.incident.dto.IncidentCreateRequest;
import com.ahmed.devopsassistant.module.incident.dto.IncidentEventResponse;
import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.IncidentEvent;
import com.ahmed.devopsassistant.module.incident.entity.IncidentEventType;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.incident.event.IncidentCreatedEvent;
import com.ahmed.devopsassistant.module.incident.mapper.IncidentMapper;
import com.ahmed.devopsassistant.module.incident.repository.IncidentEventRepository;
import com.ahmed.devopsassistant.module.incident.repository.IncidentRepository;
import com.ahmed.devopsassistant.module.incident.specification.IncidentSpecifications;
import com.ahmed.devopsassistant.module.service.entity.MonitoredService;
import com.ahmed.devopsassistant.module.service.repository.MonitoredServiceRepository;
import com.ahmed.devopsassistant.module.user.entity.User;
import com.ahmed.devopsassistant.module.user.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentEventRepository incidentEventRepository;
    private final MonitoredServiceRepository monitoredServiceRepository;
    private final UserRepository userRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final IncidentMapper incidentMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final IncidentMetricsRecorder metricsRecorder;

    @Override
    @Transactional
    public IncidentResponse create(IncidentCreateRequest request) {
        MonitoredService service = monitoredServiceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service", request.serviceId()));

        Incident incident = Incident.builder()
                .service(service)
                .title(request.title())
                .severity(request.severity())
                .status(IncidentStatus.OPEN)
                .rawLogExcerpt(request.rawLogExcerpt())
                .errorType(request.errorType())
                .occurrenceCount(request.occurrenceCount() != null ? request.occurrenceCount() : 1)
                .detectedAt(request.detectedAt() != null ? request.detectedAt() : Instant.now())
                .build();

        Incident saved = incidentRepository.save(incident);
        recordEvent(saved, IncidentEventType.CREATED, "Incident detected and created", null);

        // Placeholder row so the incident detail view has something to show
        // ("AI analysis in progress") immediately, before the async listener
        // (AiAnalysisEventListener, Phase 4) fills it in.
        AiAnalysis pendingAnalysis = AiAnalysis.builder()
                .incident(saved)
                .aiStatus(AiStatus.PENDING)
                .build();
        aiAnalysisRepository.save(pendingAnalysis);
        saved.setAiAnalysis(pendingAnalysis);

        eventPublisher.publishEvent(new IncidentCreatedEvent(saved.getId()));
        metricsRecorder.recordIncidentCreated(saved.getSeverity());

        return incidentMapper.toResponse(saved);
    }

    @Override
    public IncidentResponse getById(UUID id) {
        return incidentMapper.toResponse(findIncidentOrThrow(id));
    }

    @Override
    public PageResponse<IncidentResponse> list(Severity severity, IncidentStatus status, UUID serviceId,
                                                Instant from, Instant to, String search, Pageable pageable) {
        Page<Incident> page = incidentRepository.findAll(
                IncidentSpecifications.withFilters(severity, status, serviceId, from, to, search), pageable);

        return PageResponse.from(page.map(incidentMapper::toResponse));
    }

    @Override
    @Transactional
    public IncidentResponse acknowledge(UUID id, String actingUserEmail) {
        Incident incident = findIncidentOrThrow(id);

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new IncidentStateException("Cannot acknowledge an already-resolved incident");
        }
        if (incident.getStatus() == IncidentStatus.ACKNOWLEDGED || incident.getStatus() == IncidentStatus.IN_PROGRESS) {
            throw new IncidentStateException("Incident is already acknowledged");
        }

        User actor = findUserOrThrow(actingUserEmail);

        incident.setStatus(IncidentStatus.ACKNOWLEDGED);
        incident.setAcknowledgedBy(actor);
        incident.setAcknowledgedAt(Instant.now());

        Incident saved = incidentRepository.save(incident);
        recordEvent(saved, IncidentEventType.ACKNOWLEDGED, "Incident acknowledged", actor);

        return incidentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public IncidentResponse resolve(UUID id, String actingUserEmail) {
        Incident incident = findIncidentOrThrow(id);

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new IncidentStateException("Incident is already resolved");
        }

        User actor = findUserOrThrow(actingUserEmail);

        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedBy(actor);
        incident.setResolvedAt(Instant.now());

        Incident saved = incidentRepository.save(incident);
        recordEvent(saved, IncidentEventType.RESOLVED, "Incident resolved", actor);

        return incidentMapper.toResponse(saved);
    }

    @Override
    public List<IncidentEventResponse> getTimeline(UUID id) {
        // Ensures a 404 for a nonexistent incident rather than silently
        // returning an empty timeline.
        findIncidentOrThrow(id);

        return incidentEventRepository.findByIncidentIdOrderByCreatedAtAsc(id).stream()
                .map(incidentMapper::toEventResponse)
                .toList();
    }

    private void recordEvent(Incident incident, IncidentEventType type, String description, User actor) {
        IncidentEvent event = IncidentEvent.builder()
                .incident(incident)
                .eventType(type)
                .description(description)
                .actor(actor)
                .build();
        incidentEventRepository.save(event);
    }

    private Incident findIncidentOrThrow(UUID id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", id));
    }

    private User findUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
