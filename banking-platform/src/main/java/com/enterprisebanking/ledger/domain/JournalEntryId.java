package com.enterprisebanking.ledger.domain;

import java.util.Objects;
import java.util.UUID;

/** Stable identity of a journal entry. */
public record JournalEntryId(UUID value) {
    public JournalEntryId {
        Objects.requireNonNull(value, "journal entry id must not be null");
    }

    public static JournalEntryId generate() {
        return new JournalEntryId(UUID.randomUUID());
    }
}
