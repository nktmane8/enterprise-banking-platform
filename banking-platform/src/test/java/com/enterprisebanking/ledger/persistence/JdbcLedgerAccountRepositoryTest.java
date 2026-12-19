package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.ledger.domain.LedgerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@JdbcTest
class JdbcLedgerAccountRepositoryTest {
    private static final Instant OPENED_AT = Instant.parse("2026-12-19T09:00:00Z");
    private static final LedgerId FIRST_LEDGER =
            new LedgerId(UUID.fromString("20000000-0000-0000-0000-000000000001"));
    private static final LedgerId SECOND_LEDGER =
            new LedgerId(UUID.fromString("20000000-0000-0000-0000-000000000002"));

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private JdbcLedgerAccountRepository repository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("drop table if exists ledger_account");
        jdbcTemplate.execute("""
                create table ledger_account (
                    ledger_id uuid not null,
                    id uuid primary key,
                    code varchar(32) not null,
                    name varchar(120) not null,
                    category varchar(16) not null,
                    status varchar(16) not null,
                    opened_at timestamp with time zone not null,
                    closed_at timestamp with time zone,
                    unique (ledger_id, code),\n                    check (code = upper(code)),
                    check (category in ('ASSET', 'LIABILITY', 'EQUITY', 'INCOME', 'EXPENSE')),
                    check (status in ('ACTIVE', 'CLOSED')),
                    check ((status = 'ACTIVE' and closed_at is null)
                        or (status = 'CLOSED' and closed_at is not null))
                )
                """);
        repository = new JdbcLedgerAccountRepository(jdbcTemplate);
    }

    @Test
    void persistsAndLoadsAccountByIdAndScopedCode() {
        LedgerAccount account = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001");

        repository.save(account);

        assertAccountEquals(account, repository.findById(account.id()).orElseThrow());
        assertAccountEquals(account, repository.findByCode(FIRST_LEDGER, "CASH-001").orElseThrow());
    }

    @Test
    void scopesAccountCodeUniquenessToItsLedger() {
        LedgerAccount first = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001");
        LedgerAccount anotherLedger = account(SECOND_LEDGER, "30000000-0000-0000-0000-000000000002");
        LedgerAccount duplicate = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000003");

        repository.save(first);
        repository.save(anotherLedger);

        assertThrows(DataIntegrityViolationException.class, () -> repository.save(duplicate));
    }

    @Test
    void closesPersistedAccountWithoutMutatingExpectedSnapshot() {
        LedgerAccount active = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001");
        Instant closedAt = OPENED_AT.plusSeconds(60);
        repository.save(active);

        LedgerAccount closed = repository.close(active, closedAt);

        assertEquals(LedgerAccountStatus.ACTIVE, active.status());
        assertEquals(LedgerAccountStatus.CLOSED, closed.status());
        assertEquals(closedAt, closed.closedAt());
        assertAccountEquals(closed, repository.findById(active.id()).orElseThrow());
    }

    @Test
    void rejectsClosingWithAStaleSnapshot() {
        LedgerAccount active = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001");
        repository.save(active);
        repository.close(active, OPENED_AT.plusSeconds(60));

        assertThrows(LedgerAccountConflictException.class,
                () -> repository.close(active, OPENED_AT.plusSeconds(120)));
    }

    @Test
    void doesNotFindAnAccountByCodeInAnotherLedger() {
        LedgerAccount account = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001");
        repository.save(account);

        assertFalse(repository.findByCode(SECOND_LEDGER, account.code()).isPresent());
    }

    @Test
    void doesNotAllowCreatingAnAlreadyClosedAccount() {
        LedgerAccount closed = account(FIRST_LEDGER, "30000000-0000-0000-0000-000000000001")
                .close(OPENED_AT.plusSeconds(60));

        assertThrows(IllegalArgumentException.class, () -> repository.save(closed));
    }

    private static LedgerAccount account(LedgerId ledgerId, String accountId) {
        return LedgerAccount.open(
                ledgerId,
                new LedgerAccountId(UUID.fromString(accountId)),
                "CASH-001",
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
