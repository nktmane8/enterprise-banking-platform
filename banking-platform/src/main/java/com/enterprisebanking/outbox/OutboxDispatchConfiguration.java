package com.enterprisebanking.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "banking.messaging.outbox", name = "enabled", havingValue = "true")
public class OutboxDispatchConfiguration {

    @Bean
    @ConditionalOnMissingBean(Clock.class)
    Clock outboxClock() {
        return Clock.systemUTC();
    }

    @Bean
    @ConditionalOnMissingBean(OutboxRetryPolicy.class)
    OutboxRetryPolicy outboxRetryPolicy(
            @Value("${banking.messaging.outbox.initial-retry-delay:1s}") String initialDelay,
            @Value("${banking.messaging.outbox.maximum-retry-delay:1m}") String maximumDelay) {
        return new OutboxRetryPolicy(
                DurationStyle.detectAndParse(initialDelay),
                DurationStyle.detectAndParse(maximumDelay));
    }

    @Bean
    @ConditionalOnMissingBean(OutboxDispatchService.class)
    OutboxDispatchService outboxDispatchService(
            JdbcOutboxRepository repository,
            OutboxEventPublisher publisher,
            Clock clock,
            OutboxRetryPolicy retryPolicy,
            @Value("${banking.messaging.outbox.maximum-attempts:5}") int maximumAttempts) {
        return new OutboxDispatchService(
                repository, publisher, clock, retryPolicy, maximumAttempts);
    }
}
