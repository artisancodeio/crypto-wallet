package ch.swisspost.cryto_wallet.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class ExecutorConfig {

    @Bean
    @Qualifier("priceSchedulerExecutor")
    public ThreadPoolTaskExecutor priceSchedulerExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("price-scheduler");
        executor.setAllowCoreThreadTimeOut(false);
        executor.initialize();
        return executor;
    }

    @Bean
    @Qualifier("priceUpdateExecutor")
    public ThreadPoolTaskExecutor priceUpdateExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("price-update-");
        executor.initialize();
        return executor;
    }
}