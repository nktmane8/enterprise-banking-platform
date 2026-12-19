package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryId;
import com.enterprisebanking.ledger.domain.JournalEntryStatus;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@JdbcTest
@Import({JdbcLedgerAccountRepository.class, JdbcJournalEntryRepository.class})
class JdbcLedgerPostingRepositoryTest {
    private static final Instant NOW = Instant.now().minusSeconds(60);
    private static final Currency USD = Currency.getInstance("USD");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcLedgerAccountRepository accountRepository;

    @Autowired
    private JdbcJournalEntryRepository journalRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("drop table if exists journal_line");
        jdbcTemplate.execute("drop table if exists journal_entry");
        jdbcTemplate.execute("drop table if exists ledger_account");
        jdbcTemplate.execute("""
                create table ledger_account (
                    ledger_account_id uuid primary key,
                    code varchar(32) not null unique,
                    name varchar(120) not null,
                    category varchar(16) not null,
                    status varchar(16) not null,
                    opened_at timestamp with time zone not null,
                    closed_at timestamp with time zone,
                    check ((status = 'ACTIVE' and closed_at is null)
                        or (status = 'CLOSED' and closed_at is not null))
                )
                """);
        jdbcTemplate.execute("""
                create table journal_entry (
                    journal_entry_id uuid primary key,
                    reference varchar(128) not null unique,
                    description varchar(512) not null,
                    created_at timestamp with time zone not null,
                    status varchar(16) not null,
                    reversal_of uuid unique references journal_entry(journal_entry_id),
                    posted_at timestamp with time zone,
                    check ((status = 'DRAFT' and posted_at is null)
                        or (status = 'POSTED' and posted_at is not null))
                )
                """);
        jdbcTemplate.execute("""
                create table journal_line (
                    journal_entry_id uuid not null references journal_entry(journal_entry_id),
                    line_number integer not null,
                    ledger_account_id uuid not null references ledger_account(ledger_account_id),
                    side varchar(8) not null,
                    amount numeric(19, 4) not null check (amount > 0),
                    currency varchar(3) not null,
                    primary key (journal_entry_id, line_number),
                    check (side in ('DEBIT', 'CREDIT'))
                )
                """);
    }

    @Test
    void savesAndReloadsChartOfAccountsEntriesAndClosesAnAccount() {
        LedgerAccount active = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        accountRepository.save(active);
        assertEquals(active.id(), accountRepository.find(active.id()).orElseThrow().id());

        LedgerAccount closed = active.close(NOW.plusSeconds(1));
        accountRepository.close(closed);

        LedgerAccount loaded = accountRepository.find(active.id()).orElseThrow();
        assertEquals(closed.status(), loaded.status());
        assertTrue(Duration.between(closed.closedAt(), loaded.closedAt()).abs()
                .compareTo(Duration.ofNanos(1_000)) <= 0);
    }

    @Test
    void postsAndReloadsBalancedJournalAtomically() {
        LedgerAccount debitAccount = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(
                "DEPOSIT-" + UUID.randomUUID(), LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry draft = journal(
                "POST-" + UUID.randomUUID(), debitAccount.id(), creditAccount.id());

        JournalEntry posted = journalRepository.post(draft);
        JournalEntry reloaded = journalRepository.find(posted.id()).orElseThrow();

        assertEquals(JournalEntryStatus.DRAFT, draft.status());
        assertEquals(JournalEntryStatus.POSTED, posted.status());
        assertEquals(JournalEntryStatus.POSTED, reloaded.status());
        assertEquals(posted.lines(), reloaded.lines());
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry where status = 'POSTED'", Integer.class));
        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from journal_line where journal_entry_id = ?",
                Integer.class, posted.id().value()));
    }

    @Test
    void rejectsUnbalancedDraftBeforeWritingAnyRows() {
        LedgerAccount debitAccount = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(
                "DEPOSIT-" + UUID.randomUUID(), LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry unbalanced = JournalEntry.draft(
                "UNBALANCED-" + UUID.randomUUID(), "Unbalanced journal", NOW,
                List.of(line(debitAccount.id(), EntrySide.DEBIT, "10.00"),
                        line(creditAccount.id(), EntrySide.CREDIT, "9.00")));

        assertThrows(IllegalStateException.class, () -> journalRepository.post(unbalanced));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry", Integer.class));
    }

    @Test
    void rollsBackHeaderAndLinesWhenAnAccountDoesNotExist() {
        LedgerAccount debitAccount = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        accountRepository.save(debitAccount);
        JournalEntry draft = journal(
                "MISSING-ACCOUNT-" + UUID.randomUUID(),
                debitAccount.id(), LedgerAccountId.generate());

        assertThrows(IllegalArgumentException.class, () -> journalRepository.post(draft));

        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_line", Integer.class));
    }

    @Test
    void rejectsPostingToAClosedLedgerAccount() {
        LedgerAccount debitAccount = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(
                "DEPOSIT-" + UUID.randomUUID(), LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        accountRepository.close(debitAccount.close(NOW.plusSeconds(1)));

        assertThrows(IllegalStateException.class,
                () -> journalRepository.post(
                        journal("CLOSED-" + UUID.randomUUID(),
                                debitAccount.id(), creditAccount.id())));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry", Integer.class));
    }

    @Test
    void preventsTwoReversalEntriesForTheSameOriginal() {
        LedgerAccount debitAccount = account(
                "CASH-" + UUID.randomUUID(), LedgerAccountCategory.ASSET);
        LedgerAccount creditAccount = account(
                "DEPOSIT-" + UUID.randomUUID(), LedgerAccountCategory.LIABILITY);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);
        JournalEntry original = journal(
                "ORIGINAL-" + UUID.randomUUID(), debitAccount.id(), creditAccount.id());
        JournalEntry posted = journalRepository.post(original);
        journalRepository.post(posted.reverse("REVERSAL-" + UUID.randomUUID(), NOW.plusSeconds(1)));

        assertThrows(DataIntegrityViolationException.class,
                () -> journalRepository.post(
                        posted.reverse("SECOND-REVERSAL-" + UUID.randomUUID(), NOW.plusSeconds(2))));
        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from journal_entry", Integer.class));
    }

    @Test
    void returnsEmptyForAnUnknownJournalId() {
        assertFalse(journalRepository.find(new JournalEntryId(UUID.randomUUID())).isPresent());
        assertTrue(accountRepository.find(LedgerAccountId.generate()).isEmpty());
    }

    private LedgerAccount account(String code, LedgerAccountCategory category) {
        return LedgerAccount.open(
                LedgerAccountId.generate(), code.substring(0, Math.min(code.length(), 32)),
                "Test " + category, category, NOW);
    }

    private JournalEntry journal(
            String reference, LedgerAccountId debitAccount, LedgerAccountId creditAccount) {
        return JournalEntry.draft(reference, "Synthetic posting", NOW,
                List.of(line(debitAccount, EntrySide.DEBIT, "10.00"),
                        line(creditAccount, EntrySide.CREDIT, "10.00")));
    }

    private static JournalLine line(
            LedgerAccountId account, EntrySide side, String amount) {
        return new JournalLine(account, side,
                new LedgerAmount(new BigDecimal(amount), USD));
    }
}
