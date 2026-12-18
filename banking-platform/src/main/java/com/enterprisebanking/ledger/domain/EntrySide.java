package com.enterprisebanking.ledger.domain;

/** Debit or credit side of a double-entry journal line. */
public enum EntrySide {
    DEBIT,
    CREDIT;

    public EntrySide opposite() {
        return this == DEBIT ? CREDIT : DEBIT;
    }
}
