package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.AccountStatus;
import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import com.enterprisebanking.ledger.persistence.JdbcJournalEntryRepository;
import com.enterprisebanking.transfer.domain.Transfer;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferStatus;
import com.enterprisebanking.transfer.persistence.JdbcTransferAccountRepository;
import com.enterprisebanking.transfer.persistence.JdbcTransferLifecycleRepository;
import com.enterprisebanking.transfer.persistence.TransferAccountSnapshot;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyRepository;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyReservation;
import com.enterprisebanking.transfer.persistence.TransferLifecycleRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class TransferOrchestrationService {
    private final TransferIdempotencyRepository idempotencyRepository;
    private final JdbcTransferLifecycleRepository lifecycleRepository;
    private final JdbcTransferAccountRepository accountRepository;
    private final JdbcJournalEntryRepository journalRepository;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;

    public TransferOrchestrationService(
            TransferIdempotencyRepository idempotencyRepository,
            JdbcTransferLifecycleRepository lifecycleRepository,
            JdbcTransferAccountRepository accountRepository,
            JdbcJournalEntryRepository journalRepository,
            JdbcTemplate jdbcTemplate,
            Clock transferIdempotencyClock) {
        this.idempotencyRepository = Objects.requireNonNull(
                idempotencyRepository, "idempotencyRepository must not be null");
        this.lifecycleRepository = Objects.requireNonNull(
                lifecycleRepository, "lifecycleRepository must not be null");
        this.accountRepository = Objects.requireNonNull(
                accountRepository, "accountRepository must not be null");
        this.journalRepository = Objects.requireNonNull(
                journalRepository, "journalRepository must not be null");
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
        this.clock = Objects.requireNonNull(transferIdempotencyClock, "clock must not be null");
    }

    /**
     * Executes an internal same-currency transfer as one PostgreSQL transaction:
     * idempotency reservation, account locks/authorization, balance projections,
     * lifecycle, double-entry journal and outbox event all commit or roll back.
     */
    @Transactional
    public TransferExecutionResult execute(TransferRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        Instant now = clock.instant();

        TransferIdempotencyRepository.ReservationOutcome outcome =
                idempotencyRepository.reserve(request, TransferId.generate(), now);
        TransferIdempotencyReservation reservation = outcome.reservation();

        if (!reservation.fingerprint().equals(request.fingerprint())) {
            throw new IdempotencyConflictException(
                    "The idempotency key is already associated with a different transfer request");
        }

        if (outcome.disposition() == TransferIdempotencyRepository.ReservationDisposition.REPLAYED) {
            TransferLifecycleRecord existing = lifecycleRepository.find(reservation.transferId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Idempotency reservation exists without its transfer lifecycle"));
            if (existing.transfer().status() != reservation.status()) {
                throw new IllegalStateException(
                        "Transfer lifecycle and idempotency status are inconsistent");
            }
            return new TransferExecutionResult(existing.transfer(), true);
        }

        Map<UUID, TransferAccountSnapshot> lockedAccounts = accountRepository.lockForTransfer(
                request.sourceAccountId(), request.destinationAccountId());
        TransferAccountSnapshot source = lockedAccounts.get(request.sourceAccountId().value());
        TransferAccountSnapshot destination = lockedAccounts.get(request.destinationAccountId().value());
        if (source == null || destination == null) {
            throw new TransferAccountNotFoundException(
                    "One or more transfer accounts do not exist");
        }
        authorizeAndValidateAccounts(request, source, destination);

        Transfer initiated = Transfer.initiate(reservation.transferId(), request, now);
        TransferLifecycleRecord lifecycle = lifecycleRepository.save(initiated);
        Instant processingAt = notBefore(clock.instant(), lifecycle.transfer().updatedAt());
        Transfer processing = lifecycle.transfer().startProcessing(processingAt);
        lifecycle = lifecycleRepository.update(lifecycle, processing);

        accountRepository.debitAndCredit(source, destination, request.amount());

        JournalEntry journal = JournalEntry.draft(
                "TRANSFER:" + reservation.transferId().value(),
                "Internal account transfer",
                processingAt,
                List.of(
                        new JournalLine(source.ledgerAccountId(), EntrySide.DEBIT,
                                new LedgerAmount(request.amount().value(), request.amount().currency())),
                        new JournalLine(destination.ledgerAccountId(), EntrySide.CREDIT,
                                new LedgerAmount(request.amount().value(), request.amount().currency()))));
        journal.post();
        journalRepository.savePosted(journal);

        Instant completedAt = notBefore(clock.instant(), lifecycle.transfer().updatedAt());
        Transfer succeeded = lifecycle.transfer().markSucceeded(completedAt);
        lifecycle = lifecycleRepository.update(lifecycle, succeeded);
        idempotencyRepository.updateStatus(reservation, TransferStatus.SUCCEEDED, completedAt);
        insertOutboxEvent(succeeded, completedAt);

        return new TransferExecutionResult(lifecycle.transfer(), false);
    }

    private void authorizeAndValidateAccounts(
            TransferRequest request,
            TransferAccountSnapshot source,
            TransferAccountSnapshot destination) {
        if (!source.customerId().equals(request.initiatedBy())) {
            throw new TransferAuthorizationException(
                    "Initiating customer is not authorized to debit the source account");
        }
        requireAccountCanPost(source, "source");
        requireAccountCanPost(destination, "destination");

        if (!source.currency().equals(request.sourceCurrency())
                || !destination.currency().equals(request.destinationCurrency())
                || !request.amount().currency().equals(source.currency())) {
            throw new IllegalArgumentException("Transfer currency does not match both bank accounts");
        }
        if (source.availableBalance().compareTo(request.amount().value()) < 0) {
            throw new InsufficientFundsException("Source account has insufficient available funds");
        }
    }

    private static void requireAccountCanPost(TransferAccountSnapshot account, String role) {
        if (account.status() != AccountStatus.ACTIVE
                || account.ledgerAccountStatus() != LedgerAccountStatus.ACTIVE) {
            throw new TransferAccountUnavailableException(
                    "The " + role + " account or its ledger account is not active");
        }
    }

    private static Instant notBefore(Instant candidate, Instant persistedTimestamp) {
        return candidate.isBefore(persistedTimestamp) ? persistedTimestamp : candidate;
    }

    private void insertOutboxEvent(Transfer transfer, Instant occurredAt) {
        TransferRequest request = transfer.request();
        String payload = "{"
                + "\"transferId\":\"" + transfer.id().value() + "\","
                + "\"sourceAccountId\":\"" + request.sourceAccountId().value() + "\","
                + "\"destinationAccountId\":\"" + request.destinationAccountId().value() + "\","
                + "\"amount\":\"" + request.amount().value().toPlainString() + "\","
                + "\"currency\":\"" + request.amount().currency().getCurrencyCode() + "\","
                + "\"status\":\"SUCCEEDED\""
                + "}";

        jdbcTemplate.update("""
                insert into outbox_event (
                    event_id, aggregate_type, aggregate_id, event_type, payload,
                    status, attempt_count, created_at, next_attempt_at
                ) values (?, 'TRANSFER', ?, 'TransferSucceeded', ?::jsonb,
                          'PENDING', 0, ?, ?)
                """, UUID.randomUUID(), transfer.id().value(), payload,
                java.sql.Timestamp.from(occurredAt), java.sql.Timestamp.from(occurredAt));
    }
}
