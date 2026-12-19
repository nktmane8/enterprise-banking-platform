package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.LedgerAccountId;

public final class LedgerAccountConflictException extends RuntimeException {
    public LedgerAccountConflictException(LedgerAccountId accountId) {
        super("Ledger account snapshot is stale or no longer active: " + accountId.value());
    }
}
