package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryId;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresJournalEntryRepositoryTest {
    private static final Currency INR = Currency.getInstance("INR");
    private static final Instant NOW = Instant.parse("2026-12-19T06:00:00Z");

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
    private JdbcJournalEntryRepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void clearJournalAndConfigureRuntimeRole() {
        jdbcTemplate.execute("truncate table journal_line, journal_entry, ledger_account cascade");
        jdbcTemplate.execute("""
                DO $$
                BEGIN
                    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'banking_app_runtime') THEN
                        CREATE ROLE banking_app_runtime NOLOGIN;
                    END IF;
                END
                $$;
                """);
        jdbcTemplate.execute("GRANT USAGE ON SCHEMA public TO banking_app_runtime");
        jdbcTemplate.execute("GRANT SELECT, INSERT ON journal_entry, journal_line TO banking_app_runtime");
        jdbcTemplate.execute("""
                REVOKE UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER
                ON journal_entry, journal_line FROM banking_app_runtime
                """);
        jdbcTemplate.execute("GRANT UPDATE (status) ON journal_entry TO banking_app_runtime");
    }

    @Test
    void persistsPostedJournalHeaderAndAllLines() {
        JournalEntry entry = postedJournal("JRN-1001");

        repository.savePosted(entry);

        assertEquals(1L, count("journal_entry"));
        assertEquals(2L, count("journal_line"));
        assertEquals("POSTED", jdbcTemplate.queryForObject(
                "select status from journal_entry where id = ?", String.class, entry.id().value()));
        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from journal_line where journal_entry_id = ?",
                Integer.class, entry.id().value()));
        assertEquals(20000L, jdbcTemplate.queryForObject(
                "select cast(sum(amount * 100) as bigint) from journal_line where journal_entry_id = ?",
                Long.class, entry.id().value()));
    }

    @Test
    void rejectsDraftJournalBeforeWritingAnything() {
        JournalEntry draft = draftJournal("JRN-DRAFT");

        assertThrows(IllegalArgumentException.class, () -> repository.savePosted(draft));
        assertEquals(0L, count("journal_entry"));
        assertEquals(0L, count("journal_line"));
    }

    @Test
    void rejectsDuplicateJournalReference() {
        repository.savePosted(postedJournal("JRN-DUPLICATE"));

        assertThrows(JournalEntryConflictException.class,
                () -> repository.savePosted(postedJournal("JRN-DUPLICATE")));
        assertEquals(1L, count("journal_entry"));
    }

    @Test
    void allowsOnlyOnePostedReversalForAnOriginalJournal() {
        JournalEntry original = postedJournal("JRN-ORIGINAL");
        repository.savePosted(original);

        JournalEntry firstReversal = original.reverse("JRN-REVERSAL-1", NOW.plusSeconds(1));
        repository.savePosted(firstReversal);

        JournalEntry secondReversal = original.reverse("JRN-REVERSAL-2", NOW.plusSeconds(2));
        assertThrows(JournalEntryConflictException.class,
                () -> repository.savePosted(secondReversal));

        assertEquals(2L, count("journal_entry"));
    }

    @Test
    void rollsBackJournalHeaderWhenALineInsertFails() {
        JournalEntry entry = postedJournal("JRN-ROLLBACK");
        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION fail_second_journal_line()
                RETURNS trigger LANGUAGE plpgsql AS $$
                BEGIN
                    IF NEW.line_number = 2 THEN
                        RAISE EXCEPTION 'simulated journal line persistence failure';
                    END IF;
                    RETURN NEW;
                END;
                $$;
                """);
        jdbcTemplate.execute("""
                CREATE TRIGGER trg_test_fail_second_journal_line
                BEFORE INSERT ON journal_line
                FOR EACH ROW EXECUTE FUNCTION fail_second_journal_line();
                """);

        try {
            assertThrows(DataAccessException.class, () -> repository.savePosted(entry));
        } finally {
            jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_test_fail_second_journal_line ON journal_line");
            jdbcTemplate.execute("DROP FUNCTION IF EXISTS fail_second_journal_line()");
        }

        assertEquals(0L, count("journal_entry"),
                "The journal header must roll back when any line insert fails");
        assertEquals(0L, count("journal_line"),
                "No partial journal lines may remain after rollback");
    }

    @Test
    void databaseRejectsUpdatesAndDeletesOfPostedJournalHeaders() {
        JournalEntry entry = postedJournal("JRN-IMMUTABLE");
        repository.savePosted(entry);

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "update journal_entry set description = ? where id = ?",
                "tampered", entry.id().value()));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from journal_entry where id = ?", entry.id().value()));
    }

    @Test
    void databaseRejectsUpdatesAndDeletesOfPostedJournalLines() {
        JournalEntry entry = postedJournal("JRN-LINE-IMMUTABLE");
        repository.savePosted(entry);
        UUID lineId = jdbcTemplate.queryForObject(
                "select id from journal_line where journal_entry_id = ? limit 1",
                UUID.class, entry.id().value());

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "update journal_line set amount = 1 where id = ?", lineId));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from journal_line where id = ?", lineId));
    }

    @Test
    void runtimeRoleCannotUpdateDeleteOrTruncateJournalRecords() {
        JournalEntry entry = postedJournal("JRN-RUNTIME-ROLE-IMMUTABLE");
        repository.savePosted(entry);
        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET ROLE banking_app_runtime");
                try {
                    assertThrows(SQLException.class,
                            () -> statement.execute("UPDATE journal_entry SET description = 'tampered'"));
                    assertThrows(SQLException.class,
                            () -> statement.execute("UPDATE journal_entry SET status = 'DRAFT' WHERE id = '"
                                    + entry.id().value() + "'"));
                    assertThrows(SQLException.class,
                            () -> statement.execute("DELETE FROM journal_line"));
                    assertThrows(SQLException.class,
                            () -> statement.execute("TRUNCATE TABLE journal_entry"));
                    statement.execute("SELECT count(*) FROM journal_entry");
                } finally {
                    statement.execute("RESET ROLE");
                }
            }
            return null;
        });
    }


    @Test
    void runtimeRoleCanPostUsingOnlyTheJournalStatusColumnGrant() {
        JournalEntry entry = postedJournal("JRN-RUNTIME-POST");

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            jdbcTemplate.execute("SET ROLE banking_app_runtime");
            try {
                repository.savePosted(entry);
            } finally {
                jdbcTemplate.execute("RESET ROLE");
            }
        });

        assertEquals(1L, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where id = ? and status = 'POSTED'",
                Long.class, entry.id().value()));
        assertEquals(2L, jdbcTemplate.queryForObject(
                "select count(*) from journal_line where journal_entry_id = ?",
                Long.class, entry.id().value()));
    }

    @Test
    void databaseRejectsUnbalancedJournalAtCommitEvenWhenDomainValidationIsBypassed() {
        LedgerAccountId debitAccount = insertLedgerAccount("DIRECT-DEBIT", "ASSET",
                UUID.fromString("00000000-0000-0000-0000-000000000001"));
        LedgerAccountId creditAccount = insertLedgerAccount("DIRECT-CREDIT", "LIABILITY",
                UUID.fromString("00000000-0000-0000-0000-000000000001"));
        JournalEntryId entryId = JournalEntryId.generate();

        assertThrows(DataAccessException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    insertDraftHeader(entryId, "DIRECT-UNBALANCED-" + UUID.randomUUID());
                    insertLine(entryId, 1, debitAccount, EntrySide.DEBIT, "10.00", "USD");
                    insertLine(entryId, 2, creditAccount, EntrySide.CREDIT, "9.00", "USD");
                    jdbcTemplate.update(
                            "update journal_entry set status = 'POSTED' where id = ?",
                            entryId.value());
                }));

        assertEquals(0L, count("journal_entry"));
        assertEquals(0L, count("journal_line"));
    }

    @Test
    void databaseRejectsPostedJournalHeaderWithoutLines() {
        JournalEntryId entryId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    insertDraftHeader(entryId, "DIRECT-EMPTY-" + UUID.randomUUID());
                    jdbcTemplate.update(
                            "update journal_entry set status = 'POSTED' where id = ?",
                            entryId.value());
                }));

        assertEquals(0L, count("journal_entry"));
    }

    @Test
    void databaseRejectsJournalThatMixesLedgerScopes() {
        LedgerAccountId debitAccount = insertLedgerAccount("SCOPE-DEBIT", "ASSET",
                UUID.fromString("00000000-0000-0000-0000-000000000001"));
        LedgerAccountId creditAccount = insertLedgerAccount("SCOPE-CREDIT", "LIABILITY",
                UUID.fromString("00000000-0000-0000-0000-000000000002"));
        JournalEntryId entryId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    insertDraftHeader(entryId, "DIRECT-CROSS-LEDGER-" + UUID.randomUUID());
                    insertLine(entryId, 1, debitAccount, EntrySide.DEBIT, "10.00", "USD");
                    insertLine(entryId, 2, creditAccount, EntrySide.CREDIT, "10.00", "USD");
                    jdbcTemplate.update(
                            "update journal_entry set status = 'POSTED' where id = ?",
                            entryId.value());
                }));

        assertEquals(0L, count("journal_entry"));
        assertEquals(0L, count("journal_line"));
    }

    @Test
    void databaseRejectsAddingLinesAfterJournalHasBeenPosted() {
        JournalEntry posted = postedJournal("JRN-NO-LATE-LINES");
        repository.savePosted(posted);
        LedgerAccountId existingAccount = new LedgerAccountId(jdbcTemplate.queryForObject(
                "select ledger_account_id from journal_line where journal_entry_id = ? limit 1",
                UUID.class, posted.id().value()));

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update("""
                insert into journal_line (
                    id, journal_entry_id, line_number, ledger_account_id, side, amount, currency
                ) values (?, ?, 3, ?, 'DEBIT', 1.00, 'INR')
                """, UUID.randomUUID(), posted.id().value(), existingAccount.value()));

        assertEquals(2L, jdbcTemplate.queryForObject(
                "select count(*) from journal_line where journal_entry_id = ?",
                Long.class, posted.id().value()));
    }

    @Test
    void permitsMultiCurrencyJournalWhenEachCurrencyBalancesIndependently() {
        LedgerAccountId debitAccount = insertLedgerAccount("MULTI-DEBIT", "ASSET",
                UUID.fromString("00000000-0000-0000-0000-000000000001"));
        LedgerAccountId creditAccount = insertLedgerAccount("MULTI-CREDIT", "LIABILITY",
                UUID.fromString("00000000-0000-0000-0000-000000000001"));
        JournalEntry entry = JournalEntry.draft(
                "JRN-MULTI-CURRENCY-" + UUID.randomUUID(),
                "Independent currency balancing",
                NOW,
                List.of(
                        new JournalLine(debitAccount, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("10.00"), Currency.getInstance("INR"))),
                        new JournalLine(creditAccount, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("10.00"), Currency.getInstance("INR"))),
                        new JournalLine(debitAccount, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("5.00"), Currency.getInstance("USD"))),
                        new JournalLine(creditAccount, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("5.00"), Currency.getInstance("USD")))));
        entry.post();

        repository.savePosted(entry);

        assertEquals(4L, jdbcTemplate.queryForObject(
                "select count(*) from journal_line where journal_entry_id = ?",
                Long.class, entry.id().value()));
    }


    @Test
    void databaseRejectsReversalThatDoesNotInvertOriginalSides() {
        JournalEntry original = postedJournal("JRN-REVERSAL-BASE-" + UUID.randomUUID());
        repository.savePosted(original);
        JournalEntryId invalidReversalId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    insertDraftHeader(
                            invalidReversalId,
                            "JRN-INVALID-REVERSAL-" + UUID.randomUUID(),
                            original.id());
                    for (int i = 0; i < original.lines().size(); i++) {
                        JournalLine line = original.lines().get(i);
                        insertLine(invalidReversalId, i + 1, line.ledgerAccountId(),
                                line.side(), line.amount().value().toPlainString(),
                                line.amount().currency().getCurrencyCode());
                    }
                    jdbcTemplate.update(
                            "update journal_entry set status = 'POSTED' where id = ?",
                            invalidReversalId.value());
                }));

        assertEquals(1L, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where id = ?",
                Long.class, original.id().value()));
        assertEquals(0L, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where id = ?",
                Long.class, invalidReversalId.value()));
    }

    private void insertDraftHeader(JournalEntryId entryId, String reference) {
        insertDraftHeader(entryId, reference, null);
    }

    private void insertDraftHeader(
            JournalEntryId entryId, String reference, JournalEntryId reversalOf) {
        jdbcTemplate.update("""
                insert into journal_entry (id, reference, description, status, created_at, reversal_of)
                values (?, ?, 'Direct SQL invariant test', 'DRAFT', ?, ?)
                """, entryId.value(), reference, java.sql.Timestamp.from(NOW),
                reversalOf == null ? null : reversalOf.value());
    }

    private LedgerAccountId insertLedgerAccount(String prefix, String category, UUID ledgerId) {
        LedgerAccountId accountId = LedgerAccountId.generate();
        String code = prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        jdbcTemplate.update("""
                insert into ledger_account (
                    id, ledger_id, code, name, category, status, opened_at, closed_at
                ) values (?, ?, ?, ?, ?, 'ACTIVE', ?, null)
                """, accountId.value(), ledgerId, code, prefix, category,
                java.sql.Timestamp.from(NOW));
        return accountId;
    }

    private void insertLine(
            JournalEntryId entryId, int lineNumber, LedgerAccountId accountId,
            EntrySide side, String amount, String currency) {
        jdbcTemplate.update("""
                insert into journal_line (
                    id, journal_entry_id, line_number, ledger_account_id, side, amount, currency
                ) values (?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), entryId.value(), lineNumber, accountId.value(),
                side.name(), new BigDecimal(amount), currency);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
    }

    private JournalEntry postedJournal(String reference) {
        JournalEntry entry = draftJournal(reference);
        entry.post();
        return entry;
    }

    private JournalEntry draftJournal(String reference) {
        LedgerAccountId cash = LedgerAccountId.generate();
        LedgerAccountId deposits = LedgerAccountId.generate();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(java.util.Locale.ROOT);
        jdbcTemplate.update("""
                insert into ledger_account (id, ledger_id, code, name, category, status, opened_at)
                values (?, ?, ?, 'Test cash control', 'ASSET', 'ACTIVE', ?)
                """, cash.value(), UUID.fromString("00000000-0000-0000-0000-000000000001"), "TCA-" + suffix, java.sql.Timestamp.from(NOW));
        jdbcTemplate.update("""
                insert into ledger_account (id, ledger_id, code, name, category, status, opened_at)
                values (?, ?, ?, 'Test customer deposit', 'LIABILITY', 'ACTIVE', ?)
                """, deposits.value(), UUID.fromString("00000000-0000-0000-0000-000000000001"), "TLI-" + suffix, java.sql.Timestamp.from(NOW));
        return JournalEntry.draft(reference, "Customer deposit", NOW,
                List.of(
                        new JournalLine(cash, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("100.00"), INR)),
                        new JournalLine(deposits, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("100.00"), INR))));
    }
}
