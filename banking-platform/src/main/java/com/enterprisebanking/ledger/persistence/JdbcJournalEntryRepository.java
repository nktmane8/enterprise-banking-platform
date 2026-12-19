package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalEntryStatus;
import com.enterprisebanking.ledger.domain.JournalLine;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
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
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement("""
                        insert into journal_entry (id, reference, description, status, created_at, reversal_of)
                        values (?, ?, ?, ?, ?, ?)
                        """);
                statement.setObject(1, entry.id().value());
                statement.setString(2, entry.reference());
                statement.setString(3, entry.description());
                statement.setString(4, entry.status().name());
                statement.setTimestamp(5, Timestamp.from(entry.createdAt()));
                statement.setObject(6, entry.reversalOf() == null ? null : entry.reversalOf().value());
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
        } catch (DuplicateKeyException exception) {
            throw new JournalEntryConflictException(
                    "Journal reference or reversal has already been persisted", exception);
        }
    }
}
