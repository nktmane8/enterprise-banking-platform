package com.enterprisebanking.outbox;

import java.time.Duration;
import java.util.Objects;

public record OutboxRetryPolicy(Duration initialDelay, Duration maximumDelay) {
    public OutboxRetryPolicy {
        Objects.requireNonNull(initialDelay, "initialDelay must not be null");
        Objects.requireNonNull(maximumDelay, "maximumDelay must not be null");
        if (initialDelay.isZero() || initialDelay.isNegative()
                || maximumDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException("Retry delays must be positive and maximum >= initial");
        }
    }

    public Duration delayForAttempt(int attempt) {
        if (attempt < 1) {
            throw new IllegalArgumentException("Attempt must be positive");
        }
        int exponent = Math.min(attempt - 1, 30);
        long multiplier = 1L << exponent;
        long initialMillis = initialDelay.toMillis();
        long maximumMillis = maximumDelay.toMillis();
        long calculated;
        try {
            calculated = Math.multiplyExact(initialMillis, multiplier);
        } catch (ArithmeticException overflow) {
            calculated = maximumMillis;
        }
        return Duration.ofMillis(Math.min(calculated, maximumMillis));
    }
}
