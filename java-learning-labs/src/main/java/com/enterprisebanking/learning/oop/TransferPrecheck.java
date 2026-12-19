package com.enterprisebanking.learning.oop;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Demonstrates composition by applying a fixed, ordered set of transfer rules.
 *
 * This is a learning example only. It does not authorize or execute a transfer.
 */
public final class TransferPrecheck {

    private final List<TransferRule> rules;

    public TransferPrecheck(List<TransferRule> rules) {
        Objects.requireNonNull(rules, "rules must not be null");
        this.rules = List.copyOf(rules);
        if (this.rules.isEmpty()) {
            throw new IllegalArgumentException("At least one transfer rule is required");
        }
    }

    public void validate(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        for (TransferRule rule : rules) {
            rule.validate(amount);
        }
    }
}
