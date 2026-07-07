package com.ahmed.devopsassistant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Smoke test: verifies the Spring context boots and every Flyway migration
 * (V1-V7) applies cleanly against a real, disposable Postgres container.
 *
 * Phase 7 update: previously required a manually-running local Postgres;
 * now self-contained via Testcontainers, so this (and every @SpringBootTest
 * in the suite) runs identically on a laptop or in CI with zero setup
 * beyond having Docker available.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DevOpsAssistantApplicationTests {

    @Test
    void contextLoads() {
        // Intentionally empty: a successful context load + migration run is the assertion.
    }
}
