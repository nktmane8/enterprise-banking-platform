package com.enterprisebanking.ledger.domain;

import java.util.Objects;
import java.util.UUID;

/** Stable identity of a ledger (chart-of-accounts) account. */
public record LedgerAccountId(UUID value) {
    public LedgerAccountId {
        Objects.requireNonNull(value, "ledger account id must not be null");
    }

    public static LedgerAccountId generate() {
        return new LedgerAccountId(UUID.randomUUID());
    }
}
