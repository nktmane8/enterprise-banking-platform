package com.enterprisebanking.account.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TransferAmountTest {
    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency JPY = Currency.getInstance("JPY");
    private static final Currency KWD = Currency.getInstance("KWD");

    @Test
    void acceptsPositiveAmountWithinCurrencyPrecision() {
        TransferAmount amount = new TransferAmount(new BigDecimal("125.50"), USD);
        assertEquals(new BigDecimal("125.50"), amount.value());
        assertEquals(USD, amount.currency());
    }

    @Test
    void acceptsTrailingZerosBeyondCurrencyScale() {
        assertDoesNotThrow(() -> new TransferAmount(new BigDecimal("10.000"), USD));
    }

    @Test
    void rejectsZeroAndNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new TransferAmount(new BigDecimal("0.00"), USD));
        assertThrows(IllegalArgumentException.class, () -> new TransferAmount(new BigDecimal("-1.00"), USD));
    }

    @Test
    void rejectsPrecisionBeyondCurrencyMinorUnits() {
        assertThrows(IllegalArgumentException.class, () -> new TransferAmount(new BigDecimal("10.001"), USD));
        assertThrows(IllegalArgumentException.class, () -> new TransferAmount(new BigDecimal("10.5"), JPY));
    }

    @Test
    void supportsCurrenciesWithThreeFractionDigits() {
        assertDoesNotThrow(() -> new TransferAmount(new BigDecimal("12.345"), KWD));
    }

    @Test
    void acceptsMaximumFifteenIntegerDigits() {
        assertDoesNotThrow(() -> new TransferAmount(new BigDecimal("999999999999999.99"), USD));
    }

    @Test
    void rejectsAmountsThatOverflowNumericNineteenFourColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> new TransferAmount(new BigDecimal("1000000000000000.00"), USD));
        assertThrows(IllegalArgumentException.class,
                () -> new TransferAmount(new BigDecimal("1E+15"), USD));
    }

    @Test
    void rejectsNullValueOrCurrency() {
        assertThrows(NullPointerException.class, () -> new TransferAmount(null, USD));
        assertThrows(NullPointerException.class, () -> new TransferAmount(new BigDecimal("1.00"), null));
    }
}
