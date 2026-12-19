package com.enterprisebanking.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.Duration;

@Configuration
@EnableScheduling
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "banking.messaging.outbox", name = "enabled", havingValue = "true")
public class OutboxWorkerConfiguration {

    @Bean
    Clock outboxClock() {
        return Clock.systemUTC();
    }

    @Bean
    OutboxRetryPolicy outboxRetryPolicy(
            @Value("${banking.messaging.outbox.initial-retry-delay:1s}") Duration initialDelay,
            @Value("${banking.messaging.outbox.maximum-retry-delay:5m}") Duration maximumDelay) {
        return new OutboxRetryPolicy(initialDelay, maximumDelay);
    }

    @Bean
    OutboxDispatchService outboxDispatchService(
            JdbcOutboxRepository repository,
            OutboxEventPublisher publisher,
            Clock outboxClock,
            OutboxRetryPolicy retryPolicy,
            @Value("${banking.messaging.outbox.maximum-attempts:8}") int maximumAttempts) {
        return new OutboxDispatchService(
                repository, publisher, outboxClock, retryPolicy, maximumAttempts);
    }

    @Bean
    OutboxDispatchScheduler outboxDispatchScheduler(
            OutboxDispatchService dispatchService,
            @Value("${banking.messaging.outbox.worker-id:banking-outbox-worker}") String workerId,
            @Value("${banking.messaging.outbox.batch-size:50}") int batchSize,
            @Value("${banking.messaging.outbox.lease-duration:30s}") Duration leaseDuration) {
        return new OutboxDispatchScheduler(dispatchService, workerId, batchSize, leaseDuration);
    }
}
