package com.enterprisebanking.transfer.domain;

import java.util.Objects;
import java.util.UUID;

/** Opaque server-generated identity for one transfer lifecycle. */
public record TransferId(UUID value) {
    public TransferId {
        Objects.requireNonNull(value, "transfer id must not be null");
    }

    public static TransferId generate() {
        return new TransferId(UUID.randomUUID());
    }
}
