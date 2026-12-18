package com.enterprisebanking.customer.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Stable internal identifier for a customer.
 *
 * Customer identity is intentionally separate from names, email addresses and
 * government identifiers, which are mutable or sensitive attributes.
 */
public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, "customer id must not be null");
    }

    public static CustomerId generate() {
        return new CustomerId(UUID.randomUUID());
    }
}
