package com.enterprisebanking.learning.exceptions;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable parsed statement line. All values are synthetic.
 */
public final class StatementRecord {

    private final String reference;
    private final BigDecimal amount;
    private final long lineNumber;

    public StatementRecord(String reference, BigDecimal amount, long lineNumber) {
        this.reference = Objects.requireNonNull(reference, "reference must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (lineNumber < 1) {
            throw new IllegalArgumentException("lineNumber must be positive");
        }
        this.lineNumber = lineNumber;
    }

    public String reference() {
        return reference;
    }

    public BigDecimal amount() {
        return amount;
    }

    public long lineNumber() {
        return lineNumber;
    }
}
