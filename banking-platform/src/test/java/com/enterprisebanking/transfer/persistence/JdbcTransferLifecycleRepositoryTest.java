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
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@JdbcTest
class JdbcTransferLifecycleRepositoryTest {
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

    private JdbcTransferLifecycleRepository repository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("drop table if exists transfer_lifecycle");
        jdbcTemplate.execute("""
                create table transfer_lifecycle (
                    transfer_id uuid primary key,
                    initiating_customer_id uuid not null,
                    idempotency_key varchar(128) not null,
                    source_account_id uuid not null,
                    source_currency varchar(3) not null,
                    destination_account_id uuid not null,
                    destination_currency varchar(3) not null,
                    amount numeric(19,4) not null,
                    amount_currency varchar(3) not null,
                    status varchar(32) not null,
                    failure_code varchar(128),
                    version bigint not null,
                    created_at timestamp with time zone not null,
                    updated_at timestamp with time zone not null
                )
                """);
        repository = new JdbcTransferLifecycleRepository(jdbcTemplate);
    }

    @Test
    void persistsAndLoadsAnInitiatedTransfer() {
        Transfer transfer = transfer();

        TransferLifecycleRecord saved = repository.save(transfer);
        TransferLifecycleRecord loaded = repository.find(transfer.id()).orElseThrow();

        assertEquals(saved.transfer().id(), loaded.transfer().id());
        assertEquals(saved.transfer().request().initiatedBy(),
                loaded.transfer().request().initiatedBy());
        assertEquals(saved.transfer().request().idempotencyKey(),
                loaded.transfer().request().idempotencyKey());
        assertEquals(saved.transfer().request().amount().currency(),
                loaded.transfer().request().amount().currency());
        assertEquals(0, saved.transfer().request().amount().value()
                .compareTo(loaded.transfer().request().amount().value()));
        assertEquals(saved.transfer().status(), loaded.transfer().status());
        assertEquals(TransferStatus.INITIATED, loaded.transfer().status());
        assertEquals(1L, loaded.version());
    }

    @Test
    void updatesStatusWithAnIncrementedVersion() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer processing = saved.transfer().startProcessing(NOW.plusSeconds(1));

        TransferLifecycleRecord updated = repository.update(saved, processing);

        assertEquals(TransferStatus.PROCESSING, updated.transfer().status());
        assertEquals(2L, updated.version());
    }

    @Test
    void rejectsAStaleUpdateWithOptimisticLockConflict() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer processing = saved.transfer().startProcessing(NOW.plusSeconds(1));
        repository.update(saved, processing);

        assertThrows(OptimisticLockConflictException.class,
                () -> repository.update(saved,
                        saved.transfer().markFailed("STALE_UPDATE", NOW.plusSeconds(2))));
    }

    @Test
    void rejectsUpdateWhenImmutableTransferRequestChanges() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferRequest changedRequest = new TransferRequest(
                CUSTOMER,
                new IdempotencyKey("different-request"),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal("101.00"), INR));
        Transfer changed = Transfer.initiate(saved.transfer().id(), changedRequest, NOW)
                .startProcessing(NOW.plusSeconds(1));

        assertThrows(IllegalArgumentException.class,
                () -> repository.update(saved, changed));
        assertEquals(TransferStatus.INITIATED,
                repository.find(saved.transfer().id()).orElseThrow().transfer().status());
    }

    @Test
    void rejectsUpdateWhenImmutableCreationTimeChanges() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer changed = Transfer.initiate(
                        saved.transfer().id(),
                        saved.transfer().request(),
                        NOW.minusSeconds(1))
                .startProcessing(NOW.plusSeconds(1));

        assertThrows(IllegalArgumentException.class,
                () -> repository.update(saved, changed));
        assertEquals(TransferStatus.INITIATED,
                repository.find(saved.transfer().id()).orElseThrow().transfer().status());
    }

    @Test
    void acceptsNumericallyEquivalentAmountScaleInAValidSnapshot() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferRequest equivalentRequest = new TransferRequest(
                CUSTOMER,
                saved.transfer().request().idempotencyKey(),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal("100.0"), INR));
        Transfer equivalentSnapshot = Transfer.initiate(
                saved.transfer().id(), equivalentRequest, saved.transfer().createdAt());
        TransferLifecycleRecord equivalentRecord =
                new TransferLifecycleRecord(equivalentSnapshot, saved.version());

        TransferLifecycleRecord updated = repository.update(
                equivalentRecord, equivalentSnapshot.startProcessing(NOW.plusSeconds(1)));

        assertEquals(TransferStatus.PROCESSING, updated.transfer().status());
    }

    @Test
    void rejectsUpdateThatDoesNotRepresentAValidLifecycleTransition() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer reinitiated = Transfer.initiate(
                saved.transfer().id(), saved.transfer().request(), saved.transfer().createdAt());

        assertThrows(IllegalArgumentException.class,
                () -> repository.update(saved, reinitiated));
    }

    @Test
    void rejectsAStaleRecordWhoseSnapshotWasFabricatedWithDifferentRequestData() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferRequest forgedRequest = new TransferRequest(
                CUSTOMER,
                new IdempotencyKey("forged-request"),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal("100.00"), INR));
        Transfer forgedSnapshot = Transfer.initiate(
                saved.transfer().id(), forgedRequest, saved.transfer().createdAt());
        TransferLifecycleRecord forgedRecord =
                new TransferLifecycleRecord(forgedSnapshot, saved.version());

        assertThrows(OptimisticLockConflictException.class,
                () -> repository.update(
                        forgedRecord, forgedSnapshot.startProcessing(NOW.plusSeconds(1))));
        assertEquals(TransferStatus.INITIATED,
                repository.find(saved.transfer().id()).orElseThrow().transfer().status());
    }

    @Test
    void rejectsFailureCodesThatExceedTheDatabaseColumnLimit() {
        TransferLifecycleRecord saved = repository.save(transfer());

        assertThrows(IllegalArgumentException.class,
                () -> saved.transfer().markFailed("X".repeat(129), NOW.plusSeconds(1)));
    }

    @Test
    void persistsFailureCodeAndRejectsMissingFailureCode() {
        TransferLifecycleRecord saved = repository.save(transfer());
        Transfer failed = saved.transfer().markFailed("PROVIDER_DECLINED", NOW.plusSeconds(1));

        TransferLifecycleRecord updated = repository.update(saved, failed);

        assertEquals("PROVIDER_DECLINED", updated.transfer().failureCode());
        assertThrows(IllegalArgumentException.class,
                () -> saved.transfer().markFailed(" ", NOW.plusSeconds(1)));
    }

    @Test
    void persistsUnknownStateThenAllowsAuthorizedResolution() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferLifecycleRecord processingRecord =
                repository.update(saved,
                        saved.transfer().startProcessing(NOW.plusSeconds(1)));
        Transfer unknown = processingRecord.transfer().markUnknown(NOW.plusSeconds(2));
        TransferLifecycleRecord unknownRecord =
                repository.update(processingRecord, unknown);

        Transfer succeeded = unknownRecord.transfer().markSucceeded(NOW.plusSeconds(2));
        TransferLifecycleRecord succeededRecord =
                repository.update(unknownRecord, succeeded);

        assertEquals(TransferStatus.SUCCEEDED, succeededRecord.transfer().status());
        assertEquals(4L, succeededRecord.version());
    }

    @Test
    void reloadsPersistedUnknownAndSucceededStatuses() {
        TransferLifecycleRecord saved = repository.save(transfer());
        TransferLifecycleRecord processing =
                repository.update(saved,
                        saved.transfer().startProcessing(NOW.plusSeconds(1)));
        TransferLifecycleRecord unknown =
                repository.update(processing,
                        processing.transfer().markUnknown(NOW.plusSeconds(2)));
        TransferLifecycleRecord succeeded =
                repository.update(unknown,
                        unknown.transfer().markSucceeded(NOW.plusSeconds(3)));

        TransferLifecycleRecord loaded =
                repository.find(saved.transfer().id()).orElseThrow();

        assertEquals(TransferStatus.SUCCEEDED, loaded.transfer().status());
        assertEquals(succeeded.version(), loaded.version());
    }

    private static Transfer transfer() {
        TransferRequest request = new TransferRequest(
                CUSTOMER,
                new IdempotencyKey("lifecycle-key"),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal("100.00"), INR));
        return Transfer.initiate(TransferId.generate(), request, NOW);
    }
}
