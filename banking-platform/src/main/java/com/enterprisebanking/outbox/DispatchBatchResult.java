package com.enterprisebanking.outbox;

public record DispatchBatchResult(
        int claimedCount,
        int publishedCount,
        int retryScheduledCount,
        int deadLetteredCount) {
}
