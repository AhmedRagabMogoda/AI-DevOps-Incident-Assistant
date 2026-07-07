package com.ahmed.devopsassistant.module.notification.mapper;

import com.ahmed.devopsassistant.module.notification.dto.NotificationResponse;
import com.ahmed.devopsassistant.module.notification.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Hand-written mapper, consistent with IncidentMapper/MonitoredServiceMapper.
 * Reads incident.getTitle() through the lazy association — relies on Spring
 * Boot's default spring.jpa.open-in-view=true, which keeps the Hibernate
 * session open for the request lifecycle so this works safely from the
 * controller layer without an explicit fetch join.
 */
@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getIncident().getId(),
                notification.getIncident().getTitle(),
                notification.getChannel().name(),
                notification.getStatus().name(),
                notification.getErrorMessage(),
                notification.getSentAt());
    }
}
