package com.enterprisebanking.learning.core;

import java.util.Locale;
import java.util.Objects;

/**
 * Immutable synthetic customer reference used by the Java learning exercises.
 *
 * Identity is the combination of issuer and value. This is a teaching model,
 * not a real customer identifier or a production identity type.
 */
public final class CustomerReference {

    private final String issuer;
    private final String value;

    public CustomerReference(String issuer, String value) {
        this.issuer = normalizeIssuer(issuer);
        this.value = normalizeValue(value);
    }

    private static String normalizeIssuer(String issuer) {
        Objects.requireNonNull(issuer, "issuer must not be null");
        String normalized = issuer.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("issuer must not be blank");
        }
        return normalized;
    }

    private static String normalizeValue(String value) {
        Objects.requireNonNull(value, "value must not be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("value must not be blank");
        }
        return normalized;
    }

    public String issuer() {
        return issuer;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object candidate) {
        if (this == candidate) {
            return true;
        }
        if (!(candidate instanceof CustomerReference other)) {
            return false;
        }
        return issuer.equals(other.issuer) && value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(issuer, value);
    }

    @Override
    public String toString() {
        return "CustomerReference[issuer=" + issuer + ", value=" + value + "]";
    }
}