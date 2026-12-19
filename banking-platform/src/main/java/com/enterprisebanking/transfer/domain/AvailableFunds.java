package com.enterprisebanking.transfer.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * Non-negative available funds supplied to the transfer authorization policy.
 *
 * This value is a snapshot, not a concurrency-control mechanism. Callers must
 * obtain it from an authoritative source and serialize competing debits in the
 * same transaction that coordinates the transfer and ledger posting.
 */
public record AvailableFunds(BigDecimal amount, Currency currency) {
    private static final int MAX_INTEGER_DIGITS = 15;

    public AvailableFunds {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Available funds cannot be negative");
        }

        int allowedFractionDigits = currency.getDefaultFractionDigits();
        if (allowedFractionDigits < 0) {
            throw new IllegalArgumentException("Unsupported currency precision: " + currency);
        }

        BigDecimal normalized = amount.stripTrailingZeros();
        int actualFractionDigits = Math.max(0, normalized.scale());
        if (actualFractionDigits > allowedFractionDigits) {
            throw new IllegalArgumentException(
                    "Available funds exceed the supported precision for " + currency.getCurrencyCode());
        }

        int integerDigits = Math.max(0, normalized.precision() - normalized.scale());
        if (integerDigits > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException(
                    "Available funds exceed the supported 15 integer digits for monetary persistence");
        }
    }
}
