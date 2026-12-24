package com.enterprisebanking.learning.sealed;

import java.time.Instant;
import java.util.Objects;

public record AcceptedPayment(String reference, Instant acceptedAt)
        implements PaymentOutcome {

    public AcceptedPayment {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        Objects.requireNonNull(acceptedAt, "acceptedAt must not be null");
    }
}
