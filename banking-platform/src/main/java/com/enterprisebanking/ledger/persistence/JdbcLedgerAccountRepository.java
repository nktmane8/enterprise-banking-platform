package com.enterprisebanking.ledger.persistence;

import com.enterprisebanking.ledger.domain.LedgerAccount;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JdbcLedgerAccountRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<LedgerAccount> rowMapper = (resultSet, rowNumber) -> {
        LedgerAccount account = LedgerAccount.open(
                new LedgerAccountId(resultSet.getObject("ledger_account_id", java.util.UUID.class)),
                resultSet.getString("code"),
                resultSet.getString("name"),
                LedgerAccountCategory.valueOf(resultSet.getString("category")),
                resultSet.getTimestamp("opened_at").toInstant());
        if (LedgerAccountStatus.CLOSED.name().equals(resultSet.getString("status"))) {
            account = account.close(resultSet.getTimestamp("closed_at").toInstant());
        }
        return account;
    };

    public JdbcLedgerAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    public void save(LedgerAccount account) {
        Objects.requireNonNull(account, "account must not be null");
        if (account.status() != LedgerAccountStatus.ACTIVE || account.closedAt() != null) {
            throw new IllegalArgumentException("Only a new active ledger account can be saved");
        }
        jdbcTemplate.update("""
                insert into ledger_account (
                    ledger_account_id, code, name, category, status, opened_at, closed_at
                ) values (?, ?, ?, ?, ?, ?, ?)
                """,
                account.id().value(),
                account.code(),
                account.name(),
                account.category().name(),
                account.status().name(),
                Timestamp.from(account.openedAt()),
                account.closedAt() == null ? null : Timestamp.from(account.closedAt()));
    }

    public Optional<LedgerAccount> find(LedgerAccountId accountId) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        List<LedgerAccount> rows = jdbcTemplate.query("""
                select ledger_account_id, code, name, category, status, opened_at, closed_at
                from ledger_account
                where ledger_account_id = ?
                """, rowMapper, accountId.value());
        return rows.stream().findFirst();
    }

    public void close(LedgerAccount closedAccount) {
        Objects.requireNonNull(closedAccount, "closedAccount must not be null");
        if (closedAccount.status() != LedgerAccountStatus.CLOSED
                || closedAccount.closedAt() == null) {
            throw new IllegalArgumentException("A closed ledger account snapshot is required");
        }

        int updated = jdbcTemplate.update("""
                        update ledger_account
                        set status = 'CLOSED', closed_at = ?
                        where ledger_account_id = ? and status = 'ACTIVE'
                        """,
                Timestamp.from(closedAccount.closedAt()),
                closedAccount.id().value());
        if (updated != 1) {
            throw new IllegalStateException(
                    "Ledger account is missing or is no longer active: " + closedAccount.id());
        }
    }

    LedgerAccountStatus lockStatus(LedgerAccountId accountId) {
        try {
            return LedgerAccountStatus.valueOf(jdbcTemplate.queryForObject("""
                    select status
                    from ledger_account
                    where ledger_account_id = ?
                    for update
                    """, String.class, accountId.value()));
        } catch (EmptyResultDataAccessException exception) {
            throw new IllegalArgumentException(
                    "Ledger account does not exist: " + accountId, exception);
        }
    }
}
