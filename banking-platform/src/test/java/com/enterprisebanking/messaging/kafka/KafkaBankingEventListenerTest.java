package com.enterprisebanking.messaging.kafka;

import com.enterprisebanking.inbox.InboxProcessingService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KafkaBankingEventListenerTest {
    @Test
    void delegatesValidEventThroughDurableInboxBeforeInvokingHandler() {
        InboxProcessingService inbox = mock(InboxProcessingService.class);
        BankingEventHandler handler = mock(BankingEventHandler.class);
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        when(inbox.processOnce(eq("transfer-projection"), eq(eventId), anyString(), any(Runnable.class)))
                .thenAnswer(invocation -> {
                    ((Runnable) invocation.getArgument(3)).run();
                    return true;
                });
        KafkaBankingEventListener listener =
                new KafkaBankingEventListener(inbox, handler, "transfer-projection");

        listener.onMessage(record(eventId, aggregateId));

        verify(inbox).processOnce(eq("transfer-projection"), eq(eventId),
                eq("{\"transferId\":\"transfer-502\"}"), any(Runnable.class));
        verify(handler).handle(argThat(event ->
                event.eventId().equals(eventId)
                        && event.aggregateId().equals(aggregateId)
                        && event.eventType().equals("TransferSucceeded")));
    }

    @Test
    void rejectsMalformedEnvelopeBeforePersistingInboxKey() {
        InboxProcessingService inbox = mock(InboxProcessingService.class);
        BankingEventHandler handler = mock(BankingEventHandler.class);
        KafkaBankingEventListener listener =
                new KafkaBankingEventListener(inbox, handler, "transfer-projection");
        ConsumerRecord<String, String> record =
                new ConsumerRecord<>("banking.events", 0, 0L, "aggregate", "{}");

        assertThrows(IllegalArgumentException.class, () -> listener.onMessage(record));
        verifyNoInteractions(inbox, handler);
    }


    @Test
    void rejectsRecordKeyThatDoesNotMatchAggregateIdHeader() {
        InboxProcessingService inbox = mock(InboxProcessingService.class);
        BankingEventHandler handler = mock(BankingEventHandler.class);
        KafkaBankingEventListener listener =
                new KafkaBankingEventListener(inbox, handler, "transfer-projection");
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        ConsumerRecord<String, String> record = record(eventId, aggregateId);
        ConsumerRecord<String, String> mismatched = new ConsumerRecord<>(
                record.topic(), record.partition(), record.offset(), UUID.randomUUID().toString(),
                record.value());
        record.headers().forEach(header ->
                mismatched.headers().add(header.key(), header.value()));

        assertThrows(IllegalArgumentException.class, () -> listener.onMessage(mismatched));
        verifyNoInteractions(inbox, handler);
    }


    @Test
    void rejectsMalformedOccurrenceTimestampBeforePersistingInboxKey() {
        InboxProcessingService inbox = mock(InboxProcessingService.class);
        BankingEventHandler handler = mock(BankingEventHandler.class);
        KafkaBankingEventListener listener =
                new KafkaBankingEventListener(inbox, handler, "transfer-projection");
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        ConsumerRecord<String, String> record = record(eventId, aggregateId);
        record.headers().remove("occurred-at");
        add(record, "occurred-at", "not-an-instant");

        assertThrows(IllegalArgumentException.class, () -> listener.onMessage(record));
        verifyNoInteractions(inbox, handler);
    }

    private static ConsumerRecord<String, String> record(UUID eventId, UUID aggregateId) {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "banking.events", 0, 1L, aggregateId.toString(),
                "{\"transferId\":\"transfer-502\"}");
        add(record, "event-id", eventId.toString());
        add(record, "event-type", "TransferSucceeded");
        add(record, "aggregate-type", "Transfer");
        add(record, "aggregate-id", aggregateId.toString());
        add(record, "occurred-at", "2026-12-19T07:00:00Z");
        return record;
    }

    private static void add(ConsumerRecord<String, String> record, String name, String value) {
        record.headers().add(name, value.getBytes(StandardCharsets.UTF_8));
    }
}
