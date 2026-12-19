package com.enterprisebanking.transfer.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable transfer lifecycle aggregate.
 *
 * Construction is restricted to the INITIATED state. All later states must be
 * reached through validated transitions. This aggregate does not move money,
 * authorize balances, persist state or post ledger entries.
 */
public final class Transfer {
    private final TransferId id;
    private final TransferRequest request;
    private final TransferStatus status;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final String failureCode;

    private Transfer(
            TransferId id,
            TransferRequest request,
            TransferStatus status,
            Instant createdAt,
            Instant updatedAt,
            String failureCode) {
        this.id = Objects.requireNonNull(id, "transfer id must not be null");
        this.request = Objects.requireNonNull(request, "transfer request must not be null");
        this.status = Objects.requireNonNull(status, "transfer status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt must not be before createdAt");
        }
        if (status == TransferStatus.FAILED) {
            this.failureCode = requireText(failureCode, "failure code");
        } else {
            if (failureCode != null) {
                throw new IllegalArgumentException("failure code is only valid for FAILED transfers");
            }
            this.failureCode = null;
        }
    }

    public static Transfer initiate(TransferId id, TransferRequest request, Instant initiatedAt) {
        return new Transfer(id, request, TransferStatus.INITIATED,
                initiatedAt, initiatedAt, null);
    }

    public Transfer startProcessing(Instant at) {
        return transitionTo(TransferStatus.PROCESSING, at, null);
    }

    public Transfer markPending(Instant at) {
        return transitionTo(TransferStatus.PENDING, at, null);
    }

    public Transfer markUnknown(Instant at) {
        return transitionTo(TransferStatus.UNKNOWN, at, null);
    }

    public Transfer markSucceeded(Instant at) {
        return transitionTo(TransferStatus.SUCCEEDED, at, null);
    }

    public Transfer markFailed(String code, Instant at) {
        return transitionTo(TransferStatus.FAILED, at, requireText(code, "failure code"));
    }

    /**
     * Call only after a compensating ledger journal has been successfully
     * posted. This state transition does not itself create the journal.
     */
    public Transfer markReversed(Instant at) {
        return transitionTo(TransferStatus.REVERSED, at, null);
    }

    /**
     * Validates that {@code next} is a legitimate successor of this persisted
     * snapshot. Identity, command data and creation time are immutable.
     */
    public void validateSuccessor(Transfer next) {
        Objects.requireNonNull(next, "next transfer must not be null");
        if (!id.equals(next.id)) {
            throw new IllegalArgumentException("Transfer id cannot change during update");
        }
        if (!request.isEquivalentTo(next.request)) {
            throw new IllegalArgumentException("Transfer request cannot change during update");
        }
        if (!createdAt.equals(next.createdAt)) {
            throw new IllegalArgumentException("Transfer creation time cannot change during update");
        }
        if (next.updatedAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Transfer update time cannot move backwards");
        }
        if (!isAllowed(status, next.status)) {
            throw new IllegalArgumentException(
                    "Invalid transfer transition: " + status + " -> " + next.status);
        }
    }

    private Transfer transitionTo(TransferStatus target, Instant at, String targetFailureCode) {
        Objects.requireNonNull(target, "target status must not be null");
        Objects.requireNonNull(at, "transition time must not be null");

        if (at.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Transition time must not be before the previous update");
        }
        if (!isAllowed(status, target)) {
            throw new IllegalStateException("Invalid transfer transition: " + status + " -> " + target);
        }
        return new Transfer(id, request, target, createdAt, at, targetFailureCode);
    }

    private static boolean isAllowed(TransferStatus current, TransferStatus target) {
        return switch (current) {
            case INITIATED -> target == TransferStatus.PROCESSING || target == TransferStatus.FAILED;
            case PROCESSING -> target == TransferStatus.PENDING
                    || target == TransferStatus.UNKNOWN
                    || target == TransferStatus.SUCCEEDED
                    || target == TransferStatus.FAILED;
            case PENDING -> target == TransferStatus.PROCESSING
                    || target == TransferStatus.UNKNOWN
                    || target == TransferStatus.SUCCEEDED
                    || target == TransferStatus.FAILED;
            case UNKNOWN -> target == TransferStatus.PENDING
                    || target == TransferStatus.SUCCEEDED
                    || target == TransferStatus.FAILED;
            case SUCCEEDED -> target == TransferStatus.REVERSED;
            case FAILED, REVERSED -> false;
        };
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        if (value.length() > 128) {
            throw new IllegalArgumentException(field + " must not exceed 128 characters");
        }
        return value;
    }

    public TransferId id() { return id; }
    public TransferRequest request() { return request; }
    public TransferStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public String failureCode() { return failureCode; }
}
