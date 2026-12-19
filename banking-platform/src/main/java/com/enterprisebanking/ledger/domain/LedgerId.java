package com.enterprisebanking.ledger.domain;

import java.util.Objects;
import java.util.UUID;

/** Stable identity of a ledger that scopes its chart-of-accounts codes. */
public record LedgerId(UUID value) {
    public LedgerId {
        Objects.requireNonNull(value, "ledger id must not be null");
    }

    public static LedgerId generate() {
        return new LedgerId(UUID.randomUUID());
    }
}
