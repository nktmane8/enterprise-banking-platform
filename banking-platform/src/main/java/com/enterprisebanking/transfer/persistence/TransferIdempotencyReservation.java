package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequestFingerprint;
import com.enterprisebanking.transfer.domain.TransferStatus;

import java.time.Instant;
import java.util.Objects;

public record TransferIdempotencyReservation(
        CustomerId initiatingCustomer,
        IdempotencyKey idempotencyKey,
        TransferRequestFingerprint fingerprint,
        TransferId transferId,
        TransferStatus status,
        long version,
        Instant createdAt,
        Instant updatedAt) {

    public TransferIdempotencyReservation {
        Objects.requireNonNull(initiatingCustomer, "initiating customer must not be null");
        Objects.requireNonNull(idempotencyKey, "idempotency key must not be null");
        Objects.requireNonNull(fingerprint, "fingerprint must not be null");
        Objects.requireNonNull(transferId, "transfer id must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        if (version < 1) {
            throw new IllegalArgumentException("reservation version must be positive");
        }
    }
}
