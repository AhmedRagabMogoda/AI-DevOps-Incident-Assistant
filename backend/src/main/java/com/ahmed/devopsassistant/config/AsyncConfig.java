package com.ahmed.devopsassistant.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Dedicated thread pool for AI analysis and notification listeners
 * (see IncidentCreatedEvent / IncidentAnalyzedEvent). Named explicitly and
 * referenced by name in @Async annotations rather than relying on Spring's
 * default SimpleAsyncTaskExecutor, which creates an unbounded number of
 * threads and is not appropriate for production.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "aiAndNotificationExecutor")
    public Executor aiAndNotificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
}
