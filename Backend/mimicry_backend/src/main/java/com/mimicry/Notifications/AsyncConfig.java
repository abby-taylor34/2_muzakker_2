package com.mimicry.Notifications;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * @Author: Abby Taylor
 * @Date: 11/3/2025 (latest version)
 *
 * AsyncConfig makes it so anytime we connect "asynchronously", it works how it needs to. This sets the
 * size of the a task executor used for things such as parsing, processing, and connecting.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    /*
    notificationExecutor is for processing and deploying Notifications
     */
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("notification-async");
        executor.initialize();
        return executor;
    }
}
