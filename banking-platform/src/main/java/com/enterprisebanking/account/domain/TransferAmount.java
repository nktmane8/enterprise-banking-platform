package com.enterprisebanking.account.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * Immutable monetary amount used at the transfer boundary.
 *
 * This type validates positivity and currency precision. It deliberately does
 * not perform FX conversion or rounding: those require explicit business rules.
 */
public record TransferAmount(BigDecimal value, Currency currency) {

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

        int actualFractionDigits = Math.max(0, value.stripTrailingZeros().scale());
        if (actualFractionDigits > allowedFractionDigits) {
            throw new IllegalArgumentException(
                    "Amount exceeds the supported precision for " + currency.getCurrencyCode());
        }
    }
}
