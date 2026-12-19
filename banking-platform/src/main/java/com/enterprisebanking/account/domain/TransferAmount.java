package com.enterprisebanking.account.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * Immutable monetary amount used at the transfer boundary.
 *
 * The integral precision is capped at 15 digits to match the platform's
 * PostgreSQL NUMERIC(19,4) monetary columns. No FX conversion or rounding occurs.
 */
public record TransferAmount(BigDecimal value, Currency currency) {
    private static final int MAX_INTEGER_DIGITS = 15;

    public TransferAmount {
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(currency, "currency must not be null");

        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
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
