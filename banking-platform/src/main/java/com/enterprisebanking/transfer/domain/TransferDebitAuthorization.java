package com.enterprisebanking.transfer.domain;

import com.enterprisebanking.account.domain.TransferAmount;

import java.util.Objects;

/**
 * Pure initial no-overdraft policy for authorizing an internal transfer debit.
 *
 * This check does not reserve funds and is not safe against concurrent debits
 * when used on an independently read balance snapshot. A future application
 * workflow must combine account-level serialization or an atomic conditional
 * reservation with transfer idempotency and ledger posting.
 */
public final class TransferDebitAuthorization {

    public void authorize(TransferAmount transferAmount, AvailableFunds availableFunds) {
        Objects.requireNonNull(transferAmount, "transferAmount must not be null");
        Objects.requireNonNull(availableFunds, "availableFunds must not be null");

        if (!transferAmount.currency().equals(availableFunds.currency())) {
            throw new IllegalArgumentException(
                    "Transfer amount currency must match available-funds currency");
        }

        if (transferAmount.value().compareTo(availableFunds.amount()) > 0) {
            throw new InsufficientFundsException();
        }
    }
}
