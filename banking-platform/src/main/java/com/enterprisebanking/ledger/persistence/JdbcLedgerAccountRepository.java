package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.ledger.domain.LedgerId;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcLedgerAccountRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<LedgerAccount> rowMapper = (resultSet, rowNumber) -> {
        LedgerAccount account = LedgerAccount.open(
                new LedgerId((UUID) resultSet.getObject("ledger_id")),
                new LedgerAccountId((UUID) resultSet.getObject("id")),
                resultSet.getString("code"),
                resultSet.getString("name"),
                LedgerAccountCategory.valueOf(resultSet.getString("category")),
                resultSet.getTimestamp("opened_at").toInstant());
        if (LedgerAccountStatus.CLOSED.name().equals(resultSet.getString("status"))) {
            return account.close(resultSet.getTimestamp("closed_at").toInstant());
        }
        return account;
    };

    public JdbcLedgerAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    public void save(LedgerAccount account) {
        Objects.requireNonNull(account, "account must not be null");
        if (account.status() != LedgerAccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Only a new active ledger account can be saved");
        }
        jdbcTemplate.update("""
                insert into ledger_account (
                    id, ledger_id, code, name, category, status, opened_at, closed_at
                ) values (?, ?, ?, ?, ?, ?, ?, null)
                """,
                account.id().value(),
                account.ledgerId().value(),
                account.code(),
                account.name(),
                account.category().name(),
                account.status().name(),
                Timestamp.from(account.openedAt()));
    }

    public Optional<LedgerAccount> findById(LedgerAccountId accountId) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                    select id, ledger_id, code, name, category, status, opened_at, closed_at
                    from ledger_account where id = ?
                    """, rowMapper, accountId.value()));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    public Optional<LedgerAccount> findByCode(LedgerId ledgerId, String accountCode) {
        Objects.requireNonNull(ledgerId, "ledgerId must not be null");
        Objects.requireNonNull(accountCode, "accountCode must not be null");
        String normalizedCode = accountCode.strip().toUpperCase(Locale.ROOT);
        if (normalizedCode.isEmpty()) {
            throw new IllegalArgumentException("accountCode must not be blank");
        }
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                    select id, ledger_id, code, name, category, status, opened_at, closed_at
                    from ledger_account
                    where ledger_id = ? and code = ?
                    """, rowMapper, ledgerId.value(), normalizedCode));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    /** Compare-and-set close against the complete immutable snapshot. */
    public LedgerAccount close(LedgerAccount expected, Instant closedAt) {
        Objects.requireNonNull(expected, "expected account must not be null");
        LedgerAccount closed = expected.close(closedAt);
        int updated = jdbcTemplate.update("""
                        update ledger_account
                        set status = ?, closed_at = ?
                        where id = ? and ledger_id = ? and code = ? and name = ?
                          and category = ? and status = ? and opened_at = ? and closed_at is null
                        """,
                LedgerAccountStatus.CLOSED.name(),
                Timestamp.from(closed.closedAt()),
                expected.id().value(),
                expected.ledgerId().value(),
                expected.code(),
                expected.name(),
                expected.category().name(),
                LedgerAccountStatus.ACTIVE.name(),
                Timestamp.from(expected.openedAt()));
        if (updated != 1) {
            throw new LedgerAccountConflictException(expected.id());
        }
        return closed;
    }
}
