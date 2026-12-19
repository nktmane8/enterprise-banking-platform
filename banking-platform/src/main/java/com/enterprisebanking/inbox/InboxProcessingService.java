package com.enterprisebanking.inbox;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

@Service
public class InboxProcessingService {
    private final JdbcInboxRepository repository;
    private final Clock clock;

    public InboxProcessingService(JdbcInboxRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Registers and processes a message in one local transaction. The handler must
     * perform only transactional local work; broker/network calls belong outside it.
     * A handler failure rolls back the inbox key and its database side effects.
     */
    @Transactional
    public boolean processOnce(
            String consumerName,
            UUID eventId,
            String payload,
            Runnable handler) {
        if (consumerName == null || consumerName.isBlank() || consumerName.length() > 128) {
            throw new IllegalArgumentException("consumerName must contain 1..128 characters");
        }
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
        Objects.requireNonNull(handler, "handler must not be null");

        if (!repository.registerIfAbsent(consumerName, eventId, payload, clock.instant())) {
            return false;
        }
        handler.run();
        repository.markProcessed(consumerName, eventId, clock.instant());
        return true;
    }
}
