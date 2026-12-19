package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.Transfer;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferStatus;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcTransferLifecycleRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<TransferLifecycleRecord> rowMapper = (resultSet, rowNumber) -> {
        TransferRequest request = new TransferRequest(
                new CustomerId((UUID) resultSet.getObject("initiating_customer_id")),
                new IdempotencyKey(resultSet.getString("idempotency_key")),
                new AccountId((UUID) resultSet.getObject("source_account_id")),
                Currency.getInstance(resultSet.getString("source_currency")),
                new AccountId((UUID) resultSet.getObject("destination_account_id")),
                Currency.getInstance(resultSet.getString("destination_currency")),
                new TransferAmount(
                        resultSet.getBigDecimal("amount").setScale(
                                Currency.getInstance(
                                        resultSet.getString("amount_currency"))
                                        .getDefaultFractionDigits()),
                        Currency.getInstance(resultSet.getString("amount_currency"))));

        TransferStatus status = TransferStatus.valueOf(resultSet.getString("status"));
        Transfer transfer = Transfer.initiate(
                new TransferId((UUID) resultSet.getObject("transfer_id")),
                request,
                resultSet.getTimestamp("created_at").toInstant());

        InstantAtStatus instantAtStatus = new InstantAtStatus(
                resultSet.getTimestamp("updated_at").toInstant(),
                status,
                resultSet.getString("failure_code"));
        transfer = restoreStatus(transfer, instantAtStatus);
        return new TransferLifecycleRecord(
                transfer,
                resultSet.getLong("version"));
    };

    public JdbcTransferLifecycleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    @Transactional
    public TransferLifecycleRecord save(Transfer transfer) {
        Objects.requireNonNull(transfer, "transfer must not be null");
        TransferRequest request = transfer.request();
        jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement statement = connection.prepareStatement("""
                    insert into transfer_lifecycle (
                        transfer_id, initiating_customer_id, idempotency_key,
                        source_account_id, source_currency,
                        destination_account_id, destination_currency,
                        amount, amount_currency, status, failure_code,
                        version, created_at, updated_at
                    ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """);
            statement.setObject(1, transfer.id().value());
            statement.setObject(2, request.initiatedBy().value());
            statement.setString(3, request.idempotencyKey().value());
            statement.setObject(4, request.sourceAccountId().value());
            statement.setString(5, request.sourceCurrency().getCurrencyCode());
            statement.setObject(6, request.destinationAccountId().value());
            statement.setString(7, request.destinationCurrency().getCurrencyCode());
            statement.setBigDecimal(8, request.amount().value().setScale(
                    request.amount().currency().getDefaultFractionDigits()));
            statement.setString(9, request.amount().currency().getCurrencyCode());
            statement.setString(10, transfer.status().name());
            statement.setString(11, transfer.failureCode());
            statement.setLong(12, 1L);
            statement.setTimestamp(13, Timestamp.from(transfer.createdAt()));
            statement.setTimestamp(14, Timestamp.from(transfer.updatedAt()));
            return statement;
        });
        return find(transfer.id()).orElseThrow(() ->
                new IllegalStateException("Saved transfer lifecycle record could not be reloaded"));
    }

    public Optional<TransferLifecycleRecord> find(TransferId transferId) {
        Objects.requireNonNull(transferId, "transferId must not be null");
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                    select transfer_id, initiating_customer_id, idempotency_key,
                           source_account_id, source_currency,
                           destination_account_id, destination_currency,
                           amount, amount_currency, status, failure_code,
                           version, created_at, updated_at
                    from transfer_lifecycle
                    where transfer_id = ?
                    """, rowMapper, transferId.value()));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Transactional
    public TransferLifecycleRecord update(
            TransferLifecycleRecord expected,
            Transfer next) {
        Objects.requireNonNull(expected, "expected record must not be null");
        Objects.requireNonNull(next, "next transfer must not be null");
        TransferId transferId = expected.transfer().id();
        TransferLifecycleRecord current = find(transferId)
                .orElseThrow(() -> new OptimisticLockConflictException(
                        transferId, expected.version()));
        if (current.version() != expected.version()
                || !sameSnapshot(current.transfer(), expected.transfer())) {
            throw new OptimisticLockConflictException(transferId, expected.version());
        }
        current.transfer().validateSuccessor(next);

        long nextVersion = expected.version() + 1L;
        int updated = jdbcTemplate.update("""
                        update transfer_lifecycle
                        set status = ?, failure_code = ?, version = ?, updated_at = ?
                        where transfer_id = ? and version = ?
                        """,
                next.status().name(),
                next.failureCode(),
                nextVersion,
                Timestamp.from(next.updatedAt()),
                next.id().value(),
                expected.version());
        if (updated != 1) {
            throw new OptimisticLockConflictException(
                    next.id(), expected.version());
        }
        return find(next.id()).orElseThrow(() ->
                new IllegalStateException("Updated transfer lifecycle record could not be reloaded"));
    }

    private static boolean sameSnapshot(Transfer left, Transfer right) {
        return left.id().equals(right.id())
                && left.request().isEquivalentTo(right.request())
                && left.status() == right.status()
                && left.createdAt().equals(right.createdAt())
                && left.updatedAt().equals(right.updatedAt())
                && Objects.equals(left.failureCode(), right.failureCode());
    }

    private static Transfer restoreStatus(
            Transfer transfer,
            InstantAtStatus state) {
        return switch (state.status()) {
            case INITIATED -> transfer;
            case PROCESSING -> transfer.startProcessing(state.at());
            case PENDING -> transfer.startProcessing(state.at()).markPending(state.at());
            case UNKNOWN -> transfer.startProcessing(state.at()).markUnknown(state.at());
            case SUCCEEDED -> transfer.startProcessing(state.at()).markSucceeded(state.at());
            case FAILED -> transfer.markFailed(state.failureCode(), state.at());
            case REVERSED -> transfer.startProcessing(state.at()).markSucceeded(state.at())
                    .markReversed(state.at());
        };
    }

    private record InstantAtStatus(
            java.time.Instant at,
            TransferStatus status,
            String failureCode) {
    }
}
