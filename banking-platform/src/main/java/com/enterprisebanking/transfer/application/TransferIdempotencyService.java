package com.enterprisebanking.transfer.application;

import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyReservation;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyRepository;

import java.time.Clock;
import java.util.Objects;
import java.util.function.Supplier;

public final class TransferIdempotencyService {
    private final TransferIdempotencyRepository repository;
    private final Clock clock;
    private final Supplier<TransferId> transferIdSupplier;

    public TransferIdempotencyService(
            TransferIdempotencyRepository repository,
            Clock clock,
            Supplier<TransferId> transferIdSupplier) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.transferIdSupplier = Objects.requireNonNull(
                transferIdSupplier, "transfer id supplier must not be null");
    }

    public TransferIdempotencyReservation reserve(TransferRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        TransferIdempotencyRepository.ReservationOutcome outcome =
                repository.reserve(request, transferIdSupplier.get(), clock.instant());
        TransferIdempotencyReservation reservation = outcome.reservation();

        if (!reservation.fingerprint().equals(request.fingerprint())) {
            throw new IdempotencyConflictException(
                    "The idempotency key is already associated with a different transfer request");
        }
        return reservation;
    }
}
