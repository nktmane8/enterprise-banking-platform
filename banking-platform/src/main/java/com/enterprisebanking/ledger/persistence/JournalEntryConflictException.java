package com.enterprisebanking.ledger.persistence;

/** Raised when a journal reference or reversal has already been persisted. */
public final class JournalEntryConflictException extends RuntimeException {
    public JournalEntryConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
