package com.enterprisebanking.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/**
 * Opt-in polling adapter. Each process receives a unique lease owner so a stale
 * process cannot acknowledge an event reclaimed by another process with the same
 * static hostname.
 */
public final class OutboxDispatchScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(OutboxDispatchScheduler.class);

    private final OutboxDispatchService service;
    private final String workerId;
    private final int batchSize;
    private final Duration leaseDuration;

    public OutboxDispatchScheduler(
            OutboxDispatchService service,
            String workerIdPrefix,
            int batchSize,
            Duration leaseDuration) {
        this.service = Objects.requireNonNull(service, "service must not be null");
        if (workerIdPrefix == null || workerIdPrefix.isBlank() || workerIdPrefix.length() > 80) {
            throw new IllegalArgumentException("workerIdPrefix must contain 1..80 characters");
        }
        if (batchSize < 1 || batchSize > 1_000) {
            throw new IllegalArgumentException("batchSize must be between 1 and 1000");
        }
        this.leaseDuration = Objects.requireNonNull(leaseDuration, "leaseDuration must not be null");
        if (leaseDuration.isZero() || leaseDuration.isNegative()) {
            throw new IllegalArgumentException("leaseDuration must be positive");
        }
        this.workerId = workerIdPrefix + ":" + UUID.randomUUID();
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${banking.messaging.outbox.poll-interval:1000}")
    public void dispatchDueEvents() {
        try {
            DispatchBatchResult result = service.dispatchBatch(workerId, batchSize, leaseDuration);
            if (result.claimedCount() > 0) {
                LOGGER.info("Outbox batch completed worker={} claimed={} published={} retried={} deadLettered={}",
                        workerId,
                        result.claimedCount(),
                        result.publishedCount(),
                        result.retryScheduledCount(),
                        result.deadLetteredCount());
            }
        } catch (RuntimeException failure) {
            // Do not log event payloads. A later cycle can reclaim expired leases.
            LOGGER.error("Outbox dispatch cycle failed worker={}", workerId, failure);
        }
    }
}
