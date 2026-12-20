package com.enterprisebanking.learning.streams;

import java.math.BigDecimal;
import java.util.Objects;

/** Immutable result of an exact settled-debit aggregation. */
public record TransactionAmountSummary(BigDecimal totalAmount, long transactionCount) {

    public TransactionAmountSummary {
        Objects.requireNonNull(totalAmount, "totalAmount must not be null");
        if (totalAmount.signum() < 0) {
            throw new IllegalArgumentException("totalAmount must not be negative");
        }
        if (transactionCount < 0) {
            throw new IllegalArgumentException("transactionCount must not be negative");
        }
    }
}
