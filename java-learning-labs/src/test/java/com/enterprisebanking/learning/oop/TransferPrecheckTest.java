package com.enterprisebanking.learning.oop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferPrecheckTest {

    @Test
    void executesComposedRulesInConfiguredOrder() {
        List<String> executed = new ArrayList<>();
        TransferPrecheck precheck = new TransferPrecheck(List.of(
                amount -> executed.add("ownership"),
                amount -> executed.add("limit"),
                amount -> executed.add("risk")));

        precheck.validate(new BigDecimal("25.00"));

        assertEquals(List.of("ownership", "limit", "risk"), executed);
    }

    @Test
    void stopsAtFirstRejectedRuleAndPropagatesFailure() {
        AtomicBoolean laterRuleExecuted = new AtomicBoolean();
        TransferPrecheck precheck = new TransferPrecheck(List.of(
                amount -> {
                    throw new IllegalArgumentException("Synthetic rule rejection");
                },
                amount -> laterRuleExecuted.set(true)));

        assertThrows(IllegalArgumentException.class,
                () -> precheck.validate(new BigDecimal("25.00")));
        assertFalse(laterRuleExecuted.get());
    }

    @Test
    void rejectsAnEmptyRuleSet() {
        assertThrows(IllegalArgumentException.class,
                () -> new TransferPrecheck(List.of()));
    }

    @Test
    void rejectsNullRuleCollectionAndNullRules() {
        assertThrows(NullPointerException.class, () -> new TransferPrecheck(null));
        assertThrows(NullPointerException.class,
                () -> new TransferPrecheck(java.util.Arrays.asList((TransferRule) null)));
    }

    @Test
    void rejectsNullAmountBeforeInvokingAnyRule() {
        AtomicBoolean executed = new AtomicBoolean();
        TransferPrecheck precheck = new TransferPrecheck(List.of(
                amount -> executed.set(true)));

        assertThrows(NullPointerException.class, () -> precheck.validate(null));
        assertFalse(executed.get());
    }
}
