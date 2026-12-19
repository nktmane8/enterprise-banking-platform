package com.enterprisebanking.outbox;

/** Adapter port implemented by Kafka, RabbitMQ, SQS or another event transport. */
@FunctionalInterface
public interface OutboxEventPublisher {
    void publish(OutboxEvent event);
}
