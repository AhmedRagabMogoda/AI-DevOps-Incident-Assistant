package com.ahmed.devopsassistant.module.ai.service;

import com.ahmed.devopsassistant.module.ai.dto.AiAnalysisResult;
import com.ahmed.devopsassistant.module.incident.entity.Incident;

/**
 * Adapter pattern: insulates the rest of the app from a specific AI vendor.
 * Swapping providers (OpenAI -> Bedrock -> a local model) means adding a new
 * implementation, not touching any caller.
 */
public interface AiAnalysisService {

    AiAnalysisResult analyze(Incident incident);
}
