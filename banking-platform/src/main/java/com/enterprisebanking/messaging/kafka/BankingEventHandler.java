package com.enterprisebanking.messaging.kafka;

@FunctionalInterface
public interface BankingEventHandler {
    /** Performs local database work only; external effects require another outbox. */
    void handle(BankingEvent event);
}
