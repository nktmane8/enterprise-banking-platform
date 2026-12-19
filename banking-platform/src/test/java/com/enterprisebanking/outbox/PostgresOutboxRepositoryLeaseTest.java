package com.enterprisebanking.outbox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresOutboxRepositoryLeaseTest {
    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");
    private static final UUID EVENT_ID =
            UUID.fromString("40000000-0000-0000-0000-000000000001");

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
        registry.add("spring.liquibase.enabled", () -> true);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcOutboxRepository repository;

    @BeforeEach
    void clearOutbox() {
        jdbcTemplate.execute("TRUNCATE TABLE outbox_event");
        jdbcTemplate.update("""
                insert into outbox_event (
                    event_id, aggregate_type, aggregate_id, event_type, payload,
                    status, attempt_count, created_at, next_attempt_at
                ) values (?, 'Transfer', ?, 'TransferCompleted',
                          '{"transferId":"SYNTHETIC-4001"}'::jsonb,
                          'PENDING', 0, ?, ?)
                """,
                EVENT_ID,
                UUID.fromString("50000000-0000-0000-0000-000000000001"),
                Timestamp.from(NOW),
                Timestamp.from(NOW));
    }

    @Test
    void staleAttemptCannotAcknowledgeLeaseReclaimedBySameWorkerIdentity() {
        var firstClaim = repository.claimDue(
                "same-worker", NOW, Duration.ofSeconds(10), 1);
        assertEquals(1, firstClaim.size());
        assertEquals(1, firstClaim.getFirst().attemptCount());

        var reclaimed = repository.claimDue(
                "same-worker", NOW.plusSeconds(11), Duration.ofSeconds(10), 1);
        assertEquals(1, reclaimed.size());
        assertEquals(2, reclaimed.getFirst().attemptCount());

        assertThrows(OutboxLeaseLostException.class,
                () -> repository.markPublished(
                        EVENT_ID, "same-worker", 1, NOW.plusSeconds(12)));

        repository.markPublished(EVENT_ID, "same-worker", 2, NOW.plusSeconds(12));

        assertEquals("PUBLISHED", jdbcTemplate.queryForObject(
                "select status from outbox_event where event_id = ?",
                String.class,
                EVENT_ID));
        assertEquals(2, jdbcTemplate.queryForObject(
                "select attempt_count from outbox_event where event_id = ?",
                Integer.class,
                EVENT_ID));
    }
}
