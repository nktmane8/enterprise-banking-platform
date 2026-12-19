package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.ledger.domain.LedgerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresLedgerAccountRepositoryTest {
    private static final Instant OPENED_AT = Instant.parse("2026-12-19T09:00:00Z");
    private static final LedgerId LEDGER_A =
            new LedgerId(UUID.fromString("20000000-0000-0000-0000-000000000001"));
    private static final LedgerId LEDGER_B =
            new LedgerId(UUID.fromString("20000000-0000-0000-0000-000000000002"));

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
    private JdbcLedgerAccountRepository repository;

    @BeforeEach
    void clearLedgerFixtures() {
        jdbcTemplate.execute("TRUNCATE TABLE ledger_account CASCADE");
    }

    @Test
    void persistsAndLoadsAccountByIdAndLedgerScopedCode() {
        LedgerAccount account = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000001", "CASH-001");

        repository.save(account);

        assertAccountEquals(account, repository.findById(account.id()).orElseThrow());
        assertAccountEquals(account, repository.findByCode(LEDGER_A, " cash-001 ").orElseThrow());
    }

    @Test
    void allowsSameAccountCodeInDifferentLedgersButRejectsDuplicateWithinOneLedger() {
        LedgerAccount first = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000001", "CASH-001");
        LedgerAccount anotherLedger = account(LEDGER_B,
                "30000000-0000-0000-0000-000000000002", "CASH-001");
        LedgerAccount duplicate = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000003", "CASH-001");

        repository.save(first);
        repository.save(anotherLedger);

        assertThrows(DataIntegrityViolationException.class, () -> repository.save(duplicate));
        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from ledger_account where code = 'CASH-001'", Integer.class));
    }

    @Test
    void closesAccountWithCompareAndSetAndRejectsStaleSnapshot() {
        LedgerAccount active = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000001", "CASH-001");
        repository.save(active);

        LedgerAccount closed = repository.close(active, OPENED_AT.plusSeconds(60));

        assertEquals(LedgerAccountStatus.ACTIVE, active.status());
        assertEquals(LedgerAccountStatus.CLOSED, closed.status());
        assertAccountEquals(closed, repository.findById(active.id()).orElseThrow());
        assertThrows(LedgerAccountConflictException.class,
                () -> repository.close(active, OPENED_AT.plusSeconds(120)));
    }

    @Test
    void databaseRejectsCreatingAnAlreadyClosedAccount() {
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update("""
                insert into ledger_account (
                    id, ledger_id, code, name, category, status, opened_at, closed_at
                ) values (?, ?, 'CLOSED-001', 'Closed account', 'ASSET', 'CLOSED', ?, ?)
                """,
                UUID.randomUUID(),
                LEDGER_A.value(),
                java.sql.Timestamp.from(OPENED_AT),
                java.sql.Timestamp.from(OPENED_AT.plusSeconds(60))));
    }

    @Test
    void databaseRejectsMutationAndDeletionOutsideTheAllowedCloseTransition() {
        LedgerAccount active = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000001", "CASH-001");
        repository.save(active);

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "update ledger_account set code = 'CASH-999' where id = ?", active.id().value()));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from ledger_account where id = ?", active.id().value()));
    }

    @Test
    void accountCodeLookupIsScopedToTheRequestedLedger() {
        LedgerAccount account = account(LEDGER_A,
                "30000000-0000-0000-0000-000000000001", "CASH-001");
        repository.save(account);

        assertFalse(repository.findByCode(LEDGER_B, "CASH-001").isPresent());
    }

    private static LedgerAccount account(LedgerId ledgerId, String accountId, String code) {
        return LedgerAccount.open(
                ledgerId,
                new LedgerAccountId(UUID.fromString(accountId)),
                code,
                "Cash at bank",
                LedgerAccountCategory.ASSET,
                OPENED_AT);
    }

    private static void assertAccountEquals(LedgerAccount expected, LedgerAccount actual) {
        assertEquals(expected.ledgerId(), actual.ledgerId());
        assertEquals(expected.id(), actual.id());
        assertEquals(expected.code(), actual.code());
        assertEquals(expected.name(), actual.name());
        assertEquals(expected.category(), actual.category());
        assertEquals(expected.status(), actual.status());
        assertEquals(expected.openedAt(), actual.openedAt());
        assertEquals(expected.closedAt(), actual.closedAt());
    }
}
