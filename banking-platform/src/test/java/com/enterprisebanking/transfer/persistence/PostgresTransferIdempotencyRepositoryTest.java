package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.application.IdempotencyConflictException;
import com.enterprisebanking.transfer.application.TransferIdempotencyService;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresTransferIdempotencyRepositoryTest {
    private static final CustomerId CUSTOMER = customer("00000000-0000-0000-0000-000000000001");
    private static final CustomerId OTHER_CUSTOMER = customer("00000000-0000-0000-0000-000000000009");
    private static final AccountId SOURCE =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final AccountId DESTINATION =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000003"));
    private static final Currency INR = Currency.getInstance("INR");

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
    private TransferIdempotencyService service;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void clearReservations() {
        jdbcTemplate.update("delete from transfer_idempotency");
    }

    @Test
    void liquibaseCreatesTheCustomerScopedUniqueConstraint() {
        Integer constraintCount = jdbcTemplate.queryForObject("""
                select count(*)
                from information_schema.table_constraints
                where table_schema = current_schema()
                  and table_name = 'transfer_idempotency'
                  and constraint_name = 'uk_transfer_idempotency_customer_key'
                """, Integer.class);

        assertEquals(1, constraintCount);
    }

    @Test
    void sameCustomerAndSamePayloadReplayTheOriginalTransferIdentity() {
        TransferIdempotencyReservation first =
                service.reserve(request(CUSTOMER, "pg-replay-key", "100.00"));
        TransferIdempotencyReservation replay =
                service.reserve(request(CUSTOMER, "pg-replay-key", "100.0"));

        assertEquals(first.transferId(), replay.transferId());
        assertEquals(first.fingerprint(), replay.fingerprint());
        assertEquals(1L, reservationCount());
    }

    @Test
    void sameCustomerAndSameKeyWithDifferentPayloadReturnsConflict() {
        service.reserve(request(CUSTOMER, "pg-conflict-key", "100.00"));

        assertThrows(IdempotencyConflictException.class,
                () -> service.reserve(request(CUSTOMER, "pg-conflict-key", "101.00")));
        assertEquals(1L, reservationCount());
    }

    @Test
    void sameKeyCanBeUsedByDifferentCustomers() {
        TransferIdempotencyReservation first =
                service.reserve(request(CUSTOMER, "customer-scoped-key", "100.00"));
        TransferIdempotencyReservation second =
                service.reserve(request(OTHER_CUSTOMER, "customer-scoped-key", "100.00"));

        assertNotNull(first.transferId());
        assertNotNull(second.transferId());
        assertNotEquals(first.transferId(), second.transferId());
        assertEquals(2L, reservationCount());
    }

    @Test
    void duplicateReservationInsideAnExistingTransactionDoesNotPoisonTheTransaction() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {
            TransferIdempotencyReservation first =
                    service.reserve(request(CUSTOMER, "transaction-key", "250.00"));
            TransferIdempotencyReservation replay =
                    service.reserve(request(CUSTOMER, "transaction-key", "250.0"));

            assertEquals(first.transferId(), replay.transferId());
            assertEquals(1L, reservationCount());
        });

        assertEquals(1L, reservationCount());
    }

    @Test
    void concurrentSubmissionsConvergeOnOneDurableReservation() throws Exception {
        int callers = 12;
        ExecutorService executor = Executors.newFixedThreadPool(callers);
        CountDownLatch ready = new CountDownLatch(callers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TransferIdempotencyReservation>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < callers; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting for concurrent start");
                    }
                    return service.reserve(request(CUSTOMER, "concurrent-pg-key", "999.99"));
                }));
            }

            assertTrue(ready.await(10, TimeUnit.SECONDS), "All callers should be ready");
            start.countDown();

            UUID winningTransferId = null;
            for (Future<TransferIdempotencyReservation> future : futures) {
                UUID candidate = future.get(20, TimeUnit.SECONDS).transferId().value();
                if (winningTransferId == null) {
                    winningTransferId = candidate;
                }
                assertEquals(winningTransferId, candidate);
            }
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertEquals(1L, reservationCount());
    }

    private long reservationCount() {
        return jdbcTemplate.queryForObject(
                "select count(*) from transfer_idempotency", Long.class);
    }

    private static TransferRequest request(CustomerId customer, String key, String amount) {
        return new TransferRequest(
                customer,
                new IdempotencyKey(key),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal(amount), INR));
    }

    private static CustomerId customer(String value) {
        return new CustomerId(UUID.fromString(value));
    }
}
