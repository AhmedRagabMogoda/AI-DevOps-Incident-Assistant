package com.ahmed.devopsassistant.module.notification.service;

import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.notification.dto.NotificationResponse;
import org.springframework.data.domain.Pageable;

/**
 * Adapter pattern, same rationale as AiAnalysisService: the notification
 * listener depends only on this interface, so adding Slack/Teams later
 * (see roadmap) is a new implementation, not a change to calling code.
 */
public interface NotificationService {

    void sendCriticalIncidentAlert(Incident incident, AiAnalysis analysis);

    /** Phase 6: powers the "Email History" frontend page. */
    PageResponse<NotificationResponse> listAll(Pageable pageable);
}
