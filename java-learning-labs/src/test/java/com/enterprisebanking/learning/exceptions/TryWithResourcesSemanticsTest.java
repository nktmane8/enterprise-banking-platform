package com.enterprisebanking.learning.exceptions;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TryWithResourcesSemanticsTest {

    @Test
    void closeFailureIsSuppressedWhenTheBodyAlreadyFailed() {
        IOException operationFailure = new IOException("synthetic operation failure");
        IOException closeFailure = new IOException("synthetic close failure");
        AutoCloseable resource = () -> {
            throw closeFailure;
        };

        IOException thrown = assertThrows(IOException.class, () -> {
            try (resource) {
                throw operationFailure;
            }
        });

        assertSame(operationFailure, thrown);
        assertArrayEquals(new Throwable[]{closeFailure}, thrown.getSuppressed());
    }

    @Test
    void closeFailurePropagatesWhenTheBodySucceeds() {
        IOException closeFailure = new IOException("synthetic close failure");
        AutoCloseable resource = () -> {
            throw closeFailure;
        };

        IOException thrown = assertThrows(IOException.class, () -> {
            try (resource) {
                // No operation failure.
            }
        });

        assertSame(closeFailure, thrown);
        assertArrayEquals(new Throwable[0], thrown.getSuppressed());
    }
}
