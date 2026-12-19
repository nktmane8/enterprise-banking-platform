package com.enterprisebanking.learning.collections;

/** Signals reuse of an idempotency key with a different request fingerprint. */
public final class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String message) {
        super(message);
    }
}
