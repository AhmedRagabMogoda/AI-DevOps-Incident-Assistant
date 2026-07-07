package com.ahmed.devopsassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the AI DevOps Incident Assistant backend.
 *
 * Phase 1 scope: application bootstraps with a PostgreSQL connection,
 * Flyway-managed schema, Actuator health checks, and OpenAPI/Swagger docs.
 * Security, JPA entities, and business modules are introduced in later phases.
 */
@SpringBootApplication
public class DevOpsAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevOpsAssistantApplication.class, args);
    }
}
