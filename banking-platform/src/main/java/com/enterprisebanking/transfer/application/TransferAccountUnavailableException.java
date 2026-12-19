package com.enterprisebanking.transfer.application;

/** Raised when an account or its linked ledger account cannot accept postings. */
public final class TransferAccountUnavailableException extends RuntimeException {
    public TransferAccountUnavailableException(String message) { super(message); }
}
