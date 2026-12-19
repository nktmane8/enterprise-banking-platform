package com.enterprisebanking.transfer.application;

/** Raised when the authenticated customer does not own the debit account. */
public final class TransferAuthorizationException extends RuntimeException {
    public TransferAuthorizationException(String message) { super(message); }
}
