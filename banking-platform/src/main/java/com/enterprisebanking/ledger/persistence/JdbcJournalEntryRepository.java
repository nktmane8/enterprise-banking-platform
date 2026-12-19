package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryStatus;
import com.enterprisebanking.ledger.domain.JournalLine;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
public class JdbcJournalEntryRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcJournalEntryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    /** Persists a domain-validated journal header and all lines atomically. */
    @Transactional
    public void savePosted(JournalEntry entry) {
        Objects.requireNonNull(entry, "entry must not be null");
        if (entry.status() != JournalEntryStatus.POSTED) {
            throw new IllegalArgumentException("Only a validated, posted journal can be persisted");
        }
        List<JournalLine> lines = entry.lines();
        if (lines.size() < 2) {
            throw new IllegalArgumentException("A posted journal must contain at least two lines");
        }

        try {
            lockActiveAccounts(lines);
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement("""
                        insert into journal_entry (id, reference, description, status, created_at, reversal_of)
                        values (?, ?, ?, 'DRAFT', ?, ?)
                        """);
                statement.setObject(1, entry.id().value());
                statement.setString(2, entry.reference());
                statement.setString(3, entry.description());
                statement.setTimestamp(4, Timestamp.from(entry.createdAt()));
                statement.setObject(5, entry.reversalOf() == null ? null : entry.reversalOf().value());
                return statement;
            });

            jdbcTemplate.batchUpdate("""
                    insert into journal_line (
                        id, journal_entry_id, line_number, ledger_account_id, side, amount, currency
                    ) values (?, ?, ?, ?, ?, ?, ?)
                    """, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement statement, int index) throws java.sql.SQLException {
                    JournalLine line = lines.get(index);
                    statement.setObject(1, UUID.randomUUID());
                    statement.setObject(2, entry.id().value());
                    statement.setInt(3, index + 1);
                    statement.setObject(4, line.ledgerAccountId().value());
                    statement.setString(5, line.side().name());
                    statement.setBigDecimal(6, line.amount().value());
                    statement.setString(7, line.amount().currency().getCurrencyCode());
                }

                @Override
                public int getBatchSize() {
                    return lines.size();
                }
            });

            int posted = jdbcTemplate.update("""
                    update journal_entry
                    set status = 'POSTED'
                    where id = ? and status = 'DRAFT'
                    """, entry.id().value());
            if (posted != 1) {
                throw new IllegalStateException(
                        "Journal entry could not transition from DRAFT to POSTED");
            }
        } catch (DuplicateKeyException exception) {
            throw new JournalEntryConflictException(
                    "Journal reference or reversal has already been persisted", exception);
        }
    }

    /**
     * Lock referenced accounts in a stable order so concurrent postings that
     * touch overlapping accounts do not acquire row locks in line order.
     * PostgreSQL's line-insert trigger independently verifies ACTIVE status.
     */
    private void lockActiveAccounts(List<JournalLine> lines) {
        List<UUID> accountIds = lines.stream()
                .map(line -> line.ledgerAccountId().value())
                .distinct()
                .sorted(Comparator.comparing(UUID::toString))
                .toList();
        Boolean postgres = jdbcTemplate.execute((ConnectionCallback<Boolean>) connection ->
                "PostgreSQL".equals(connection.getMetaData().getDatabaseProductName()));

        for (UUID accountId : accountIds) {
            if (Boolean.TRUE.equals(postgres)) {
                // The SECURITY DEFINER helper acquires FOR SHARE while preserving
                // least-privilege grants for the application runtime role.
                jdbcTemplate.query(
                        "select public.assert_active_ledger_account_for_posting(?)",
                        (resultSet, rowNumber) -> resultSet.getObject(1),
                        accountId);
            } else {
                // H2 is a fast behavioural test double; PostgreSQL CI proves the
                // real row-lock and trigger guarantees.
                String status;
                try {
                    status = jdbcTemplate.queryForObject("""
                            select status from ledger_account where id = ?
                            """, String.class, accountId);
                } catch (EmptyResultDataAccessException missing) {
                    throw new IllegalArgumentException(
                            "Journal references a missing ledger account: " + accountId, missing);
                }
                if (!"ACTIVE".equals(status)) {
                    throw new IllegalStateException(
                            "A closed ledger account cannot accept new postings: " + accountId);
                }
            }
        }
    }

}
