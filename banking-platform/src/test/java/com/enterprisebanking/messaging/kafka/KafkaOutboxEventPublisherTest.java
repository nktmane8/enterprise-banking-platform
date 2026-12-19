package com.enterprisebanking.messaging.kafka;

import com.enterprisebanking.outbox.OutboxEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaOutboxEventPublisherTest {
    private static final UUID EVENT_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000501");
    private static final UUID AGGREGATE_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000502");
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T07:00:00Z");

    @Test
    void publishesAggregateKeyPayloadAndStableEventHeaders() throws Exception {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> acknowledgement =
                CompletableFuture.completedFuture(mock(SendResult.class));
        when(template.send(any(ProducerRecord.class))).thenReturn(acknowledgement);
        KafkaOutboxEventPublisher publisher =
                new KafkaOutboxEventPublisher(template, "banking.events", Duration.ofSeconds(3));

        publisher.publish(event());

        var captor = org.mockito.ArgumentCaptor.forClass(ProducerRecord.class);
        verify(template).send(captor.capture());
        ProducerRecord<?, ?> record = captor.getValue();
        assertEquals("banking.events", record.topic());
        assertEquals(AGGREGATE_ID.toString(), record.key());
        assertEquals("{\"transferId\":\"transfer-501\"}", record.value().toString());
        assertEquals(EVENT_ID.toString(), header(record, "event-id"));
        assertEquals("TransferSucceeded", header(record, "event-type"));
        assertEquals("Transfer", header(record, "aggregate-type"));
        assertEquals(AGGREGATE_ID.toString(), header(record, "aggregate-id"));
        assertEquals(CREATED_AT.toString(), header(record, "occurred-at"));
    }

    @Test
    void doesNotReportSuccessWhenBrokerAcknowledgementFails() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> acknowledgement = new CompletableFuture<>();
        acknowledgement.completeExceptionally(new IllegalStateException("broker unavailable"));
        when(template.send(any(ProducerRecord.class))).thenReturn(acknowledgement);
        KafkaOutboxEventPublisher publisher =
                new KafkaOutboxEventPublisher(template, "banking.events", Duration.ofSeconds(3));

        assertThrows(KafkaPublishException.class, () -> publisher.publish(event()));
    }

    @Test
    void timesOutWhenBrokerDoesNotAcknowledgeWithinConfiguredBound() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> acknowledgement = new CompletableFuture<>();
        when(template.send(any(ProducerRecord.class))).thenReturn(acknowledgement);
        KafkaOutboxEventPublisher publisher =
                new KafkaOutboxEventPublisher(template, "banking.events", Duration.ofMillis(20));

        assertThrows(KafkaPublishException.class, () -> publisher.publish(event()));
        acknowledgement.complete(mock(SendResult.class));
    }

    @Test
    void restoresInterruptFlagWhenPublishWaitIsInterrupted() throws Exception {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> acknowledgement = new CompletableFuture<>();
        when(template.send(any(ProducerRecord.class))).thenReturn(acknowledgement);
        KafkaOutboxEventPublisher publisher =
                new KafkaOutboxEventPublisher(template, "banking.events", Duration.ofSeconds(5));
        Thread.currentThread().interrupt();

        try {
            assertThrows(KafkaPublishException.class, () -> publisher.publish(event()));
            org.junit.jupiter.api.Assertions.assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }


    @Test
    void rejectsPositiveSubMillisecondTimeout() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        assertThrows(IllegalArgumentException.class,
                () -> new KafkaOutboxEventPublisher(template, "banking.events",
                        Duration.ofNanos(1)));
    }

    private static OutboxEvent event() {
        return new OutboxEvent(EVENT_ID, "Transfer", AGGREGATE_ID,
                "TransferSucceeded", "{\"transferId\":\"transfer-501\"}",
                1, CREATED_AT);
    }

    private static String header(ProducerRecord<?, ?> record, String name) {
        return new String(record.headers().lastHeader(name).value(),
                java.nio.charset.StandardCharsets.UTF_8);
    }
}
