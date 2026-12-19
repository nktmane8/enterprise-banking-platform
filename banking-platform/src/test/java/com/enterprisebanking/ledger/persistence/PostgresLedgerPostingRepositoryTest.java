package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryId;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresLedgerPostingRepositoryTest {
    private static final Instant NOW = Instant.parse("2026-12-19T00:00:00Z");
    private static final Currency USD = Currency.getInstance("USD");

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
    private JdbcLedgerAccountRepository accountRepository;

    @Autowired
    private JdbcJournalEntryRepository journalRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void liquibaseInstallsAppendOnlyAndBalanceEnforcement() {
        Integer entryTrigger = jdbcTemplate.queryForObject("""
                select count(*) from pg_trigger
                where tgname = 'trg_journal_entry_immutable'
                  and not tgisinternal
                """, Integer.class);
        Integer lineTrigger = jdbcTemplate.queryForObject("""
                select count(*) from pg_trigger
                where tgname = 'trg_journal_line_immutable'
                  and not tgisinternal
                """, Integer.class);
        Integer accountTrigger = jdbcTemplate.queryForObject("""
                select count(*) from pg_trigger
                where tgname = 'trg_ledger_account_immutable'
                  and not tgisinternal
                """, Integer.class);

        assertEquals(1, entryTrigger);
        assertEquals(1, lineTrigger);
        assertEquals(1, accountTrigger);
    }

    @Test
    void databaseRejectsUnbalancedPostingEvenWhenRepositoryIsBypassed() {
        LedgerAccount debitAccount = account(LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntryId journalId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    jdbcTemplate.update("""
                            insert into journal_entry (
                                journal_entry_id, reference, description, created_at,
                                status, reversal_of, posted_at
                            ) values (?, ?, ?, ?, 'DRAFT', null, null)
                            """, journalId.value(), "DIRECT-" + UUID.randomUUID(),
                            "Direct SQL imbalance", NOW);
                    insertLine(journalId, 1, debitAccount.id(), EntrySide.DEBIT, "10.00");
                    insertLine(journalId, 2, creditAccount.id(), EntrySide.CREDIT, "9.00");
                    jdbcTemplate.update("""
                            update journal_entry
                            set status = 'POSTED', posted_at = ?
                            where journal_entry_id = ?
                            """, NOW.plusSeconds(1), journalId.value());
                }));

        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where journal_entry_id = ?",
                Integer.class, journalId.value()));
    }

    @Test
    void databaseBalancesEachCurrencyIndependently() {
        LedgerAccount debitAccount = account(LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntryId journalId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    jdbcTemplate.update("""
                            insert into journal_entry (
                                journal_entry_id, reference, description, created_at,
                                status, reversal_of, posted_at
                            ) values (?, ?, ?, ?, 'DRAFT', null, null)
                            """, journalId.value(), "CURRENCY-" + UUID.randomUUID(),
                            "Cross-currency imbalance", NOW);
                    insertLine(journalId, 1, debitAccount.id(),
                            EntrySide.DEBIT, "10.00", "USD");
                    insertLine(journalId, 2, creditAccount.id(),
                            EntrySide.CREDIT, "10.00", "EUR");
                    jdbcTemplate.update("""
                            update journal_entry
                            set status = 'POSTED', posted_at = ?
                            where journal_entry_id = ?
                            """, NOW.plusSeconds(1), journalId.value());
                }));

        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where journal_entry_id = ?",
                Integer.class, journalId.value()));
    }

    @Test
    void databaseRejectsChangesAndDeletionsAfterPosting() {
        LedgerAccount debitAccount = account(LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry posted = journalRepository.post(journal(
                "IMMUTABLE-" + UUID.randomUUID(), debitAccount.id(), creditAccount.id()));

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update("""
                update journal_entry set description = 'edited'
                where journal_entry_id = ?
                """, posted.id().value()));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from journal_entry where journal_entry_id = ?", posted.id().value()));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from journal_line where journal_entry_id = ?", posted.id().value()));
        assertThrows(DataAccessException.class, () -> insertLine(
                posted.id(), 3, debitAccount.id(), EntrySide.DEBIT, "1.00"));
    }

    @Test
    void ledgerAccountMetadataIsImmutableAndOnlyActiveAccountsMayClose() {
        LedgerAccount account = account(LedgerAccountCategory.ASSET);
        accountRepository.save(account);

        assertThrows(DataAccessException.class, () -> jdbcTemplate.update("""
                update ledger_account set name = 'rewritten'
                where ledger_account_id = ?
                """, account.id().value()));

        accountRepository.close(account.close(NOW.plusSeconds(1)));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update("""
                update ledger_account set status = 'ACTIVE', closed_at = null
                where ledger_account_id = ?
                """, account.id().value()));
        assertThrows(DataAccessException.class, () -> jdbcTemplate.update(
                "delete from ledger_account where ledger_account_id = ?", account.id().value()));
    }

    @Test
    void postingAndReversalRemainUniqueUnderDatabaseConstraints() {
        LedgerAccount debitAccount = account(LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry original = journal(
                "ORIGINAL-" + UUID.randomUUID(), debitAccount.id(), creditAccount.id());
        JournalEntry posted = journalRepository.post(original);
        journalRepository.post(posted.reverse(
                "REVERSAL-" + UUID.randomUUID(), NOW.plusSeconds(2)));

        assertThrows(DataIntegrityViolationException.class, () -> journalRepository.post(
                posted.reverse("DUPLICATE-REVERSAL-" + UUID.randomUUID(), NOW.plusSeconds(3))));
    }

    @Test
    void databaseRequiresAReversalToCompensateTheOriginalLines() {
        LedgerAccount debitAccount = account(LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry posted = journalRepository.post(journal(
                "REVERSAL-BASE-" + UUID.randomUUID(), debitAccount.id(), creditAccount.id()));
        JournalEntryId invalidReversalId = JournalEntryId.generate();

        assertThrows(TransactionException.class, () -> new TransactionTemplate(transactionManager)
                .executeWithoutResult(status -> {
                    jdbcTemplate.update("""
                            insert into journal_entry (
                                journal_entry_id, reference, description, created_at,
                                status, reversal_of, posted_at
                            ) values (?, ?, ?, ?, 'DRAFT', ?, null)
                            """, invalidReversalId.value(), "BAD-REVERSAL-" + UUID.randomUUID(),
                            "Not a compensating reversal", NOW, posted.id().value());
                    insertLine(invalidReversalId, 1, debitAccount.id(),
                            EntrySide.DEBIT, "10.00", "USD");
                    insertLine(invalidReversalId, 2, creditAccount.id(),
                            EntrySide.CREDIT, "10.00", "USD");
                    jdbcTemplate.update("""
                            update journal_entry
                            set status = 'POSTED', posted_at = ?
                            where journal_entry_id = ?
                            """, NOW.plusSeconds(1), invalidReversalId.value());
                }));
    }

    private LedgerAccount account(LedgerAccountCategory category) {
        return LedgerAccount.open(LedgerAccountId.generate(),
                "TEST-" + UUID.randomUUID().toString().substring(0, 8),
                "Test " + category, category, NOW);
    }

    private JournalEntry journal(
            String reference, LedgerAccountId debitAccount, LedgerAccountId creditAccount) {
        return JournalEntry.draft(reference, "Synthetic journal", NOW,
                List.of(line(debitAccount, EntrySide.DEBIT, "10.00"),
                        line(creditAccount, EntrySide.CREDIT, "10.00")));
    }

    private void insertLine(
            JournalEntryId entryId, int number, LedgerAccountId accountId,
            EntrySide side, String amount) {
        insertLine(entryId, number, accountId, side, amount, USD.getCurrencyCode());
    }

    private void insertLine(
            JournalEntryId entryId, int number, LedgerAccountId accountId,
            EntrySide side, String amount, String currency) {
        jdbcTemplate.update("""
                insert into journal_line (
                    journal_entry_id, line_number, ledger_account_id, side, amount, currency
                ) values (?, ?, ?, ?, ?, ?)
                """, entryId.value(), number, accountId.value(), side.name(),
                new BigDecimal(amount), currency);
    }

    private static JournalLine line(
            LedgerAccountId account, EntrySide side, String amount) {
        return new JournalLine(account, side,
                new LedgerAmount(new BigDecimal(amount), USD));
    }
}
