package com.enterprisebanking.outbox;

public final class OutboxLeaseLostException extends RuntimeException {
    public OutboxLeaseLostException(String message) {
        super(message);
    }
}
