package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.Transfer;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferStatus;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresTransferLifecycleRepositoryTest {

    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");
    private static final CustomerId CUSTOMER =
            customer("00000000-0000-0000-0000-000000000001");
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
    private JdbcTransferLifecycleRepository repository;

    @BeforeEach
    void clearTransfers() {
        jdbcTemplate.update("delete from transfer_lifecycle");
    }

    @Test
    void liquibaseCreatesTransferLifecycleTableAndPrimaryKey() {
        Integer primaryKeyCount = jdbcTemplate.queryForObject("""
                select count(*)
                from information_schema.table_constraints
                where table_schema = current_schema()
                  and table_name = 'transfer_lifecycle'
                  and constraint_type = 'PRIMARY KEY'
                """, Integer.class);

        assertEquals(1, primaryKeyCount);
    }

    @Test
    void persistsAndReloadsTransferLifecycleUsingPostgresMigration() {
        Transfer transfer = transfer();

        TransferLifecycleRecord saved = repository.save(transfer);
        TransferLifecycleRecord processing = repository.update(
                saved, saved.transfer().startProcessing(NOW.plusSeconds(1)));
        TransferLifecycleRecord loaded = repository.find(transfer.id()).orElseThrow();

        assertEquals(TransferStatus.PROCESSING, loaded.transfer().status());
        assertEquals(processing.version(), loaded.version());
        assertEquals(transfer.request(), loaded.transfer().request());
        assertEquals(transfer.createdAt(), loaded.transfer().createdAt());
    }

    @Test
    void returnsDatabasePrecisionSnapshotsForSubsequentLifecycleUpdates() {
        Instant initiatedAt = NOW.plusNanos(123_456_789);
        Transfer transfer = transfer(initiatedAt, "100.0");

        TransferLifecycleRecord saved = repository.save(transfer);
        TransferLifecycleRecord loadedAfterSave =
                repository.find(transfer.id()).orElseThrow();

        assertEquals(loadedAfterSave.transfer().createdAt(), saved.transfer().createdAt());
        assertEquals(loadedAfterSave.transfer().updatedAt(), saved.transfer().updatedAt());

        TransferLifecycleRecord processing = repository.update(
                saved, saved.transfer().startProcessing(initiatedAt.plusSeconds(1)));
        TransferLifecycleRecord loadedAfterUpdate =
                repository.find(transfer.id()).orElseThrow();

        assertEquals(loadedAfterUpdate.transfer().createdAt(), processing.transfer().createdAt());
        assertEquals(loadedAfterUpdate.transfer().updatedAt(), processing.transfer().updatedAt());

        TransferLifecycleRecord succeeded = repository.update(
                processing,
                processing.transfer().markSucceeded(initiatedAt.plusSeconds(2)));
        assertEquals(TransferStatus.SUCCEEDED, succeeded.transfer().status());
    }

    @Test
    void optimisticVersionAllowsOnlyTheFirstUpdateFromTheSameSnapshot() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferLifecycleRecord firstSnapshot = repository.find(saved.transfer().id()).orElseThrow();
        TransferLifecycleRecord competingSnapshot = repository.find(saved.transfer().id()).orElseThrow();

        repository.update(firstSnapshot,
                firstSnapshot.transfer().startProcessing(NOW.plusSeconds(1)));

        assertThrows(OptimisticLockConflictException.class,
                () -> repository.update(competingSnapshot,
                        competingSnapshot.transfer().markFailed(
                                "COMPETING_UPDATE", NOW.plusSeconds(2))));
        assertEquals(2L, repository.find(saved.transfer().id()).orElseThrow().version());
    }

    @Test
    void databaseStateRemainsUnchangedWhenAnImmutableRequestIsAltered() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferRequest changedRequest = new TransferRequest(
                CUSTOMER,
                new IdempotencyKey("different-pg-request"),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal("101.00"), INR));
        Transfer changed = Transfer.initiate(saved.transfer().id(), changedRequest, NOW)
                .startProcessing(NOW.plusSeconds(1));

        assertThrows(IllegalArgumentException.class, () -> repository.update(saved, changed));
        assertEquals(TransferStatus.INITIATED,
                repository.find(saved.transfer().id()).orElseThrow().transfer().status());
    }

    @Test
    void databaseStateRemainsUnchangedWhenCreatedAtIsAltered() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer changed = Transfer.initiate(
                        saved.transfer().id(), saved.transfer().request(), NOW.minusSeconds(1))
                .startProcessing(NOW.plusSeconds(1));

        assertThrows(IllegalArgumentException.class, () -> repository.update(saved, changed));
        assertTrue(repository.find(saved.transfer().id()).orElseThrow()
                .transfer().createdAt().equals(NOW));
    }

    private static Transfer transfer() {
        return transfer(NOW);
    }

    private static Transfer transfer(Instant initiatedAt) {
        return transfer(initiatedAt, "100.00");
    }

    private static Transfer transfer(Instant initiatedAt, String amount) {
        TransferRequest request = new TransferRequest(
                CUSTOMER,
                new IdempotencyKey("postgres-lifecycle-key"),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal(amount), INR));
        return Transfer.initiate(TransferId.generate(), request, initiatedAt);
    }

    private static CustomerId customer(String value) {
        return new CustomerId(UUID.fromString(value));
    }
}
