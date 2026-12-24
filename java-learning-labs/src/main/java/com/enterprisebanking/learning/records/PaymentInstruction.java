package com.enterprisebanking.learning.records;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * Immutable synthetic payment request used to demonstrate Java records.
 * All values are educational fixtures; this is not a payment API contract.
 */
public record PaymentInstruction(
        String reference,
        BigDecimal amount,
        Currency currency,
        List<String> tags) {

    public PaymentInstruction {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        tags = List.copyOf(Objects.requireNonNull(tags, "tags must not be null"));
    }
}
