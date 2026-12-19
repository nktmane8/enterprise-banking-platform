package com.enterprisebanking.transfer.application;

/** Raised when the debit account does not have sufficient available funds. */
public final class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) { super(message); }
}
