package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryId;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcJournalEntryRepository {
    private final JdbcTemplate jdbcTemplate;
    private final JdbcLedgerAccountRepository accountRepository;
    private final Clock clock;

    private final RowMapper<JournalLine> lineMapper = (resultSet, rowNumber) -> {
        Currency currency = Currency.getInstance(resultSet.getString("currency"));
        BigDecimal value = resultSet.getBigDecimal("amount")
                .setScale(currency.getDefaultFractionDigits());
        return new JournalLine(
                new LedgerAccountId(resultSet.getObject("ledger_account_id", UUID.class)),
                EntrySide.valueOf(resultSet.getString("side")),
                new LedgerAmount(value, currency));
    };

    @Autowired
    public JdbcJournalEntryRepository(
            JdbcTemplate jdbcTemplate,
            JdbcLedgerAccountRepository accountRepository) {
        this(jdbcTemplate, accountRepository, Clock.systemUTC());
    }

    public JdbcJournalEntryRepository(
            JdbcTemplate jdbcTemplate,
            JdbcLedgerAccountRepository accountRepository,
            Clock clock) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
        this.accountRepository = Objects.requireNonNull(
                accountRepository, "accountRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public JournalEntry post(JournalEntry journalEntry) {
        Objects.requireNonNull(journalEntry, "journalEntry must not be null");
        JournalEntry posted = journalEntry.postedCopy();
        Instant postedAt = clock.instant();
        if (postedAt.isBefore(posted.createdAt())) {
            throw new IllegalArgumentException("postedAt must not be before createdAt");
        }

        lockActiveAccounts(posted.lines());
        jdbcTemplate.update("""
                insert into journal_entry (
                    journal_entry_id, reference, description, created_at,
                    status, reversal_of, posted_at
                ) values (?, ?, ?, ?, 'DRAFT', ?, null)
                """,
                posted.id().value(),
                posted.reference(),
                posted.description(),
                Timestamp.from(posted.createdAt()),
                posted.reversalOf() == null ? null : posted.reversalOf().value());

        for (int i = 0; i < posted.lines().size(); i++) {
            JournalLine line = posted.lines().get(i);
            jdbcTemplate.update("""
                    insert into journal_line (
                        journal_entry_id, line_number, ledger_account_id,
                        side, amount, currency
                    ) values (?, ?, ?, ?, ?, ?)
                    """,
                    posted.id().value(),
                    i + 1,
                    line.ledgerAccountId().value(),
                    line.side().name(),
                    line.amount().value(),
                    line.amount().currency().getCurrencyCode());
        }

        int updated = jdbcTemplate.update("""
                update journal_entry
                set status = 'POSTED', posted_at = ?
                where journal_entry_id = ? and status = 'DRAFT'
                """, Timestamp.from(postedAt), posted.id().value());
        if (updated != 1) {
            throw new IllegalStateException("Journal entry could not be posted: " + posted.id());
        }
        return posted;
    }

    public Optional<JournalEntry> find(JournalEntryId journalEntryId) {
        Objects.requireNonNull(journalEntryId, "journalEntryId must not be null");
        JournalHeader header;
        try {
            header = jdbcTemplate.queryForObject("""
                    select journal_entry_id, reference, description, created_at, reversal_of
                    from journal_entry
                    where journal_entry_id = ? and status = 'POSTED'
                    """, (resultSet, rowNumber) -> new JournalHeader(
                    new JournalEntryId(resultSet.getObject("journal_entry_id", UUID.class)),
                    resultSet.getString("reference"),
                    resultSet.getString("description"),
                    resultSet.getTimestamp("created_at").toInstant(),
                    resultSet.getObject("reversal_of", UUID.class)), journalEntryId.value());
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }

        List<JournalLine> lines = jdbcTemplate.query("""
                select ledger_account_id, side, amount, currency
                from journal_line
                where journal_entry_id = ?
                order by line_number
                """, lineMapper, journalEntryId.value());
        return Optional.of(JournalEntry.restorePosted(
                header.id(),
                header.reference(),
                header.description(),
                header.createdAt(),
                lines,
                header.reversalOf() == null ? null : new JournalEntryId(header.reversalOf())));
    }

    private void lockActiveAccounts(List<JournalLine> lines) {
        List<LedgerAccountId> accountIds = new ArrayList<>(lines.stream()
                .map(JournalLine::ledgerAccountId)
                .distinct()
                .toList());
        accountIds.sort(Comparator.comparing(id -> id.value().toString()));
        for (LedgerAccountId accountId : accountIds) {
            if (accountRepository.lockStatus(accountId) != LedgerAccountStatus.ACTIVE) {
                throw new IllegalStateException(
                        "A closed ledger account cannot accept new postings: " + accountId);
            }
        }
    }

    private record JournalHeader(
            JournalEntryId id,
            String reference,
            String description,
            Instant createdAt,
            UUID reversalOf) {
    }
}
