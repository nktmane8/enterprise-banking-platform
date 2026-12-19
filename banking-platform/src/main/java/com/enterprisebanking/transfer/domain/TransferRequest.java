package com.enterprisebanking.transfer.domain;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;

import java.util.Currency;
import java.util.Objects;

/**
 * Validated transfer instruction. This describes a command, not a posted
 * financial movement. Posting belongs to the transactional transfer/ledger workflow.
 */
public record TransferRequest(
        CustomerId initiatedBy,
        IdempotencyKey idempotencyKey,
        AccountId sourceAccountId,
        Currency sourceCurrency,
        AccountId destinationAccountId,
        Currency destinationCurrency,
        TransferAmount amount) {

    public TransferRequest {
        Objects.requireNonNull(initiatedBy, "initiating customer must not be null");
        Objects.requireNonNull(idempotencyKey, "idempotency key must not be null");
        Objects.requireNonNull(sourceAccountId, "source account id must not be null");
        Objects.requireNonNull(sourceCurrency, "source currency must not be null");
        Objects.requireNonNull(destinationAccountId, "destination account id must not be null");
        Objects.requireNonNull(destinationCurrency, "destination currency must not be null");
        Objects.requireNonNull(amount, "amount must not be null");

        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        if (!sourceCurrency.equals(destinationCurrency)) {
            throw new IllegalArgumentException("Cross-currency transfers require an explicit FX workflow");
        }
        if (!amount.currency().equals(sourceCurrency)) {
            throw new IllegalArgumentException("Transfer amount currency must match source account currency");
        }
    }

    /**
     * Compares the complete transfer instruction using numeric amount
     * equality, independent of BigDecimal scale.
     */
    public boolean isEquivalentTo(TransferRequest other) {
        return other != null
                && initiatedBy.equals(other.initiatedBy)
                && idempotencyKey.equals(other.idempotencyKey)
                && sourceAccountId.equals(other.sourceAccountId)
                && sourceCurrency.equals(other.sourceCurrency)
                && destinationAccountId.equals(other.destinationAccountId)
                && destinationCurrency.equals(other.destinationCurrency)
                && amount.currency().equals(other.amount.currency())
                && amount.value().compareTo(other.amount.value()) == 0;
    }

    public TransferRequestFingerprint fingerprint() {
        return TransferRequestFingerprint.from(this);
    }
}
