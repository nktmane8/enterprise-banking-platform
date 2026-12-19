package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.transfer.domain.TransferRequestFingerprint;
import com.enterprisebanking.transfer.domain.TransferStatus;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyReservation;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferIdempotencyServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");
    private static final CustomerId CUSTOMER =
            new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId SOURCE =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final AccountId DESTINATION =
            new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000003"));
    private static final Currency INR = Currency.getInstance("INR");

    @Test
    void createsOneReservationForAFirstRequest() {
        InMemoryIdempotencyRepository repository = new InMemoryIdempotencyRepository();
        TransferIdempotencyService service = service(repository);

        TransferIdempotencyReservation reservation =
                service.reserve(request("transfer-001", "100.00"));

        assertEquals(TransferStatus.INITIATED, reservation.status());
        assertEquals(1L, reservation.version());
    }

    @Test
    void returnsTheOriginalReservationForTheSameKeyAndPayload() {
        InMemoryIdempotencyRepository repository = new InMemoryIdempotencyRepository();
        TransferIdempotencyService service = service(repository);
        TransferRequest first = request("transfer-001", "100.0");

        TransferIdempotencyReservation firstReservation = service.reserve(first);
        TransferIdempotencyReservation replayReservation =
                service.reserve(request("transfer-001", "100.00"));

        assertEquals(firstReservation.transferId(), replayReservation.transferId());
        assertEquals(firstReservation.fingerprint(), replayReservation.fingerprint());
    }

    @Test
    void rejectsTheSameKeyWithADifferentPayload() {
        InMemoryIdempotencyRepository repository = new InMemoryIdempotencyRepository();
        TransferIdempotencyService service = service(repository);
        service.reserve(request("transfer-001", "100.00"));

        assertThrows(IdempotencyConflictException.class,
                () -> service.reserve(request("transfer-001", "101.00")));
    }

    @Test
    void concurrentRequestsForOneKeyCreateOnlyOneTransferReservation() throws Exception {
        InMemoryIdempotencyRepository repository = new InMemoryIdempotencyRepository();
        TransferIdempotencyService service = service(repository);
        TransferRequest request = request("transfer-concurrent", "100.00");
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TransferIdempotencyReservation>> futures = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                return service.reserve(request);
            }));
        }

        ready.await();
        start.countDown();
        UUID transferId = null;
        for (Future<TransferIdempotencyReservation> future : futures) {
            UUID candidate = future.get().transferId().value();
            if (transferId == null) {
                transferId = candidate;
            }
            assertEquals(transferId, candidate);
        }
        executor.shutdown();
    }

    private static TransferIdempotencyService service(
            InMemoryIdempotencyRepository repository) {
        return new TransferIdempotencyService(
                repository,
                Clock.fixed(NOW, ZoneOffset.UTC),
                () -> new TransferId(UUID.fromString(
                        "10000000-0000-0000-0000-000000000001")));
    }

    private static TransferRequest request(String key, String value) {
        return new TransferRequest(
                CUSTOMER,
                new IdempotencyKey(key),
                SOURCE,
                INR,
                DESTINATION,
                INR,
                new TransferAmount(new BigDecimal(value), INR));
    }

    private static final class InMemoryIdempotencyRepository
            implements TransferIdempotencyRepository {
        private final Map<String, TransferIdempotencyReservation> reservations =
                new ConcurrentHashMap<>();

        @Override
        public synchronized ReservationOutcome reserve(
                TransferRequest request,
                TransferId transferId,
                Instant reservedAt) {
            String key = request.initiatedBy().value() + ":" + request.idempotencyKey().value();
            TransferIdempotencyReservation existing = reservations.get(key);
            if (existing != null) {
                return new ReservationOutcome(existing, ReservationDisposition.REPLAYED);
            }
            TransferRequestFingerprint fingerprint = request.fingerprint();
            TransferIdempotencyReservation reservation =
                    new TransferIdempotencyReservation(
                            request.initiatedBy(),
                            request.idempotencyKey(),
                            fingerprint,
                            transferId,
                            TransferStatus.INITIATED,
                            1,
                            reservedAt,
                            reservedAt);
            reservations.put(key, reservation);
            return new ReservationOutcome(reservation, ReservationDisposition.CREATED);
        }

        @Override
        public Optional<TransferIdempotencyReservation> find(
                CustomerId customerId,
                IdempotencyKey idempotencyKey) {
            return Optional.ofNullable(reservations.get(
                    customerId.value() + ":" + idempotencyKey.value()));
        }

        @Override
        public synchronized void updateStatus(
                TransferIdempotencyReservation expected,
                TransferStatus nextStatus,
                Instant updatedAt) {
            String key = expected.initiatingCustomer().value()
                    + ":" + expected.idempotencyKey().value();
            TransferIdempotencyReservation current = reservations.get(key);
            if (current == null || current.version() != expected.version()
                    || current.status() != expected.status()) {
                throw new IllegalStateException("Stale in-memory idempotency reservation");
            }
            reservations.put(key, new TransferIdempotencyReservation(
                    current.initiatingCustomer(),
                    current.idempotencyKey(),
                    current.fingerprint(),
                    current.transferId(),
                    nextStatus,
                    current.version() + 1,
                    current.createdAt(),
                    updatedAt));
        }
    }
}
