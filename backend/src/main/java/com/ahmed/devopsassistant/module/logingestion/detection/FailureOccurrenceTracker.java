package com.ahmed.devopsassistant.module.logingestion.detection;

import java.time.Duration;
import java.time.Instant;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.springframework.stereotype.Component;

/**
 * In-memory sliding-window occurrence counter, keyed by service+error type.
 *
 * Deliberately simple (ConcurrentHashMap, not Redis) for this project's
 * single-instance deployment. The architecture doc flags Redis as a planned
 * future phase specifically for this reason: a multi-instance deployment
 * needs a shared counter, not a per-instance one.
 */
@Component
public class FailureOccurrenceTracker {

    private final Map<String, Deque<Instant>> occurrences = new ConcurrentHashMap<>();

    public int recordAndCount(String key, Duration window) {
        Instant now = Instant.now();
        Deque<Instant> timestamps = occurrences.computeIfAbsent(key, k -> new ConcurrentLinkedDeque<>());
        timestamps.addLast(now);

        Instant cutoff = now.minus(window);
        while (!timestamps.isEmpty() && timestamps.peekFirst() != null && timestamps.peekFirst().isBefore(cutoff)) {
            timestamps.pollFirst();
        }

        return timestamps.size();
    }
}
