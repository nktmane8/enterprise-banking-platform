package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferRequestFingerprint;
import com.enterprisebanking.transfer.domain.TransferStatus;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcTransferIdempotencyRepository
        implements TransferIdempotencyRepository {
    private static final RowMapper<TransferIdempotencyReservation> ROW_MAPPER =
            (resultSet, rowNumber) -> new TransferIdempotencyReservation(
                    new CustomerId((UUID) resultSet.getObject("initiating_customer_id")),
                    new IdempotencyKey(resultSet.getString("idempotency_key")),
                    new TransferRequestFingerprint(resultSet.getString("fingerprint")),
                    new TransferId((UUID) resultSet.getObject("transfer_id")),
                    TransferStatus.valueOf(resultSet.getString("status")),
                    resultSet.getLong("version"),
                    resultSet.getTimestamp("created_at").toInstant(),
                    resultSet.getTimestamp("updated_at").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public JdbcTransferIdempotencyRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    @Override
    public ReservationOutcome reserve(
            TransferRequest request,
            TransferId transferId,
            Instant reservedAt) {
        try {
            jdbcTemplate.update(connection -> {
                java.sql.PreparedStatement statement = connection.prepareStatement("""
                        insert into transfer_idempotency (
                            initiating_customer_id,
                            idempotency_key,
                            fingerprint,
                            transfer_id,
                            status,
                            version,
                            created_at,
                            updated_at
                        ) values (?, ?, ?, ?, ?, ?, ?, ?)
                        """);
                statement.setObject(1, request.initiatedBy().value());
                statement.setString(2, request.idempotencyKey().value());
                statement.setString(3, request.fingerprint().value());
                statement.setObject(4, transferId.value());
                statement.setString(5, TransferStatus.INITIATED.name());
                statement.setLong(6, 1L);
                statement.setTimestamp(7, Timestamp.from(reservedAt));
                statement.setTimestamp(8, Timestamp.from(reservedAt));
                return statement;
            });
            return new ReservationOutcome(
                    find(request.initiatedBy(), request.idempotencyKey()).orElseThrow(),
                    ReservationDisposition.CREATED);
        } catch (DuplicateKeyException exception) {
            TransferIdempotencyReservation existing =
                    find(request.initiatedBy(), request.idempotencyKey())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Unique-key conflict did not return an existing reservation"));
            return new ReservationOutcome(existing, ReservationDisposition.REPLAYED);
        }
    }

    @Override
    public Optional<TransferIdempotencyReservation> find(
            CustomerId customerId,
            IdempotencyKey idempotencyKey) {
        try {
            return Optional.of(jdbcTemplate.queryForObject("""
                            select
                                initiating_customer_id,
                                idempotency_key,
                                fingerprint,
                                transfer_id,
                                status,
                                version,
                                created_at,
                                updated_at
                            from transfer_idempotency
                            where initiating_customer_id = ? and idempotency_key = ?
                            """,
                    ROW_MAPPER,
                    customerId.value(),
                    idempotencyKey.value()));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }
}
