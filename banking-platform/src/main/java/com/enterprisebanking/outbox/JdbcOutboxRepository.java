package com.enterprisebanking.outbox;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
public class JdbcOutboxRepository {
    private static final RowMapper<OutboxEvent> ROW_MAPPER = (resultSet, rowNumber) ->
            new OutboxEvent(
                    (UUID) resultSet.getObject("event_id"),
                    resultSet.getString("aggregate_type"),
                    (UUID) resultSet.getObject("aggregate_id"),
                    resultSet.getString("event_type"),
                    resultSet.getString("payload"),
                    resultSet.getInt("attempt_count"),
                    resultSet.getTimestamp("created_at").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public JdbcOutboxRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    /**
     * Claims due events with SKIP LOCKED. An expired PROCESSING lease is eligible
     * for recovery after a worker crashes. Claim and lease assignment are atomic.
     */
    @Transactional
    public List<OutboxEvent> claimDue(
            String workerId,
            Instant now,
            Duration leaseDuration,
            int batchSize) {
        if (workerId == null || workerId.isBlank() || workerId.length() > 128) {
            throw new IllegalArgumentException("workerId must contain 1..128 characters");
        }
        Objects.requireNonNull(now, "now must not be null");
        Objects.requireNonNull(leaseDuration, "leaseDuration must not be null");
        if (leaseDuration.isZero() || leaseDuration.isNegative() || batchSize < 1) {
            throw new IllegalArgumentException("leaseDuration and batchSize must be positive");
        }

        return jdbcTemplate.query("""
                with due as (
                    select event_id
                    from outbox_event
                    where (status = 'PENDING' and next_attempt_at <= ?)
                       or (status = 'PROCESSING' and locked_until <= ?)
                    order by created_at, event_id
                    limit ?
                    for update skip locked
                )
                update outbox_event as event
                set status = 'PROCESSING',
                    lock_owner = ?,
                    locked_until = ?,
                    attempt_count = event.attempt_count + 1
                from due
                where event.event_id = due.event_id
                returning event.event_id, event.aggregate_type, event.aggregate_id,
                          event.event_type, event.payload::text as payload,
                          event.attempt_count, event.created_at
                """, ROW_MAPPER,
                Timestamp.from(now),
                Timestamp.from(now),
                batchSize,
                workerId,
                Timestamp.from(now.plus(leaseDuration)));
    }

    @Transactional
    public void markPublished(UUID eventId, String workerId, int attemptCount, Instant publishedAt) {
        int updated = jdbcTemplate.update("""
                update outbox_event
                set status = 'PUBLISHED', published_at = ?,
                    lock_owner = null, locked_until = null, last_error = null
                where event_id = ? and status = 'PROCESSING' and lock_owner = ?
                  and attempt_count = ?
                """, Timestamp.from(publishedAt), eventId, workerId, attemptCount);
        if (updated != 1) {
            throw new OutboxLeaseLostException(
                    "Outbox event lease is no longer owned by worker " + workerId);
        }
    }

    @Transactional
    public void markFailed(
            UUID eventId,
            String workerId,
            int attemptCount,
            int maximumAttempts,
            Instant nextAttemptAt,
            String failureCode) {
        String status = attemptCount >= maximumAttempts ? "FAILED" : "PENDING";
        String safeFailureCode = failureCode == null ? "PublisherFailure"
                : failureCode.substring(0, Math.min(failureCode.length(), 1000));
        int updated = jdbcTemplate.update("""
                update outbox_event
                set status = ?, next_attempt_at = ?, last_error = ?,
                    lock_owner = null, locked_until = null
                where event_id = ? and status = 'PROCESSING'
                  and lock_owner = ? and attempt_count = ?
                """, status, Timestamp.from(nextAttemptAt), safeFailureCode,
                eventId, workerId, attemptCount);
        if (updated != 1) {
            throw new OutboxLeaseLostException(
                    "Outbox event lease is no longer owned by worker " + workerId);
        }
    }
}
