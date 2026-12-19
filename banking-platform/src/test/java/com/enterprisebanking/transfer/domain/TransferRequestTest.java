package com.enterprisebanking.transfer.domain;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransferRequestTest {
    private static final CustomerId CUSTOMER =
            new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId SOURCE =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final AccountId DESTINATION =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000003"));
    private static final Currency INR = Currency.getInstance("INR");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void acceptsAValidSameCurrencyTransferRequest() {
        TransferRequest request = request("transfer-001", "100.00");
        assertEquals(SOURCE, request.sourceAccountId());
        assertEquals(DESTINATION, request.destinationAccountId());
        assertEquals(INR, request.amount().currency());
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThrows(NullPointerException.class, () -> new TransferRequest(
                null, key(), SOURCE, INR, DESTINATION, INR, amount("100.00")));
        assertThrows(NullPointerException.class, () -> new TransferRequest(
                CUSTOMER, null, SOURCE, INR, DESTINATION, INR, amount("100.00")));
        assertThrows(NullPointerException.class, () -> new TransferRequest(
                CUSTOMER, key(), SOURCE, INR, DESTINATION, INR, null));
    }

    @Test
    void rejectsTransferToTheSameAccount() {
        assertThrows(IllegalArgumentException.class, () -> new TransferRequest(
                CUSTOMER, key(), SOURCE, INR, SOURCE, INR, amount("100.00")));
    }

    @Test
    void rejectsCrossCurrencyTransferWithoutAnFxWorkflow() {
        assertThrows(IllegalArgumentException.class, () -> new TransferRequest(
                CUSTOMER, key(), SOURCE, INR, DESTINATION, USD, amount("100.00")));
    }

    @Test
    void rejectsAmountCurrencyThatDoesNotMatchSourceCurrency() {
        assertThrows(IllegalArgumentException.class, () -> new TransferRequest(
                CUSTOMER, key(), SOURCE, INR, DESTINATION, INR,
                new TransferAmount(new BigDecimal("100.00"), USD)));
    }

    @Test
    void producesTheSameFingerprintForEquivalentDecimalRepresentations() {
        assertEquals(request("transfer-001", "100.0").fingerprint(),
                request("transfer-001", "100.00").fingerprint());
    }

    @Test
    void excludesIdempotencyKeyFromTheBusinessPayloadFingerprint() {
        assertEquals(request("key-a", "100.00").fingerprint(),
                request("key-b", "100.00").fingerprint());
    }

    @Test
    void changesFingerprintWhenAmountChanges() {
        assertNotEquals(request("key-a", "100.00").fingerprint(),
                request("key-a", "101.00").fingerprint());
    }

    @Test
    void changesFingerprintWhenInitiatingCustomerChanges() {
        TransferRequest otherCustomer = new TransferRequest(
                new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000099")),
                key(), SOURCE, INR, DESTINATION, INR, amount("100.00"));
        assertNotEquals(request("key-a", "100.00").fingerprint(), otherCustomer.fingerprint());
    }

    @Test
    void rejectsBlankOrOversizedIdempotencyKeys() {
        assertThrows(IllegalArgumentException.class, () -> new IdempotencyKey("  "));
        assertThrows(IllegalArgumentException.class,
                () -> new IdempotencyKey("x".repeat(IdempotencyKey.MAX_LENGTH + 1)));
    }

    @Test
    void rejectsNullIdempotencyKey() {
        assertThrows(NullPointerException.class, () -> new IdempotencyKey(null));
    }

    private static TransferRequest request(String key, String value) {
        return new TransferRequest(CUSTOMER, new IdempotencyKey(key),
                SOURCE, INR, DESTINATION, INR, amount(value));
    }

    private static IdempotencyKey key() {
        return new IdempotencyKey("transfer-test-key");
    }

    private static TransferAmount amount(String value) {
        return new TransferAmount(new BigDecimal(value), INR);
    }
}
