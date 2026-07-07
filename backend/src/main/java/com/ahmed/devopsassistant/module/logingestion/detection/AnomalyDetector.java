package com.ahmed.devopsassistant.module.logingestion.detection;

import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import java.util.Optional;

/**
 * Chain of Responsibility link. LogIngestionService runs the ordered list
 * of detectors (Spring injects List<AnomalyDetector> in @Order sequence)
 * and stops at the first one that reports an anomaly.
 */
public interface AnomalyDetector {

    Optional<DetectionResult> detect(LogEntryRequest entry);
}
