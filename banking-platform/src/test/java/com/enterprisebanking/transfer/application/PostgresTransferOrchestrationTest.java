package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import com.enterprisebanking.ledger.persistence.JdbcJournalEntryRepository;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresTransferOrchestrationTest {
    private static final Currency INR = Currency.getInstance("INR");
    private static final Instant OPENED_AT = Instant.parse("2026-12-19T06:00:00Z");
    private static final CustomerId SOURCE_CUSTOMER =
            customer("00000000-0000-0000-0000-000000000101");
    private static final CustomerId DESTINATION_CUSTOMER =
            customer("00000000-0000-0000-0000-000000000102");
    private static final CustomerId OTHER_CUSTOMER =
            customer("00000000-0000-0000-0000-000000000103");
    private static final AccountId SOURCE_ACCOUNT =
            account("00000000-0000-0000-0000-000000000201");
    private static final AccountId DESTINATION_ACCOUNT =
            account("00000000-0000-0000-0000-000000000202");
    private static final LedgerAccountId CASH_LEDGER =
            ledger("00000000-0000-0000-0000-000000000301");
    private static final LedgerAccountId SOURCE_LEDGER =
            ledger("00000000-0000-0000-0000-000000000302");
    private static final LedgerAccountId DESTINATION_LEDGER =
            ledger("00000000-0000-0000-0000-000000000303");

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
    private JdbcJournalEntryRepository journalRepository;

    @Autowired
    private TransferOrchestrationService orchestrationService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void resetAndSeedAccounts() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE outbox_event, bank_account, ledger_account,
                    transfer_lifecycle, transfer_idempotency, journal_line, journal_entry CASCADE
                """);
        insertLedgerAccount(CASH_LEDGER, "CASH-CONTROL", "ASSET");
        insertLedgerAccount(SOURCE_LEDGER, "CUSTOMER-SOURCE-001", "LIABILITY");
        insertLedgerAccount(DESTINATION_LEDGER, "CUSTOMER-DESTINATION-001", "LIABILITY");

        insertBankAccount(SOURCE_ACCOUNT, SOURCE_CUSTOMER, SOURCE_LEDGER, "500.00");
        insertBankAccount(DESTINATION_ACCOUNT, DESTINATION_CUSTOMER, DESTINATION_LEDGER, "0.00");

        JournalEntry opening = JournalEntry.draft(
                "OPENING-" + SOURCE_ACCOUNT.value(),
                "Opening customer deposit balance",
                OPENED_AT,
                List.of(
                        new JournalLine(CASH_LEDGER, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR)),
                        new JournalLine(SOURCE_LEDGER, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR))));
        opening.post();
        journalRepository.savePosted(opening);
    }

    @Test
    void postsTransferAndUpdatesBothAccountProjectionsInOneTransaction() {
        TransferExecutionResult result = orchestrationService.execute(
                request(SOURCE_CUSTOMER, "atomic-success", "100.00"));

        assertEquals(TransferStatus.SUCCEEDED, result.transfer().status());
        assertFalse(result.replayed());
        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(2L, count("journal_entry"));
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
        assertEquals("SUCCEEDED", idempotencyStatus("atomic-success"));
        assertEquals(2L, jdbcTemplate.queryForObject("""
                select count(*)
                from journal_line jl
                join journal_entry je on je.id = jl.journal_entry_id
                where je.reference like 'TRANSFER:%'
                """, Long.class));
    }

    @Test
    void retryAfterUncertainCommitReturnsOriginalDurableResultWithoutDuplicatePosting() {
        TransferExecutionResult first = orchestrationService.execute(
                request(SOURCE_CUSTOMER, "atomic-replay", "100.00"));
        TransferExecutionResult replay = orchestrationService.execute(
                request(SOURCE_CUSTOMER, "atomic-replay", "100.0"));

        assertEquals(first.transfer().id(), replay.transfer().id());
        assertTrue(replay.replayed());
        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
    }

    @Test
    void lockTimeoutAbortsTransferTransactionWithoutLeavingPartialFinancialState() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch accountLockAcquired = new CountDownLatch(1);
        CountDownLatch releaseAccountLock = new CountDownLatch(1);
        Future<?> lockHolder = executor.submit(() ->
                new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                    jdbcTemplate.queryForObject(
                            "select id from bank_account where id = ? for update",
                            UUID.class, SOURCE_ACCOUNT.value());
                    accountLockAcquired.countDown();
                    try {
                        if (!releaseAccountLock.await(10, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("Timed out waiting to release account lock");
                        }
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("Lock holder interrupted", interrupted);
                    }
                }));

        try {
            assertTrue(accountLockAcquired.await(10, TimeUnit.SECONDS),
                    "The competing transaction must hold the source account row lock");

            assertThrows(DataAccessException.class, () ->
                    new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                        jdbcTemplate.execute("SET LOCAL lock_timeout = '250ms'");
                        orchestrationService.execute(
                                request(SOURCE_CUSTOMER, "atomic-lock-timeout", "100.00"));
                    }));
        } finally {
            releaseAccountLock.countDown();
            lockHolder.get(10, TimeUnit.SECONDS);
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void sameIdempotencyKeyWithDifferentPayloadReturnsConflictWithoutMutation() {
        orchestrationService.execute(request(SOURCE_CUSTOMER, "atomic-conflict", "100.00"));

        assertThrows(IdempotencyConflictException.class,
                () -> orchestrationService.execute(
                        request(SOURCE_CUSTOMER, "atomic-conflict", "125.00")));

        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
    }

    @Test
    void rejectsTransferWhenSourceAccountDoesNotExist() {
        AccountId missingSource = AccountId.generate();
        TransferRequest missingSourceRequest = new TransferRequest(
                SOURCE_CUSTOMER,
                new IdempotencyKey("atomic-missing-source"),
                missingSource,
                INR,
                DESTINATION_ACCOUNT,
                INR,
                new TransferAmount(new BigDecimal("10.00"), INR));

        assertThrows(TransferAccountNotFoundException.class,
                () -> orchestrationService.execute(missingSourceRequest));

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void rejectsTransferWhenDestinationAccountDoesNotExist() {
        AccountId missingDestination = AccountId.generate();
        TransferRequest missingDestinationRequest = new TransferRequest(
                SOURCE_CUSTOMER,
                new IdempotencyKey("atomic-missing-destination"),
                SOURCE_ACCOUNT,
                INR,
                missingDestination,
                INR,
                new TransferAmount(new BigDecimal("10.00"), INR));

        assertThrows(TransferAccountNotFoundException.class,
                () -> orchestrationService.execute(missingDestinationRequest));

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void rejectsTransferWhenInitiatingCustomerDoesNotOwnSourceAccount() {
        assertThrows(TransferAuthorizationException.class,
                () -> orchestrationService.execute(
                        request(OTHER_CUSTOMER, "atomic-unauthorized", "100.00")));

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void rejectsInsufficientFundsAndRollsBackTheIdempotencyReservation() {
        assertThrows(InsufficientFundsException.class,
                () -> orchestrationService.execute(
                        request(SOURCE_CUSTOMER, "atomic-insufficient", "600.00")));

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void rejectsFrozenDestinationAccount() {
        jdbcTemplate.update("update bank_account set status = 'FROZEN' where id = ?",
                DESTINATION_ACCOUNT.value());

        assertThrows(TransferAccountUnavailableException.class,
                () -> orchestrationService.execute(
                        request(SOURCE_CUSTOMER, "atomic-frozen-destination", "10.00")));

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    @Test
    void concurrentTransfersCannotOverspendTheSameSourceAccount() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(() ->
                    executeConcurrently("atomic-concurrent-1", ready, start));
            Future<Boolean> second = executor.submit(() ->
                    executeConcurrently("atomic-concurrent-2", ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            int successful = (first.get(20, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(20, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, successful);
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertBalance(SOURCE_ACCOUNT, "200.00");
        assertBalance(DESTINATION_ACCOUNT, "300.00");
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
    }

    @Test
    void concurrentSameKeyWithDifferentPayloadAllowsOnlyOneFinancialCommand() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = executor.submit(() ->
                    executeConflictingRequestConcurrently("100.00", ready, start));
            Future<Boolean> second = executor.submit(() ->
                    executeConflictingRequestConcurrently("125.00", ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            boolean firstSucceeded = first.get(20, TimeUnit.SECONDS);
            boolean secondSucceeded = second.get(20, TimeUnit.SECONDS);
            assertTrue(firstSucceeded ^ secondSucceeded,
                    "One payload must win the idempotency key; the other must conflict");
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        BigDecimal destinationBalance = jdbcTemplate.queryForObject(
                "select available_balance from bank_account where id = ?",
                BigDecimal.class, DESTINATION_ACCOUNT.value());
        assertTrue(destinationBalance.compareTo(new BigDecimal("100.00")) == 0
                        || destinationBalance.compareTo(new BigDecimal("125.00")) == 0,
                "Only one of the competing payload amounts may be posted");
        BigDecimal sourceBalance = jdbcTemplate.queryForObject(
                "select available_balance from bank_account where id = ?",
                BigDecimal.class, SOURCE_ACCOUNT.value());
        assertEquals(0, new BigDecimal("500.00").subtract(destinationBalance)
                .compareTo(sourceBalance));
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
        assertEquals(1L, count("transfer_lifecycle"));
        assertEquals(1L, count("transfer_idempotency"));
        assertEquals("SUCCEEDED", idempotencyStatus("atomic-conflicting-key-race"));
    }

    @Test
    void concurrentRequestsWithSameIdempotencyKeyPostOnlyOnce() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<TransferExecutionResult> first = executor.submit(() ->
                    executeSameKeyConcurrently("atomic-same-key-race", ready, start));
            Future<TransferExecutionResult> second = executor.submit(() ->
                    executeSameKeyConcurrently("atomic-same-key-race", ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            TransferExecutionResult firstResult = first.get(20, TimeUnit.SECONDS);
            TransferExecutionResult secondResult = second.get(20, TimeUnit.SECONDS);
            assertEquals(firstResult.transfer().id(), secondResult.transfer().id());
            assertTrue(firstResult.replayed() ^ secondResult.replayed(),
                    "Exactly one request creates the transfer and the other replays it");
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
        assertEquals(1L, count("transfer_lifecycle"));
        assertEquals(1L, count("transfer_idempotency"));
    }

    @Test
    void oppositeDirectionTransfersAcquireAccountLocksInStableOrder() throws Exception {
        jdbcTemplate.update("update bank_account set available_balance = ? where id = ?",
                new BigDecimal("500.00"), DESTINATION_ACCOUNT.value());
        JournalEntry destinationOpening = JournalEntry.draft(
                "OPENING-" + DESTINATION_ACCOUNT.value(),
                "Opening destination customer deposit balance",
                OPENED_AT,
                List.of(
                        new JournalLine(CASH_LEDGER, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR)),
                        new JournalLine(DESTINATION_LEDGER, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR))));
        destinationOpening.post();
        journalRepository.savePosted(destinationOpening);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> forward = executor.submit(() -> executeConcurrently(
                    request(SOURCE_CUSTOMER, "atomic-opposite-forward",
                            SOURCE_ACCOUNT, DESTINATION_ACCOUNT, "100.00"), ready, start));
            Future<Boolean> reverse = executor.submit(() -> executeConcurrently(
                    request(DESTINATION_CUSTOMER, "atomic-opposite-reverse",
                            DESTINATION_ACCOUNT, SOURCE_ACCOUNT, "100.00"), ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            assertTrue(forward.get(20, TimeUnit.SECONDS));
            assertTrue(reverse.get(20, TimeUnit.SECONDS));
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "500.00");
        assertEquals(2L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(2L, count("outbox_event"));
        assertEquals(2L, count("transfer_lifecycle"));
        assertEquals(2L, count("transfer_idempotency"));
    }

    @Test
    void deadlockVictimRollsBackAndTransferCanBeSafelyRetried() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch destinationLockHeld = new CountDownLatch(1);
        CountDownLatch allowExternalTransactionToLockSource = new CountDownLatch(1);
        AtomicInteger transferBackendPid = new AtomicInteger(-1);
        try {
            Future<Boolean> externalLockOrder = executor.submit(() -> {
                try {
                    new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                        jdbcTemplate.queryForObject(
                                "select id from bank_account where id = ? for update",
                                UUID.class, DESTINATION_ACCOUNT.value());
                        destinationLockHeld.countDown();
                        try {
                            if (!allowExternalTransactionToLockSource.await(10, TimeUnit.SECONDS)) {
                                throw new IllegalStateException("Timed out waiting to create the lock cycle");
                            }
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException("External lock transaction interrupted", interrupted);
                        }
                        jdbcTemplate.queryForObject(
                                "select id from bank_account where id = ? for update",
                                UUID.class, SOURCE_ACCOUNT.value());
                    });
                    return true;
                } catch (DataAccessException deadlockVictim) {
                    return false;
                }
            });

            assertTrue(destinationLockHeld.await(10, TimeUnit.SECONDS));
            Future<TransferExecutionResult> transferAttempt = executor.submit(() ->
                    new TransactionTemplate(transactionManager).execute(status -> {
                        transferBackendPid.set(jdbcTemplate.queryForObject(
                                "select pg_backend_pid()", Integer.class));
                        return orchestrationService.execute(
                                request(SOURCE_CUSTOMER, "atomic-deadlock-retry", "100.00"));
                    }));

            long waitDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            boolean transferIsBlockedOnLock = false;
            while (System.nanoTime() < waitDeadline) {
                if (transferBackendPid.get() > 0) {
                    Long waiting = jdbcTemplate.queryForObject("""
                            select count(*)
                            from pg_stat_activity
                            where pid = ? and wait_event_type = 'Lock'
                            """, Long.class, transferBackendPid.get());
                    if (waiting != null && waiting > 0) {
                        transferIsBlockedOnLock = true;
                        break;
                    }
                }
                Thread.sleep(25);
            }
            assertTrue(transferIsBlockedOnLock,
                    "Transfer must hold its first account lock and wait for the externally held second lock");

            allowExternalTransactionToLockSource.countDown();
            boolean externalTransactionCommitted = externalLockOrder.get(15, TimeUnit.SECONDS);

            TransferExecutionResult firstAttempt = null;
            try {
                firstAttempt = transferAttempt.get(15, TimeUnit.SECONDS);
            } catch (ExecutionException deadlockFailure) {
                assertTrue(deadlockFailure.getCause() instanceof DataAccessException,
                        "The transfer transaction may only fail with the database deadlock victim error");
            }

            TransferExecutionResult recovered = orchestrationService.execute(
                    request(SOURCE_CUSTOMER, "atomic-deadlock-retry", "100.00"));
            assertEquals(TransferStatus.SUCCEEDED, recovered.transfer().status());
            assertEquals(firstAttempt == null, !recovered.replayed(),
                    "A retry must create the transfer only when the first attempt was the deadlock victim");
            assertTrue(externalTransactionCommitted || firstAttempt != null,
                    "At least one transaction must survive PostgreSQL deadlock victim selection");
        } finally {
            allowExternalTransactionToLockSource.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
        assertEquals(1L, count("transfer_lifecycle"));
        assertEquals(1L, count("transfer_idempotency"));
    }

    @Test
    void ledgerInsertFailureRollsBackReservationLifecycleBalancesAndOutbox() {
        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION fail_transfer_journal_insert()
                RETURNS trigger LANGUAGE plpgsql AS $$
                BEGIN
                    IF NEW.reference LIKE 'TRANSFER:%' THEN
                        RAISE EXCEPTION 'simulated transfer ledger failure';
                    END IF;
                    RETURN NEW;
                END;
                $$;
                """);
        jdbcTemplate.execute("""
                CREATE TRIGGER trg_test_fail_transfer_journal_insert
                BEFORE INSERT ON journal_entry
                FOR EACH ROW EXECUTE FUNCTION fail_transfer_journal_insert();
                """);

        try {
            assertThrows(DataAccessException.class,
                    () -> orchestrationService.execute(
                            request(SOURCE_CUSTOMER, "atomic-ledger-failure", "100.00")));
        } finally {
            jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_test_fail_transfer_journal_insert ON journal_entry");
            jdbcTemplate.execute("DROP FUNCTION IF EXISTS fail_transfer_journal_insert()");
        }

        assertNoTransferSideEffects();
        assertBalance(SOURCE_ACCOUNT, "500.00");
        assertBalance(DESTINATION_ACCOUNT, "0.00");
    }

    private boolean executeConcurrently(
            String key,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting for concurrent transfer start");
        }
        try {
            orchestrationService.execute(request(SOURCE_CUSTOMER, key, "300.00"));
            return true;
        } catch (InsufficientFundsException expected) {
            return false;
        }
    }

    private boolean executeConcurrently(
            TransferRequest request,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting for concurrent transfer start");
        }
        try {
            orchestrationService.execute(request);
            return true;
        } catch (InsufficientFundsException expected) {
            return false;
        }
    }

    private TransferExecutionResult executeSameKeyConcurrently(
            String key,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting for concurrent transfer start");
        }
        return orchestrationService.execute(request(SOURCE_CUSTOMER, key, "100.00"));
    }

    private boolean executeConflictingRequestConcurrently(
            String amount,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting for concurrent transfer start");
        }
        try {
            orchestrationService.execute(
                    request(SOURCE_CUSTOMER, "atomic-conflicting-key-race", amount));
            return true;
        } catch (IdempotencyConflictException expected) {
            return false;
        }
    }

    private void insertLedgerAccount(LedgerAccountId id, String code, String category) {
        jdbcTemplate.update("""
                insert into ledger_account (id, ledger_id, code, name, category, status, opened_at)
                values (?, ?, ?, ?, ?, 'ACTIVE', ?)
                """, id.value(), java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"), code, code, category, java.sql.Timestamp.from(OPENED_AT));
    }

    private void insertBankAccount(
            AccountId id,
            CustomerId customer,
            LedgerAccountId ledgerAccount,
            String balance) {
        jdbcTemplate.update("""
                insert into bank_account (
                    id, customer_id, account_type, currency, status,
                    ledger_account_id, available_balance, version, opened_at
                ) values (?, ?, 'SAVINGS', 'INR', 'ACTIVE', ?, ?, 1, ?)
                """, id.value(), customer.value(), ledgerAccount.value(),
                new BigDecimal(balance), java.sql.Timestamp.from(OPENED_AT));
    }

    private TransferRequest request(CustomerId customer, String key, String amount) {
        return request(customer, key, SOURCE_ACCOUNT, DESTINATION_ACCOUNT, amount);
    }

    private TransferRequest request(
            CustomerId customer,
            String key,
            AccountId sourceAccount,
            AccountId destinationAccount,
            String amount) {
        return new TransferRequest(
                customer,
                new IdempotencyKey(key),
                sourceAccount,
                INR,
                destinationAccount,
                INR,
                new TransferAmount(new BigDecimal(amount), INR));
    }

    private void assertNoTransferSideEffects() {
        assertEquals(0L, count("transfer_idempotency"));
        assertEquals(0L, count("transfer_lifecycle"));
        assertEquals(1L, count("journal_entry"), "Only the opening journal should remain");
        assertEquals(0L, count("outbox_event"));
    }

    private void assertBalance(AccountId accountId, String expected) {
        BigDecimal actual = jdbcTemplate.queryForObject(
                "select available_balance from bank_account where id = ?",
                BigDecimal.class, accountId.value());
        assertEquals(0, actual.compareTo(new BigDecimal(expected)));
    }

    private String idempotencyStatus(String key) {
        return jdbcTemplate.queryForObject(
                "select status from transfer_idempotency where idempotency_key = ?",
                String.class, key);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
    }

    private long countWhere(String table, String condition) {
        return jdbcTemplate.queryForObject(
                "select count(*) from " + table + " where " + condition, Long.class);
    }

    private static CustomerId customer(String value) {
        return new CustomerId(UUID.fromString(value));
    }

    private static AccountId account(String value) {
        return new AccountId(UUID.fromString(value));
    }

    private static LedgerAccountId ledger(String value) {
        return new LedgerAccountId(UUID.fromString(value));
    }
}
