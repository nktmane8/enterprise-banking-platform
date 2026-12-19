package com.enterprisebanking.reconciliation;

import java.time.Instant;
import java.util.UUID;

public record ReconciliationResult(
        UUID runId,
        int accountCount,
        int discrepancyCount,
        Instant startedAt,
        Instant completedAt) {
}
