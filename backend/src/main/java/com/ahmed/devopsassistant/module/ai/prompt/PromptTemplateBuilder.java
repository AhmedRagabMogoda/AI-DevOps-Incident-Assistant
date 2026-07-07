package com.ahmed.devopsassistant.module.ai.prompt;

import com.ahmed.devopsassistant.module.incident.entity.Incident;
import org.springframework.stereotype.Component;

/**
 * Builds the system/user message pair sent to the AI provider. The system
 * prompt forces strict JSON output so the response maps directly onto
 * AiAnalysisResult without brittle free-text parsing.
 */
@Component
public class PromptTemplateBuilder {

    public String buildSystemPrompt() {
        return "You are a senior Site Reliability Engineer analyzing a production incident. "
                + "Respond ONLY with a strict JSON object and nothing else (no markdown fences, no prose) "
                + "matching exactly this schema: "
                + "{\"rootCause\": string, \"summary\": string, \"suggestedSolution\": string, "
                + "\"confidenceScore\": number between 0 and 1, \"classification\": string}. "
                + "classification should be a short category label such as \"database\", \"memory\", "
                + "\"network\", \"configuration\", \"third-party-dependency\", or \"application-bug\".";
    }

    public String buildUserPrompt(Incident incident, String logExcerpt, boolean wasTruncated) {
        StringBuilder sb = new StringBuilder();
        sb.append("Service: ").append(incident.getService().getName())
                .append(" (").append(incident.getService().getEnvironment()).append(")\n");
        sb.append("Incident title: ").append(incident.getTitle()).append('\n');
        sb.append("Severity: ").append(incident.getSeverity()).append('\n');
        sb.append("Error type: ").append(incident.getErrorType() != null ? incident.getErrorType() : "unknown").append('\n');
        sb.append("Occurrence count: ").append(incident.getOccurrenceCount()).append('\n');
        sb.append("Log excerpt").append(wasTruncated ? " (truncated)" : "").append(":\n");
        sb.append(logExcerpt == null || logExcerpt.isBlank() ? "(no log excerpt provided)" : logExcerpt);
        return sb.toString();
    }
}
