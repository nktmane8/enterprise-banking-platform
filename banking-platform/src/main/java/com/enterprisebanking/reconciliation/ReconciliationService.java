package com.enterprisebanking.reconciliation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ReconciliationService {
    private record Difference(
            UUID bankAccountId,
            UUID ledgerAccountId,
            String currency,
            BigDecimal projectionBalance,
            BigDecimal ledgerBalance) {
        BigDecimal difference() {
            return projectionBalance.subtract(ledgerBalance);
        }
    }

    private static final RowMapper<Difference> DIFFERENCE_MAPPER = (resultSet, rowNumber) ->
            new Difference(
                    (UUID) resultSet.getObject("bank_account_id"),
                    (UUID) resultSet.getObject("ledger_account_id"),
                    resultSet.getString("currency"),
                    resultSet.getBigDecimal("projection_balance"),
                    resultSet.getBigDecimal("ledger_balance"));

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public ReconciliationService(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Compares every bank-account balance projection to its posted ledger subledger
     * under a repeatable-read snapshot. Discrepancies are recorded; financial history
     * and account balances are never silently corrected by reconciliation.
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public ReconciliationResult reconcile() {
        UUID runId = UUID.randomUUID();
        Instant startedAt = clock.instant();
        jdbcTemplate.update("""
                insert into reconciliation_run (
                    run_id, status, started_at, account_count, discrepancy_count
                ) values (?, 'RUNNING', ?, 0, 0)
                """, runId, Timestamp.from(startedAt));

        int accountCount = jdbcTemplate.queryForObject(
                "select count(*) from bank_account", Integer.class);
        List<Difference> differences = jdbcTemplate.query("""
                select ba.id as bank_account_id,
                       ba.ledger_account_id,
                       ba.currency,
                       ba.available_balance as projection_balance,
                       coalesce(ledger.ledger_balance, 0.0000) as ledger_balance
                from bank_account ba
                join ledger_account account_ledger on account_ledger.id = ba.ledger_account_id
                left join (
                    select jl.ledger_account_id,
                           jl.currency,
                           sum(case
                               when (la.category in ('LIABILITY', 'EQUITY', 'INCOME')
                                     and jl.side = 'CREDIT')
                                 or (la.category in ('ASSET', 'EXPENSE')
                                     and jl.side = 'DEBIT')
                               then jl.amount
                               else -jl.amount
                           end) as ledger_balance
                    from journal_line jl
                    join journal_entry je
                      on je.id = jl.journal_entry_id and je.status = 'POSTED'
                    join ledger_account la on la.id = jl.ledger_account_id
                    group by jl.ledger_account_id, jl.currency, la.category
                ) ledger
                  on ledger.ledger_account_id = ba.ledger_account_id
                 and ledger.currency = ba.currency
                where ba.available_balance <> coalesce(ledger.ledger_balance, 0.0000)
                order by ba.id
                """, DIFFERENCE_MAPPER);

        for (Difference difference : differences) {
            jdbcTemplate.update("""
                    insert into reconciliation_exception (
                        exception_id, run_id, bank_account_id, ledger_account_id,
                        currency, projection_balance, ledger_balance, difference, detected_at
                    ) values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), runId,
                    difference.bankAccountId(), difference.ledgerAccountId(),
                    difference.currency(), difference.projectionBalance(),
                    difference.ledgerBalance(), difference.difference(),
                    Timestamp.from(startedAt));
        }

        Instant completedAt = clock.instant();
        int updated = jdbcTemplate.update("""
                update reconciliation_run
                set status = 'COMPLETED', completed_at = ?,
                    account_count = ?, discrepancy_count = ?
                where run_id = ? and status = 'RUNNING'
                """, Timestamp.from(completedAt), accountCount, differences.size(), runId);
        if (updated != 1) {
            throw new IllegalStateException("Reconciliation run did not remain RUNNING");
        }

        return new ReconciliationResult(
                runId, accountCount, differences.size(), startedAt, completedAt);
    }
}
