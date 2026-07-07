package com.ahmed.devopsassistant.module.notification.service;

import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.notification.config.NotificationProperties;
import com.ahmed.devopsassistant.module.notification.dto.NotificationResponse;
import com.ahmed.devopsassistant.module.notification.mapper.NotificationMapper;
import com.ahmed.devopsassistant.module.notification.repository.NotificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final NotificationProperties notificationProperties;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public void sendCriticalIncidentAlert(Incident incident, AiAnalysis analysis) {
        var recipients = notificationProperties.getCriticalAlertRecipients().stream()
                .filter(email -> email != null && !email.isBlank())
                .toList();

        if (recipients.isEmpty()) {
            throw new IllegalStateException(
                    "No notification recipients configured (app.notification.critical-alert-recipients / NOTIFICATION_RECIPIENTS)");
        }

        Context context = new Context();
        context.setVariable("incidentTitle", incident.getTitle());
        context.setVariable("serviceName", incident.getService().getName());
        context.setVariable("severity", incident.getSeverity().name());
        context.setVariable("detectedAt", incident.getDetectedAt().toString());
        context.setVariable("rootCause", analysis != null && analysis.getRootCause() != null
                ? analysis.getRootCause() : "Not yet determined");
        context.setVariable("summary", analysis != null && analysis.getSummary() != null
                ? analysis.getSummary() : "AI analysis unavailable for this incident");
        context.setVariable("suggestedSolution", analysis != null && analysis.getSuggestedSolution() != null
                ? analysis.getSuggestedSolution() : "N/A");

        String html = templateEngine.process("email/critical-incident-email", context);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(recipients.toArray(new String[0]));
            helper.setSubject("[CRITICAL] Incident: " + incident.getTitle());
            helper.setText(html, true);
            mailSender.send(message);
            log.info("Critical incident email sent for incident {} to {} recipient(s)", incident.getId(), recipients.size());
        } catch (MessagingException ex) {
            throw new RuntimeException("Failed to build/send incident email", ex);
        }
    }

    @Override
    public PageResponse<NotificationResponse> listAll(Pageable pageable) {
        return PageResponse.from(notificationRepository.findAll(pageable).map(notificationMapper::toResponse));
    }
}
