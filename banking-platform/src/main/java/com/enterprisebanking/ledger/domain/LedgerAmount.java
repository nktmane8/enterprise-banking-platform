package com.enterprisebanking.ledger.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/** Positive exact journal amount aligned with PostgreSQL NUMERIC(19,4). */
public record LedgerAmount(BigDecimal value, Currency currency) {
    private static final int MAX_INTEGER_DIGITS = 15;

    public LedgerAmount {
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Ledger amount must be greater than zero");
        }
        int allowedFractionDigits = currency.getDefaultFractionDigits();
        if (allowedFractionDigits < 0) {
            throw new IllegalArgumentException("Unsupported currency precision: " + currency);
        }

        BigDecimal normalized = value.stripTrailingZeros();
        int actualFractionDigits = Math.max(0, normalized.scale());
        if (actualFractionDigits > allowedFractionDigits) {
            throw new IllegalArgumentException(
                    "Amount exceeds the supported precision for " + currency.getCurrencyCode());
        }
        int integerDigits = Math.max(0, normalized.precision() - normalized.scale());
        if (integerDigits > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException(
                    "Amount exceeds the supported 15 integer digits for monetary persistence");
        }
    }
}
