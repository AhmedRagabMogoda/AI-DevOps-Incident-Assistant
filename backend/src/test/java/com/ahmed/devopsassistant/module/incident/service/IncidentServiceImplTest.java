package com.ahmed.devopsassistant.module.incident.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.ahmed.devopsassistant.common.exception.IncidentStateException;
import com.ahmed.devopsassistant.common.exception.ResourceNotFoundException;
import com.ahmed.devopsassistant.common.metrics.IncidentMetricsRecorder;
import com.ahmed.devopsassistant.module.ai.repository.AiAnalysisRepository;
import com.ahmed.devopsassistant.module.incident.dto.IncidentCreateRequest;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import com.ahmed.devopsassistant.module.incident.mapper.IncidentMapper;
import com.ahmed.devopsassistant.module.incident.repository.IncidentEventRepository;
import com.ahmed.devopsassistant.module.incident.repository.IncidentRepository;
import com.ahmed.devopsassistant.module.service.repository.MonitoredServiceRepository;
import com.ahmed.devopsassistant.module.user.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Covers the incident lifecycle state machine — the part of this service
 * most likely to regress silently (e.g. someone loosens a status check
 * "just to fix one case" and accidentally allows re-resolving a resolved
 * incident).
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceImplTest {

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private IncidentEventRepository incidentEventRepository;
    @Mock
    private MonitoredServiceRepository monitoredServiceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AiAnalysisRepository aiAnalysisRepository;
    @Mock
    private IncidentMapper incidentMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private IncidentMetricsRecorder metricsRecorder;

    @InjectMocks
    private IncidentServiceImpl incidentService;

    @Test
    void acknowledge_throwsWhenIncidentAlreadyResolved() {
        UUID incidentId = UUID.randomUUID();
        Incident incident = Incident.builder().id(incidentId).status(IncidentStatus.RESOLVED).build();
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));

        assertThatThrownBy(() -> incidentService.acknowledge(incidentId, "user@example.com"))
                .isInstanceOf(IncidentStateException.class)
                .hasMessageContaining("already-resolved");
    }

    @Test
    void acknowledge_throwsWhenIncidentAlreadyAcknowledged() {
        UUID incidentId = UUID.randomUUID();
        Incident incident = Incident.builder().id(incidentId).status(IncidentStatus.ACKNOWLEDGED).build();
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));

        assertThatThrownBy(() -> incidentService.acknowledge(incidentId, "user@example.com"))
                .isInstanceOf(IncidentStateException.class)
                .hasMessageContaining("already acknowledged");
    }

    @Test
    void resolve_throwsWhenIncidentAlreadyResolved() {
        UUID incidentId = UUID.randomUUID();
        Incident incident = Incident.builder().id(incidentId).status(IncidentStatus.RESOLVED).build();
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));

        assertThatThrownBy(() -> incidentService.resolve(incidentId, "user@example.com"))
                .isInstanceOf(IncidentStateException.class)
                .hasMessageContaining("already resolved");
    }

    @Test
    void resolve_succeedsFromAcknowledgedStatus() {
        // RESOLVED is reachable from any non-RESOLVED status, not only OPEN —
        // this guards against a future change that narrows the transition
        // to "must be ACKNOWLEDGED first".
        UUID incidentId = UUID.randomUUID();
        Incident incident = Incident.builder().id(incidentId).status(IncidentStatus.ACKNOWLEDGED).build();
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(com.ahmed.devopsassistant.module.user.entity.User.builder().build()));
        when(incidentRepository.save(incident)).thenReturn(incident);

        incidentService.resolve(incidentId, "user@example.com");
        // No exception thrown is the assertion here; mapper output is verified
        // separately at the integration-test level.
    }

    @Test
    void create_throwsResourceNotFoundWhenServiceDoesNotExist() {
        UUID serviceId = UUID.randomUUID();
        IncidentCreateRequest request = new IncidentCreateRequest(
                serviceId, "Test incident", Severity.HIGH, null, null, null, null);

        when(monitoredServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> incidentService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
