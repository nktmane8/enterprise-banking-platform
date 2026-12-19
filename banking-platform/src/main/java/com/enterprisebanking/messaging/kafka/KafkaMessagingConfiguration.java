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

@Configuration
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
public class KafkaMessagingConfiguration {
    @Bean
    CommonErrorHandler bankingKafkaErrorHandler(
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${banking.messaging.kafka.retry-interval:1000}") long retryIntervalMillis,
            @Value("${banking.messaging.kafka.max-retries:3}") long maximumRetries) {
        if (retryIntervalMillis < 1 || maximumRetries < 0) {
            throw new IllegalArgumentException("Kafka retry interval must be positive and max retries non-negative");
        }
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, failure) -> new TopicPartition(record.topic() + ".DLT", -1));
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer, new FixedBackOff(retryIntervalMillis, maximumRetries));
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        return errorHandler;
    }
}
