package com.enterprisebanking.transfer.api;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.UUID;

/** HTTP payload for an internal same-currency transfer. The actor is never client supplied. */
public record CreateTransferRequest(
        String idempotencyKey,
        String sourceAccountId,
        String destinationAccountId,
        String sourceCurrency,
        String destinationCurrency,
        String amount) {

    public TransferRequest toCommand(CustomerId authenticatedCustomer) {
        Currency source = Currency.getInstance(requireText(sourceCurrency, "sourceCurrency"));
        Currency destination = Currency.getInstance(requireText(destinationCurrency, "destinationCurrency"));
        return new TransferRequest(
                authenticatedCustomer,
                new IdempotencyKey(requireText(idempotencyKey, "idempotencyKey")),
                new AccountId(UUID.fromString(requireText(sourceAccountId, "sourceAccountId"))),
                source,
                new AccountId(UUID.fromString(requireText(destinationAccountId, "destinationAccountId"))),
                destination,
                new TransferAmount(new BigDecimal(requireText(amount, "amount")), source));
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must be provided");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
