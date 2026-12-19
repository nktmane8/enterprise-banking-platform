package com.enterprisebanking.inbox;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Repository
public class JdbcInboxRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcInboxRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    public boolean registerIfAbsent(
            String consumerName,
            UUID eventId,
            String payload,
            Instant receivedAt) {
        int inserted = jdbcTemplate.update("""
                insert into inbox_message (
                    consumer_name, event_id, payload, status, received_at
                ) values (?, ?, ?::jsonb, 'RECEIVED', ?)
                on conflict (consumer_name, event_id) do nothing
                """, consumerName, eventId, payload, Timestamp.from(receivedAt));
        if (inserted == 1) {
            return true;
        }

        Boolean samePayload = jdbcTemplate.queryForObject("""
                select payload = ?::jsonb
                from inbox_message
                where consumer_name = ? and event_id = ?
                """, Boolean.class, payload, consumerName, eventId);
        if (!Boolean.TRUE.equals(samePayload)) {
            throw new InboxMessageConflictException(
                    "The event ID is already registered with a different payload");
        }
        return false;
    }

    public void markProcessed(String consumerName, UUID eventId, Instant processedAt) {
        int updated = jdbcTemplate.update("""
                update inbox_message
                set status = 'PROCESSED', processed_at = ?
                where consumer_name = ? and event_id = ? and status = 'RECEIVED'
                """, Timestamp.from(processedAt), consumerName, eventId);
        if (updated != 1) {
            throw new IllegalStateException("Inbox message was not in RECEIVED state");
        }
    }
}
