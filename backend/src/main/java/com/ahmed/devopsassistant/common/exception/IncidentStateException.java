package com.ahmed.devopsassistant.common.exception;

/**
 * Thrown when an incident lifecycle transition is invalid, e.g. resolving
 * an already-resolved incident, or acknowledging one that's already resolved.
 */
public class IncidentStateException extends RuntimeException {
    public IncidentStateException(String message) {
        super(message);
    }
}
