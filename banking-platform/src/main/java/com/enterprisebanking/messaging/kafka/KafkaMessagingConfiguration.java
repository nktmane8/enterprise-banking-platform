package com.enterprisebanking.messaging.kafka;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.time.Duration;

@Configuration
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
public class KafkaMessagingConfiguration {

    @Bean
    DeadLetterPublishingRecoverer bankingDeadLetterPublishingRecoverer(
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${banking.messaging.kafka.dlt-suffix:.DLT}") String deadLetterSuffix,
            @Value("${banking.messaging.kafka.dlt-send-timeout:5s}") Duration sendTimeout) {
        if (deadLetterSuffix == null || deadLetterSuffix.isBlank()
                || deadLetterSuffix.length() > 32 || deadLetterSuffix.contains("/")) {
            throw new IllegalArgumentException("Kafka DLT suffix must contain 1..32 safe characters");
        }
        if (sendTimeout == null || sendTimeout.isZero() || sendTimeout.isNegative()) {
            throw new IllegalArgumentException("Kafka DLT send timeout must be positive");
        }
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, failure) -> new TopicPartition(
                        record.topic() + deadLetterSuffix, -1));
        // A failed DLT publish must not be treated as successful recovery.
        // The container must retain/retry the original record instead.
        recoverer.setFailIfSendResultIsError(true);
        recoverer.setWaitForSendResultTimeout(sendTimeout);
        return recoverer;
    }

    @Bean
    CommonErrorHandler bankingKafkaErrorHandler(
            DeadLetterPublishingRecoverer recoverer,
            @Value("${banking.messaging.kafka.retry-interval:1000}") long retryIntervalMillis,
            @Value("${banking.messaging.kafka.max-retries:3}") long maximumRetries) {
        if (retryIntervalMillis < 1 || maximumRetries < 0) {
            throw new IllegalArgumentException(
                    "Kafka retry interval must be positive and max retries non-negative");
        }
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer, new FixedBackOff(retryIntervalMillis, maximumRetries));
        // Invalid event envelopes are deterministic failures; retrying them only
        // adds delay and load. They are routed to DLT on the first failure.
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        return errorHandler;
    }
}
