package com.enterprisebanking.messaging.kafka;

import com.enterprisebanking.outbox.OutboxEvent;
import com.enterprisebanking.outbox.OutboxEventPublisher;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
public class KafkaOutboxEventPublisher implements OutboxEventPublisher {
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final String topic;
    private final Duration sendTimeout;

    public KafkaOutboxEventPublisher(
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${banking.messaging.kafka.topic}") String topic,
            @Value("${banking.messaging.kafka.send-timeout:5s}") Duration sendTimeout) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "kafkaTemplate must not be null");
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Kafka topic must not be blank");
        }
        this.topic = topic;
        this.sendTimeout = Objects.requireNonNull(sendTimeout, "sendTimeout must not be null");
        if (sendTimeout.isZero() || sendTimeout.isNegative() || sendTimeout.toMillis() < 1) {
            throw new IllegalArgumentException("sendTimeout must be at least one millisecond");
        }
    }

    /**
     * Waits for the broker acknowledgement before allowing the outbox dispatcher
     * to mark the row published. The bounded wait prevents worker threads from
     * being held indefinitely by a stalled broker.
     */
    @Override
    public void publish(OutboxEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        ProducerRecord<Object, Object> record = new ProducerRecord<>(
                topic, event.aggregateId().toString(), event.payload());
        addHeader(record, "event-id", event.eventId().toString());
        addHeader(record, "event-type", event.eventType());
        addHeader(record, "aggregate-type", event.aggregateType());
        addHeader(record, "aggregate-id", event.aggregateId().toString());
        addHeader(record, "occurred-at", event.createdAt().toString());

        try {
            kafkaTemplate.send(record).get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new KafkaPublishException("Interrupted while waiting for Kafka acknowledgement", interrupted);
        } catch (ExecutionException | TimeoutException failure) {
            throw new KafkaPublishException("Kafka did not acknowledge outbox event " + event.eventId(), failure);
        }
    }

    private static void addHeader(ProducerRecord<Object, Object> record, String name, String value) {
        record.headers().add(name, value.getBytes(StandardCharsets.UTF_8));
    }
}
