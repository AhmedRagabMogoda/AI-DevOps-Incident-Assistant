package com.ahmed.devopsassistant.module.logingestion.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.detection")
@Getter
@Setter
public class DetectionProperties {

    private int repeatedFailureThreshold = 3;
    private int repeatedFailureWindowMinutes = 5;
    private long latencyThresholdMs = 2000;
}
