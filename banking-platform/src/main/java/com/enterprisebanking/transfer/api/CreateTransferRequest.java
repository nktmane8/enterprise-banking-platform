package com.enterprisebanking.transfer.api;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

/** HTTP payload for an internal same-currency transfer. The actor is never client supplied. */
public record CreateTransferRequest(
        @NotBlank @Size(max = 128) String idempotencyKey,
        @NotBlank @Pattern(regexp = "(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        String sourceAccountId,
        @NotBlank @Pattern(regexp = "(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        String destinationAccountId,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String sourceCurrency,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String destinationCurrency,
        @NotBlank @Size(max = 20) @Pattern(regexp = "(?:0|[1-9][0-9]{0,14})(?:\\.[0-9]{1,3})?")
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
