package com.enterprisebanking.ledger.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LedgerAmountTest {
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void acceptsMaximumFifteenIntegerDigits() {
        assertDoesNotThrow(() -> new LedgerAmount(new BigDecimal("999999999999999.9999"), USD));
    }

    @Test
    void rejectsAmountsThatOverflowNumericNineteenFourColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> new LedgerAmount(new BigDecimal("1000000000000000.0000"), USD));
    }
}
