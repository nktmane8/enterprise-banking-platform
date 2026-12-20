package com.enterprisebanking.learning.streams;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable synthetic transaction used by the Stream API learning lab.
 *
 * <p>All amounts in one exercise are assumed to use the same currency. This
 * type is not a payment instruction and must not be used for authorization.</p>
 */
public record TransactionRecord(
        String transactionId,
        String accountId,
        Type type,
        Status status,
        BigDecimal amount,
        Instant occurredAt) {

    public TransactionRecord {
        transactionId = requireText(transactionId, "transactionId");
        accountId = requireText(accountId, "accountId");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public enum Type {
        CREDIT,
        DEBIT
    }

    public enum Status {
        SETTLED,
        PENDING,
        FAILED
    }
}
