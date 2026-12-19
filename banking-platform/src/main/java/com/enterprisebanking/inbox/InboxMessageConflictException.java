package com.enterprisebanking.inbox;

/** Non-retryable event identity collision: one event ID must identify one payload per consumer. */
public final class InboxMessageConflictException extends IllegalArgumentException {
    public InboxMessageConflictException(String message) {
        super(message);
    }
}
