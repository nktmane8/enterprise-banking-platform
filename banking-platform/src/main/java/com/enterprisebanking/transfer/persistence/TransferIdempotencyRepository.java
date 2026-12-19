package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferStatus;

import java.time.Instant;
import java.util.Optional;

public interface TransferIdempotencyRepository {
    enum ReservationDisposition {
        CREATED,
        REPLAYED
    }

    record ReservationOutcome(
            TransferIdempotencyReservation reservation,
            ReservationDisposition disposition) {
    }

    ReservationOutcome reserve(
            TransferRequest request,
            TransferId transferId,
            Instant reservedAt);

    Optional<TransferIdempotencyReservation> find(
            com.enterprisebanking.customer.domain.CustomerId customerId,
            com.enterprisebanking.transfer.domain.IdempotencyKey idempotencyKey);

    void updateStatus(
            TransferIdempotencyReservation expected,
            TransferStatus nextStatus,
            Instant updatedAt);
}
