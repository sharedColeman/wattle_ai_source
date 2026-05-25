package coleman.demo.ai.source.retrieval.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * Enables @Async support and configures a dedicated single-threaded executor for ingestion.
 * Single core keeps resource use minimal for a personal app with one user.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

  @Bean(name = "ingestionExecutor")
  public ThreadPoolTaskExecutor ingestionExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(1);
    executor.setMaxPoolSize(2);
    executor.setQueueCapacity(5);
    executor.setThreadNamePrefix("ingestion-");
    // CallerRunsPolicy: if the queue is full, the calling thread runs the task.
    // This prevents silent task drops and provides natural back-pressure.
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    executor.initialize();
    return executor;
  }
}
