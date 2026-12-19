package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.application.IdempotencyConflictException;
import com.enterprisebanking.transfer.application.TransferIdempotencyService;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@JdbcTest
class JdbcTransferIdempotencyRepositoryTest {
    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");
    private static final CustomerId CUSTOMER =
            new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId SOURCE =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final AccountId DESTINATION =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000003"));
    private static final Currency INR = Currency.getInstance("INR");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private JdbcTransferIdempotencyRepository repository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("drop table if exists transfer_idempotency");
        jdbcTemplate.execute("""
                create table transfer_idempotency (
                    initiating_customer_id uuid not null,
                    idempotency_key varchar(128) not null,
                    fingerprint char(64) not null,
                    transfer_id uuid not null,
                    status varchar(32) not null,
                    version bigint not null,
                    created_at timestamp with time zone not null,
                    updated_at timestamp with time zone not null,
                    constraint uk_transfer_idempotency_customer_key
                        unique (initiating_customer_id, idempotency_key)
                )
                """);
        repository = new JdbcTransferIdempotencyRepository(jdbcTemplate);
    }

    @Test
    void persistsAReplayAndRejectsDifferentPayload() {
        TransferIdempotencyService service = service(repository);
        TransferIdempotencyReservation first =
                service.reserve(request("jdbc-key", "100.00"));
        TransferIdempotencyReservation replay =
                service.reserve(request("jdbc-key", "100.0"));

        assertEquals(first.transferId(), replay.transferId());
        assertThrows(IdempotencyConflictException.class,
                () -> service.reserve(request("jdbc-key", "101.00")));
    }

    @Test
    void databaseUniqueConstraintAllowsOnlyOneConcurrentReservation() throws Exception {
        TransferIdempotencyService service = service(repository);
        TransferRequest request = request("jdbc-concurrent", "100.00");
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TransferIdempotencyReservation>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < 8; i++) {
            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                return service.reserve(request);
            }));
        }

        ready.await();
        start.countDown();
        UUID transferId = null;
        for (Future<TransferIdempotencyReservation> future : futures) {
            UUID candidate = future.get().transferId().value();
            if (transferId == null) {
                transferId = candidate;
            }
            assertEquals(transferId, candidate);
        }
        executor.shutdown();

        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from transfer_idempotency", Integer.class));
    }

    private static TransferIdempotencyService service(
            JdbcTransferIdempotencyRepository repository) {
        return new TransferIdempotencyService(
                repository,
                Clock.fixed(NOW, ZoneOffset.UTC),
                () -> new TransferId(UUID.fromString(
                        "20000000-0000-0000-0000-000000000001")));
    }

    private static TransferRequest request(String key, String value) {
        return new TransferRequest(
                CUSTOMER,
                new IdempotencyKey(key),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal(value), INR));
    }
}
