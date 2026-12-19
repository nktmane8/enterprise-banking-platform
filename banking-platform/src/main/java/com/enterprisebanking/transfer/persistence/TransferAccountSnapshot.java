package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.AccountStatus;
import com.enterprisebanking.account.domain.AccountType;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record TransferAccountSnapshot(
        AccountId accountId,
        CustomerId customerId,
        AccountType accountType,
        Currency currency,
        AccountStatus status,
        LedgerAccountId ledgerAccountId,
        LedgerAccountStatus ledgerAccountStatus,
        BigDecimal availableBalance,
        long version) {

    public TransferAccountSnapshot {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(accountType, "accountType must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(ledgerAccountId, "ledgerAccountId must not be null");
        Objects.requireNonNull(ledgerAccountStatus, "ledgerAccountStatus must not be null");
        Objects.requireNonNull(availableBalance, "availableBalance must not be null");
        if (availableBalance.signum() < 0 || version < 1) {
            throw new IllegalArgumentException("Account balance must be non-negative and version positive");
        }
    }
}
