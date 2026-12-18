package com.enterprisebanking.ledger.domain;

import java.util.Objects;

/** Immutable posting instruction against one ledger account. */
public record JournalLine(LedgerAccountId ledgerAccountId, EntrySide side, LedgerAmount amount) {
    public JournalLine {
        Objects.requireNonNull(ledgerAccountId, "ledger account id must not be null");
        Objects.requireNonNull(side, "entry side must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
    }

    public JournalLine reversed() {
        return new JournalLine(ledgerAccountId, side.opposite(), amount);
    }
}
