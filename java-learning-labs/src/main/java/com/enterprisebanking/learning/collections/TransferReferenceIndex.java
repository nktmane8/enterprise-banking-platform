package com.enterprisebanking.learning.collections;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory learning example of an idempotency-key index.
 * This is not a durable or distributed idempotency store.
 */
public final class TransferReferenceIndex {

    private final ConcurrentMap<String, Registration> registrations = new ConcurrentHashMap<>();

    /**
     * @return true when this call created the registration; false when the
     * same key and payload fingerprint were already registered.
     * @throws IdempotencyConflictException when a key is reused for a different payload
     */
    public boolean register(String idempotencyKey, String payloadFingerprint, UUID transferId) {
        requireText(idempotencyKey, "idempotencyKey");
        requireText(payloadFingerprint, "payloadFingerprint");
        Objects.requireNonNull(transferId, "transferId must not be null");

        Registration candidate = new Registration(
                payloadFingerprint, transferId, Status.IN_PROGRESS);
        Registration existing = registrations.putIfAbsent(idempotencyKey, candidate);
        if (existing == null) {
            return true;
        }
        if (!existing.payloadFingerprint().equals(payloadFingerprint)) {
            throw new IdempotencyConflictException(
                    "Idempotency key is already associated with a different request fingerprint");
        }
        return false;
    }

    /**
     * Completes one key atomically. Repeated completion is idempotent.
     */
    public Registration complete(String idempotencyKey) {
        requireText(idempotencyKey, "idempotencyKey");
        return registrations.compute(idempotencyKey, (key, current) -> {
            if (current == null) {
                throw new IllegalArgumentException("Unknown idempotency key");
            }
            return current.withStatus(Status.COMPLETED);
        });
    }

    public Optional<Registration> find(String idempotencyKey) {
        requireText(idempotencyKey, "idempotencyKey");
        return Optional.ofNullable(registrations.get(idempotencyKey));
    }

    /**
     * Returns an unmodifiable, weakly consistent point-in-time copy of the
     * entries observed during the ConcurrentHashMap traversal. It is not a
     * globally atomic snapshot while writers are active.
     */
    public Map<String, Registration> snapshot() {
        return Map.copyOf(registrations);
    }

    public int size() {
        return registrations.size();
    }

    private static void requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    public enum Status {
        IN_PROGRESS,
        COMPLETED
    }

    public record Registration(
            String payloadFingerprint,
            UUID transferId,
            Status status) {

        public Registration {
            requireText(payloadFingerprint, "payloadFingerprint");
            Objects.requireNonNull(transferId, "transferId must not be null");
            Objects.requireNonNull(status, "status must not be null");
        }

        private Registration withStatus(Status nextStatus) {
            return new Registration(payloadFingerprint, transferId, nextStatus);
        }
    }
}
