package com.enterprisebanking.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.util.Objects;

/**
 * Opt-in polling adapter. It is created only when Kafka and outbox dispatch
 * are both explicitly enabled; the dispatch service keeps broker I/O outside
 * the repository's short claim/acknowledgement transactions.
 */
public final class OutboxDispatchScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(OutboxDispatchScheduler.class);

    private final OutboxDispatchService dispatchService;
    private final String workerId;
    private final int batchSize;
    private final Duration leaseDuration;

    public OutboxDispatchScheduler(
            OutboxDispatchService dispatchService,
            String workerId,
            int batchSize,
            Duration leaseDuration) {
        this.dispatchService = Objects.requireNonNull(dispatchService, "dispatchService must not be null");
        if (workerId == null || workerId.isBlank() || workerId.length() > 128) {
            throw new IllegalArgumentException("workerId must contain 1..128 characters");
        }
        if (batchSize < 1 || batchSize > 1_000) {
            throw new IllegalArgumentException("batchSize must be between 1 and 1000");
        }
        this.leaseDuration = Objects.requireNonNull(leaseDuration, "leaseDuration must not be null");
        if (leaseDuration.isZero() || leaseDuration.isNegative()) {
            throw new IllegalArgumentException("leaseDuration must be positive");
        }
        this.workerId = workerId;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${banking.messaging.outbox.poll-interval:1000}")
    public void dispatchScheduled() {
        try {
            DispatchBatchResult result = dispatchOnce();
            if (result.claimedCount() > 0) {
                LOGGER.info("Outbox dispatch batch completed: workerId={}, claimed={}, published={}, retryScheduled={}, terminalFailures={}",
                        workerId, result.claimedCount(), result.publishedCount(),
                        result.retryScheduledCount(), result.deadLetteredCount());
            }
        } catch (RuntimeException failure) {
            // Do not log event payloads or customer data. A later scheduled cycle
            // can recover events whose processing lease expires.
            LOGGER.error("Outbox dispatch cycle failed for workerId={}", workerId, failure);
        }
    }

    public DispatchBatchResult dispatchOnce() {
        return dispatchService.dispatchBatch(workerId, batchSize, leaseDuration);
    }
}
