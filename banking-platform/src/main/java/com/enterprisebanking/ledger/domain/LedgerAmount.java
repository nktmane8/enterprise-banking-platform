package com.enterprisebanking.ledger.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/** Positive, exact monetary amount used on a journal line. */
public record LedgerAmount(BigDecimal value, Currency currency) {
    public LedgerAmount {
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Ledger amount must be greater than zero");
        }
        int precision = currency.getDefaultFractionDigits();
        if (precision < 0) {
            throw new IllegalArgumentException("Unsupported currency precision: " + currency);
        }
        int actualScale = Math.max(0, value.stripTrailingZeros().scale());
        if (actualScale > precision) {
            throw new IllegalArgumentException(
                    "Amount exceeds the supported precision for " + currency.getCurrencyCode());
        }
    }
}
