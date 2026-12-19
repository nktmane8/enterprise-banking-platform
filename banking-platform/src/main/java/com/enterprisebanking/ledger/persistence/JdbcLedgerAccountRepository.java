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
                new LedgerAccountId((UUID) resultSet.getObject("account_id")),
                resultSet.getString("account_code"),
                resultSet.getString("account_name"),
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

        jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement statement = connection.prepareStatement("""
                    insert into ledger_account (
                        ledger_id, account_id, account_code, account_name,
                        category, status, opened_at, closed_at
                    ) values (?, ?, ?, ?, ?, ?, ?, null)
                    """);
            statement.setObject(1, account.ledgerId().value());
            statement.setObject(2, account.id().value());
            statement.setString(3, account.code());
            statement.setString(4, account.name());
            statement.setString(5, account.category().name());
            statement.setString(6, account.status().name());
            statement.setTimestamp(7, Timestamp.from(account.openedAt()));
            return statement;
        });
    }

    public Optional<LedgerAccount> findById(LedgerAccountId accountId) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                    select ledger_id, account_id, account_code, account_name,
                           category, status, opened_at, closed_at
                    from ledger_account
                    where account_id = ?
                    """, rowMapper, accountId.value()));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    public Optional<LedgerAccount> findByCode(LedgerId ledgerId, String accountCode) {
        Objects.requireNonNull(ledgerId, "ledgerId must not be null");
        Objects.requireNonNull(accountCode, "accountCode must not be null");
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                    select ledger_id, account_id, account_code, account_name,
                           category, status, opened_at, closed_at
                    from ledger_account
                    where ledger_id = ? and account_code = ?
                    """, rowMapper, ledgerId.value(),
                    accountCode.strip().toUpperCase(Locale.ROOT)));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    public LedgerAccount close(LedgerAccount expected, Instant closedAt) {
        Objects.requireNonNull(expected, "expected account must not be null");
        LedgerAccount closed = expected.close(closedAt);

        int updated = jdbcTemplate.update("""
                        update ledger_account
                        set status = ?, closed_at = ?
                        where ledger_id = ? and account_id = ?
                          and account_code = ? and account_name = ? and category = ?
                          and status = ? and opened_at = ? and closed_at is null
                        """,
                LedgerAccountStatus.CLOSED.name(),
                Timestamp.from(closed.closedAt()),
                expected.ledgerId().value(),
                expected.id().value(),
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
