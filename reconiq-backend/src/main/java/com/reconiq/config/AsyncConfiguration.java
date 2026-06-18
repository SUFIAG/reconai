package com.reconiq.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous job processing
 * Enables background execution of reconciliation jobs
 */
@Configuration
@EnableAsync
public class AsyncConfiguration {
    
    /**
     * Configure thread pool for async job execution
     * This allows multiple jobs to run concurrently without blocking the main thread
     */
    @Bean(name = "reconiqTaskExecutor")
    public Executor reconiqTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Core pool size: number of threads to keep alive
        executor.setCorePoolSize(5);
        
        // Max pool size: maximum number of threads
        executor.setMaxPoolSize(10);
        
        // Queue capacity: number of jobs that can wait in queue
        executor.setQueueCapacity(100);
        
        // Thread name prefix for easy identification in logs
        executor.setThreadNamePrefix("reconiq-job-");
        
        // Wait for tasks to complete on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // Max time to wait for tasks (30 seconds)
        executor.setAwaitTerminationSeconds(30);
        
        executor.initialize();
        
        return executor;
    }
}
