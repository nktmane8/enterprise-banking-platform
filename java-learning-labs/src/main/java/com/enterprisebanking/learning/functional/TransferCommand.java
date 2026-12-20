package com.enterprisebanking.learning.functional;

import java.math.BigDecimal;
import java.util.Objects;

/** Immutable synthetic command used by the functional-interface lesson. */
public record TransferCommand(String reference, BigDecimal amount) {

    public TransferCommand {
        Objects.requireNonNull(reference, "reference must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}
