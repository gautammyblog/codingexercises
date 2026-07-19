package com.gauts.batch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Thread pool backing the multi-threaded step. Sizing this is the main lever
 * for throughput when the input file has hundreds of thousands to a million
 * rows: each worker thread pulls a chunk via the synchronized reader,
 * processes it, and flushes it to the database independently of the others.
 */
@Configuration
public class BatchInfrastructureConfig {

    @Bean
    public TaskExecutor batchTaskExecutor(@Value("${batch.concurrency:4}") int concurrency) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(concurrency);
        executor.setMaxPoolSize(concurrency);
        executor.setQueueCapacity(concurrency * 2);
        executor.setThreadNamePrefix("batch-worker-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }
}
