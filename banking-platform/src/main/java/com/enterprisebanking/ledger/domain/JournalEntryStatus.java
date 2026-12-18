package com.enterprisebanking.ledger.domain;

/** Draft entries may be validated and posted; posted entries are immutable. */
public enum JournalEntryStatus {
    DRAFT,
    POSTED
}
