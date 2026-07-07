package com.ahmed.devopsassistant.module.notification.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.notification")
@Getter
@Setter
public class NotificationProperties {

    private List<String> criticalAlertRecipients = new ArrayList<>();
}
