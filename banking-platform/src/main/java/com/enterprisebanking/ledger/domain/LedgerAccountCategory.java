package com.enterprisebanking.ledger.domain;

/**
 * Accounting classification for a chart-of-accounts entry.
 * Normal balance describes the side that increases the account.
 */
public enum LedgerAccountCategory {
    ASSET(EntrySide.DEBIT),
    LIABILITY(EntrySide.CREDIT),
    EQUITY(EntrySide.CREDIT),
    INCOME(EntrySide.CREDIT),
    EXPENSE(EntrySide.DEBIT);

    private final EntrySide normalBalance;

    LedgerAccountCategory(EntrySide normalBalance) {
        this.normalBalance = normalBalance;
    }

    public EntrySide normalBalance() {
        return normalBalance;
    }
}
