package com.enterprisebanking.transfer.domain;

/**
 * Raised when a transfer amount exceeds the supplied available-funds snapshot.
 *
 * The message deliberately excludes monetary values and account identifiers.
 */
public final class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException() {
        super("Insufficient available funds for transfer");
    }
}
