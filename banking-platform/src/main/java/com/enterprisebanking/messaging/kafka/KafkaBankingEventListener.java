package com.enterprisebanking.messaging.kafka;

import com.enterprisebanking.inbox.InboxProcessingService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.UUID;

@Component
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "banking.messaging.kafka.consumer", name = "enabled", havingValue = "true")
public class KafkaBankingEventListener {
    private final InboxProcessingService inbox;
    private final BankingEventHandler handler;
    private final String consumerName;

    public KafkaBankingEventListener(
            InboxProcessingService inbox,
            BankingEventHandler handler,
            @Value("${banking.messaging.kafka.consumer-name:banking-platform}") String consumerName) {
        this.inbox = Objects.requireNonNull(inbox, "inbox must not be null");
        this.handler = Objects.requireNonNull(handler, "handler must not be null");
        if (consumerName == null || consumerName.isBlank() || consumerName.length() > 128) {
            throw new IllegalArgumentException("consumerName must contain 1..128 characters");
        }
        this.consumerName = consumerName;
    }

    @KafkaListener(
            topics = "${banking.messaging.kafka.topic}",
            groupId = "${banking.messaging.kafka.consumer-group}")
    public void onMessage(ConsumerRecord<String, String> record) {
        Objects.requireNonNull(record, "record must not be null");
        BankingEvent event = toEvent(record);
        inbox.processOnce(
                consumerName,
                event.eventId(),
                event.payload(),
                () -> handler.handle(event));
    }

    private static BankingEvent toEvent(ConsumerRecord<String, String> record) {
        try {
            UUID eventId = UUID.fromString(header(record, "event-id"));
            String eventType = header(record, "event-type");
            String aggregateType = header(record, "aggregate-type");
            UUID aggregateId = UUID.fromString(header(record, "aggregate-id"));
            Instant occurredAt = Instant.parse(header(record, "occurred-at"));
            if (!aggregateId.toString().equals(record.key())) {
                throw new IllegalArgumentException("Kafka record key must equal aggregate-id header");
            }
            return new BankingEvent(eventId, aggregateType, aggregateId,
                    eventType, record.value(), occurredAt);
        } catch (DateTimeParseException | IllegalArgumentException malformed) {
            throw new IllegalArgumentException("Kafka banking event envelope is invalid", malformed);
        }
    }

    private static String header(ConsumerRecord<String, String> record, String name) {
        Header header = record.headers().lastHeader(name);
        if (header == null || header.value() == null || header.value().length == 0) {
            throw new IllegalArgumentException("Required Kafka header is missing: " + name);
        }
        String value = new String(header.value(), StandardCharsets.UTF_8);
        if (value.isBlank()) {
            throw new IllegalArgumentException("Required Kafka header is blank: " + name);
        }
        return value;
    }
}
