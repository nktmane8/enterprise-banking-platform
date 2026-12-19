package com.enterprisebanking.outbox;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxDispatchServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");
    private static final Duration LEASE = Duration.ofSeconds(30);
    private static final OutboxRetryPolicy RETRY =
            new OutboxRetryPolicy(Duration.ofSeconds(1), Duration.ofSeconds(30));

    @Test
    void publishesClaimedEventAndAcknowledgesOnlyAfterPublisherReturns() {
        JdbcOutboxRepository repository = mock(JdbcOutboxRepository.class);
        OutboxEventPublisher publisher = mock(OutboxEventPublisher.class);
        OutboxEvent event = event(1);
        when(repository.claimDue("worker-1", NOW, LEASE, 10)).thenReturn(List.of(event));

        OutboxDispatchService service = service(repository, publisher, 5);

        DispatchBatchResult result = service.dispatchBatch("worker-1", 10, LEASE);

        verify(publisher).publish(event);
        verify(repository).markPublished(event.eventId(), "worker-1", event.attemptCount(), NOW);
        assertEquals(new DispatchBatchResult(1, 1, 0, 0), result);
    }

    @Test
    void schedulesRetryWithBackoffWhenPublisherFailsBeforeMaximumAttempts() {
        JdbcOutboxRepository repository = mock(JdbcOutboxRepository.class);
        OutboxEventPublisher publisher = mock(OutboxEventPublisher.class);
        OutboxEvent event = event(1);
        when(repository.claimDue("worker-1", NOW, LEASE, 10)).thenReturn(List.of(event));
        doThrow(new IllegalStateException("synthetic broker failure"))
                .when(publisher).publish(event);

        OutboxDispatchService service = service(repository, publisher, 3);

        DispatchBatchResult result = service.dispatchBatch("worker-1", 10, LEASE);

        verify(repository).markFailed(
                event.eventId(), "worker-1", 1, 3, NOW.plusSeconds(1), "IllegalStateException");
        assertEquals(new DispatchBatchResult(1, 0, 1, 0), result);
    }

    @Test
    void marksEventFailedWhenClaimedAttemptReachesMaximum() {
        JdbcOutboxRepository repository = mock(JdbcOutboxRepository.class);
        OutboxEventPublisher publisher = mock(OutboxEventPublisher.class);
        OutboxEvent event = event(3);
        when(repository.claimDue("worker-1", NOW, LEASE, 10)).thenReturn(List.of(event));
        doThrow(new IllegalStateException("synthetic broker failure"))
                .when(publisher).publish(event);

        OutboxDispatchService service = service(repository, publisher, 3);

        DispatchBatchResult result = service.dispatchBatch("worker-1", 10, LEASE);

        verify(repository).markFailed(
                event.eventId(), "worker-1", 3, 3, NOW.plusSeconds(4), "IllegalStateException");
        assertEquals(new DispatchBatchResult(1, 0, 0, 1), result);
    }

    @Test
    void emptyClaimDoesNotCallPublisherOrAcknowledgementMethods() {
        JdbcOutboxRepository repository = mock(JdbcOutboxRepository.class);
        OutboxEventPublisher publisher = mock(OutboxEventPublisher.class);
        when(repository.claimDue("worker-1", NOW, LEASE, 10)).thenReturn(List.of());

        OutboxDispatchService service = service(repository, publisher, 3);

        DispatchBatchResult result = service.dispatchBatch("worker-1", 10, LEASE);

        assertEquals(new DispatchBatchResult(0, 0, 0, 0), result);
    }

    private static OutboxDispatchService service(
            JdbcOutboxRepository repository, OutboxEventPublisher publisher, int maximumAttempts) {
        return new OutboxDispatchService(
                repository, publisher, Clock.fixed(NOW, ZoneOffset.UTC), RETRY, maximumAttempts);
    }

    private static OutboxEvent event(int attempt) {
        return new OutboxEvent(
                UUID.fromString("10000000-0000-0000-0000-000000000001"),
                "Transfer",
                UUID.fromString("20000000-0000-0000-0000-000000000001"),
                "TransferCompleted",
                "{\"transferId\":\"SYNTHETIC-1001\"}",
                attempt,
                NOW);
    }
}
