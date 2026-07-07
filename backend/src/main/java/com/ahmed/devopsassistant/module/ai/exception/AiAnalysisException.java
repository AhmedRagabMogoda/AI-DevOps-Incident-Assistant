package com.ahmed.devopsassistant.module.ai.exception;

/**
 * Internal-only exception: never reaches a controller. The AI analysis
 * event listener catches this, marks the AiAnalysis row FAILED with a
 * fallback message, and lets incident processing continue normally —
 * satisfying the "AI provider failure must not crash incident creation"
 * reliability requirement.
 */
public class AiAnalysisException extends RuntimeException {
    public AiAnalysisException(String message) {
        super(message);
    }

    public AiAnalysisException(String message, Throwable cause) {
        super(message, cause);
    }
}
