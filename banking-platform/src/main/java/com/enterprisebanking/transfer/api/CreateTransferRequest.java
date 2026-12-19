package com.enterprisebanking.transfer.api;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;

import java.math.BigDecimal;
import java.util.Currency;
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
        Currency source = Currency.getInstance(sourceCurrency);
        Currency destination = Currency.getInstance(destinationCurrency);
        return new TransferRequest(
                authenticatedCustomer,
                new IdempotencyKey(idempotencyKey),
                new AccountId(UUID.fromString(sourceAccountId)),
                source,
                new AccountId(UUID.fromString(destinationAccountId)),
                destination,
                new TransferAmount(new BigDecimal(amount), source));
    }
}
