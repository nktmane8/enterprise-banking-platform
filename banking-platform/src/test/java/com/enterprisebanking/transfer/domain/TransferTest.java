package com.enterprisebanking.transfer.domain;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-19T08:00:00Z");
    private static final Instant NEXT = CREATED_AT.plusSeconds(1);
    private static final Instant LATER = CREATED_AT.plusSeconds(2);
    private static final Currency INR = Currency.getInstance("INR");

    @Test
    void initiatesTransferInInitiatedState() {
        Transfer transfer = initiated();

        assertEquals(TransferStatus.INITIATED, transfer.status());
        assertEquals(CREATED_AT, transfer.createdAt());
        assertEquals(CREATED_AT, transfer.updatedAt());
        assertNull(transfer.failureCode());
    }

    @Test
    void movesFromInitiatedToProcessing() {
        assertEquals(TransferStatus.PROCESSING, initiated().startProcessing(NEXT).status());
    }

    @Test
    void movesFromProcessingToSucceeded() {
        Transfer succeeded = initiated().startProcessing(NEXT).markSucceeded(LATER);

        assertEquals(TransferStatus.SUCCEEDED, succeeded.status());
        assertNull(succeeded.failureCode());
    }

    @Test
    void movesFromProcessingToPendingAndThenUnknown() {
        Transfer unknown = initiated().startProcessing(NEXT)
                .markPending(LATER)
                .markUnknown(LATER.plusSeconds(1));

        assertEquals(TransferStatus.UNKNOWN, unknown.status());
    }

    @Test
    void resolvesUnknownOutcomeAsSucceeded() {
        Transfer succeeded = initiated().startProcessing(NEXT)
                .markUnknown(LATER)
                .markSucceeded(LATER.plusSeconds(1));

        assertEquals(TransferStatus.SUCCEEDED, succeeded.status());
    }

    @Test
    void resolvesUnknownOutcomeAsDefinitivelyFailed() {
        Transfer failed = initiated().startProcessing(NEXT)
                .markUnknown(LATER)
                .markFailed("PROVIDER_CONFIRMED_DECLINE", LATER.plusSeconds(1));

        assertEquals(TransferStatus.FAILED, failed.status());
        assertEquals("PROVIDER_CONFIRMED_DECLINE", failed.failureCode());
    }

    @Test
    void permitsPendingTransferToResumeProcessing() {
        Transfer processing = initiated().startProcessing(NEXT)
                .markPending(LATER)
                .startProcessing(LATER.plusSeconds(1));

        assertEquals(TransferStatus.PROCESSING, processing.status());
    }

    @Test
    void requiresFailureCodeForFailedTransfer() {
        assertThrows(NullPointerException.class,
                () -> initiated().markFailed(null, NEXT));
        assertThrows(IllegalArgumentException.class,
                () -> initiated().markFailed(" ", NEXT));
    }

    @Test
    void transitionReturnsANewAggregateWithoutMutatingTheOriginal() {
        Transfer original = initiated();
        Transfer processing = original.startProcessing(NEXT);

        assertEquals(TransferStatus.INITIATED, original.status());
        assertEquals(TransferStatus.PROCESSING, processing.status());
        assertEquals(original.id(), processing.id());
    }

    @Test
    void rejectsIllegalStateTransition() {
        assertThrows(IllegalStateException.class, () -> initiated().markSucceeded(NEXT));
        assertThrows(IllegalStateException.class, () -> initiated().markUnknown(NEXT));
    }

    @Test
    void failedTransferIsTerminal() {
        Transfer failed = initiated().markFailed("VALIDATION_FAILED", NEXT);

        assertThrows(IllegalStateException.class, () -> failed.startProcessing(LATER));
        assertThrows(IllegalStateException.class, () -> failed.markSucceeded(LATER));
    }

    @Test
    void onlySucceededTransferCanBeMarkedReversed() {
        assertThrows(IllegalStateException.class, () -> initiated().markReversed(NEXT));

        Transfer reversed = initiated().startProcessing(NEXT)
                .markSucceeded(LATER)
                .markReversed(LATER.plusSeconds(1));

        assertEquals(TransferStatus.REVERSED, reversed.status());
    }

    @Test
    void reversedTransferIsTerminal() {
        Transfer reversed = initiated().startProcessing(NEXT)
                .markSucceeded(LATER)
                .markReversed(LATER.plusSeconds(1));

        assertThrows(IllegalStateException.class,
                () -> reversed.startProcessing(LATER.plusSeconds(2)));
    }

    @Test
    void rejectsTransitionTimestampEarlierThanPreviousUpdate() {
        Transfer processing = initiated().startProcessing(NEXT);

        assertThrows(IllegalArgumentException.class,
                () -> processing.markSucceeded(CREATED_AT));
    }

    @Test
    void rejectsUpdatedAtEarlierThanCreatedAt() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer(
                TransferId.generate(), request(), TransferStatus.INITIATED,
                LATER, CREATED_AT, null));
    }

    private static Transfer initiated() {
        return Transfer.initiate(TransferId.generate(), request(), CREATED_AT);
    }

    private static TransferRequest request() {
        CustomerId customer = new CustomerId(UUID.fromString(
                "00000000-0000-0000-0000-000000000001"));
        AccountId source = new AccountId(UUID.fromString(
                "00000000-0000-0000-0000-000000000002"));
        AccountId destination = new AccountId(UUID.fromString(
                "00000000-0000-0000-0000-000000000003"));
        return new TransferRequest(customer, new IdempotencyKey("transfer-lifecycle-test"),
                source, INR, destination, INR,
                new TransferAmount(new BigDecimal("100.00"), INR));
    }
}
