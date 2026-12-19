package com.enterprisebanking.transfer.application;

/** Raised when either account in a transfer command cannot be found. */
public final class TransferAccountNotFoundException extends RuntimeException {
    public TransferAccountNotFoundException(String message) { super(message); }
}
