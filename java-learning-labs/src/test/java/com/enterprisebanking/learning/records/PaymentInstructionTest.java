package com.enterprisebanking.learning.records;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentInstructionTest {

    @Test
    void recordProvidesValueEqualityAndComponentAccessors() {
        PaymentInstruction first = instruction(new ArrayList<>(List.of("MOBILE", "RETAIL")));
        PaymentInstruction second = instruction(List.of("MOBILE", "RETAIL"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("PAY-1001", first.reference());
        assertEquals(new BigDecimal("125.00"), first.amount());
    }

    @Test
    void constructorAndAccessorDefensivelyProtectMutableCollection() {
        List<String> source = new ArrayList<>(List.of("MOBILE"));
        PaymentInstruction instruction = instruction(source);
        source.add("MUTATED");

        assertEquals(List.of("MOBILE"), instruction.tags());
        assertNotSame(source, instruction.tags());
        assertThrows(UnsupportedOperationException.class,
                () -> instruction.tags().add("WEB"));
    }

    @Test
    void rejectsInvalidComponentsAtConstructionBoundary() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentInstruction(" ", new BigDecimal("1.00"),
                        Currency.getInstance("INR"), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentInstruction("PAY-1", BigDecimal.ZERO,
                        Currency.getInstance("INR"), List.of()));
        assertThrows(NullPointerException.class,
                () -> new PaymentInstruction("PAY-1", BigDecimal.ONE,
                        Currency.getInstance("INR"), null));
    }

    private static PaymentInstruction instruction(List<String> tags) {
        return new PaymentInstruction("PAY-1001", new BigDecimal("125.00"),
                Currency.getInstance("INR"), tags);
    }
}
