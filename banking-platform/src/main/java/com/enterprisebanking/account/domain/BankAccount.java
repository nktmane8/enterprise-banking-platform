package com.enterprisebanking.account.domain;

import com.enterprisebanking.customer.domain.CustomerId;

import java.time.Instant;
import java.util.Currency;
import java.util.Objects;

/**
 * Account identity and lifecycle aggregate.
 *
 * This aggregate deliberately does not store or mutate a monetary balance.
 * Posted money movements will be owned by the ledger module; an account
 * balance will be derived from ledger entries or a controlled projection.
 */
public final class BankAccount {

    private final AccountId id;
    private final CustomerId customerId;
    private final AccountType type;
    private final Currency currency;
    private final Instant openedAt;
    private AccountStatus status;

    private BankAccount(
            AccountId id,
            CustomerId customerId,
            AccountType type,
            Currency currency,
            Instant openedAt) {
        this.id = Objects.requireNonNull(id, "account id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customer id must not be null");
        this.type = Objects.requireNonNull(type, "account type must not be null");
        this.currency = Objects.requireNonNull(currency, "currency must not be null");
        this.openedAt = Objects.requireNonNull(openedAt, "openedAt must not be null");
        this.status = AccountStatus.ACTIVE;
    }

    public static BankAccount open(
            CustomerId customerId,
            AccountType type,
            Currency currency,
            Instant openedAt) {
        return new BankAccount(
                AccountId.generate(), customerId, type, currency, openedAt);
    }

    public void freeze() {
        requireStatus(AccountStatus.ACTIVE, "Only an active account can be frozen");
        status = AccountStatus.FROZEN;
    }

    public void unfreeze() {
        requireStatus(AccountStatus.FROZEN, "Only a frozen account can be reactivated");
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed");
        }
        status = AccountStatus.CLOSED;
    }

    private void requireStatus(AccountStatus expected, String message) {
        if (status != expected) {
            throw new IllegalStateException(message);
        }
    }

    public AccountId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public AccountType type() {
        return type;
    }

    public Currency currency() {
        return currency;
    }

    public Instant openedAt() {
        return openedAt;
    }

    public AccountStatus status() {
        return status;
    }
}
