package com.enterprisebanking.outbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class OutboxDispatchService {
    private final JdbcOutboxRepository repository;
    private final OutboxEventPublisher publisher;
    private final Clock clock;
    private final OutboxRetryPolicy retryPolicy;
    private final int maximumAttempts;

    public OutboxDispatchService(
            JdbcOutboxRepository repository,
            OutboxEventPublisher publisher,
            Clock clock,
            OutboxRetryPolicy retryPolicy,
            int maximumAttempts) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.retryPolicy = Objects.requireNonNull(retryPolicy, "retryPolicy must not be null");
        if (maximumAttempts < 1) {
            throw new IllegalArgumentException("maximumAttempts must be positive");
        }
        this.maximumAttempts = maximumAttempts;
    }

    /**
     * Publishes a claimed batch. Broker calls occur outside database transactions.
     * A successful publish followed by an acknowledgement failure can be redelivered;
     * downstream consumers must therefore deduplicate with the durable inbox.
     */
    public DispatchBatchResult dispatchBatch(
            String workerId,
            int batchSize,
            Duration leaseDuration) {
        Instant claimedAt = clock.instant();
        List<OutboxEvent> events = repository.claimDue(
                workerId, claimedAt, leaseDuration, batchSize);
        int published = 0;
        int retried = 0;
        int deadLettered = 0;

        for (OutboxEvent event : events) {
            try {
                publisher.publish(event);
            } catch (RuntimeException failure) {
                Instant failureAt = clock.instant();
                boolean terminal = event.attemptCount() >= maximumAttempts;
                Instant retryAt = failureAt.plus(
                        retryPolicy.delayForAttempt(event.attemptCount()));
                repository.markFailed(
                        event.eventId(),
                        workerId,
                        event.attemptCount(),
                        maximumAttempts,
                        retryAt,
                        failure.getClass().getSimpleName());
                if (terminal) {
                    deadLettered++;
                } else {
                    retried++;
                }
                continue;
            }

            repository.markPublished(event.eventId(), workerId, event.attemptCount(), clock.instant());
            published++;
        }

        return new DispatchBatchResult(events.size(), published, retried, deadLettered);
    }
}
