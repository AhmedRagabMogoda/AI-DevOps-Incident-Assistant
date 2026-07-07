package com.ahmed.devopsassistant.module.ai.service;

import com.ahmed.devopsassistant.module.ai.config.AiProperties;
import com.ahmed.devopsassistant.module.ai.dto.AiAnalysisResult;
import com.ahmed.devopsassistant.module.ai.exception.AiAnalysisException;
import com.ahmed.devopsassistant.module.ai.prompt.PromptTemplateBuilder;
import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * OpenAI-backed implementation of AiAnalysisService. Uses the Chat
 * Completions API with response_format=json_object so the model is
 * constrained to return parseable JSON.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAiAnalysisServiceImpl implements AiAnalysisService {

    private final AiProperties aiProperties;
    private final PromptTemplateBuilder promptTemplateBuilder;
    private final ObjectMapper objectMapper;

    private RestClient restClient;

    @PostConstruct
    void init() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) aiProperties.getTimeoutMs());
        requestFactory.setReadTimeout((int) aiProperties.getTimeoutMs());

        this.restClient = RestClient.builder()
                .baseUrl(aiProperties.getBaseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("Authorization", "Bearer " + aiProperties.getApiKey())
                .build();
    }

    @Override
    public AiAnalysisResult analyze(Incident incident) {
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().isBlank()) {
            throw new AiAnalysisException("AI provider API key is not configured (OPENAI_API_KEY)");
        }

        String rawLog = incident.getRawLogExcerpt() != null ? incident.getRawLogExcerpt() : "";
        boolean truncated = rawLog.length() > aiProperties.getMaxLogExcerptChars();
        String excerpt = truncated ? rawLog.substring(0, aiProperties.getMaxLogExcerptChars()) : rawLog;

        Map<String, Object> requestBody = Map.of(
                "model", aiProperties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", promptTemplateBuilder.buildSystemPrompt()),
                        Map.of("role", "user", "content", promptTemplateBuilder.buildUserPrompt(incident, excerpt, truncated))
                ),
                "temperature", 0.2,
                "response_format", Map.of("type", "json_object")
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri("/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            String content = extractContent(response);
            JsonNode json = objectMapper.readTree(content);

            double confidence = json.path("confidenceScore").asDouble(0.5);
            if (truncated) {
                // We had to cut the log context short, so don't let the model
                // report unwarranted certainty about a root cause it only
                // partially saw.
                confidence = Math.min(confidence, 0.7);
            }

            return new AiAnalysisResult(
                    json.path("rootCause").asText("Unable to determine root cause"),
                    json.path("summary").asText(""),
                    json.path("suggestedSolution").asText(""),
                    confidence,
                    json.path("classification").asText("UNKNOWN"));

        } catch (Exception ex) {
            log.warn("AI analysis call failed for incident {}: {}", incident.getId(), ex.getMessage());
            throw new AiAnalysisException("AI analysis call failed: " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> response) {
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new AiAnalysisException("AI provider returned no choices");
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        Object contentObj = message != null ? message.get("content") : null;
        if (contentObj == null) {
            throw new AiAnalysisException("AI provider response had no message content");
        }
        return contentObj.toString();
    }
}
