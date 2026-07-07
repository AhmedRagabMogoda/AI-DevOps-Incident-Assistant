package com.ahmed.devopsassistant.common.exception;

public class ServiceAlreadyExistsException extends RuntimeException {
    public ServiceAlreadyExistsException(String name) {
        super("A monitored service named '" + name + "' already exists");
    }
}
