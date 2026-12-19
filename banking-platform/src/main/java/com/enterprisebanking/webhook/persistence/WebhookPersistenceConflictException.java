package com.enterprisebanking.webhook.persistence;

public class WebhookPersistenceConflictException extends RuntimeException {
    public WebhookPersistenceConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
