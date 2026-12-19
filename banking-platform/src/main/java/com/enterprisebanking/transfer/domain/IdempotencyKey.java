package com.enterprisebanking.transfer.domain;

import java.util.Objects;

/** Client-supplied identity for one logical transfer command. */
public record IdempotencyKey(String value) {
    public static final int MAX_LENGTH = 128;

    public IdempotencyKey {
        Objects.requireNonNull(value, "idempotency key must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Idempotency key must not be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Idempotency key must not exceed " + MAX_LENGTH + " characters");
        }
    }
}
