# Durable Transfer Idempotency Reservation

## Purpose

Prevent a retried transfer request from creating multiple transfer lifecycles. The reservation is scoped to the authenticated initiating customer and an opaque idempotency key.

## Implemented components

- `TransferIdempotencyService` coordinates reservation and payload comparison.
- `TransferIdempotencyRepository` defines the persistence contract.
- `JdbcTransferIdempotencyRepository` performs the insert and duplicate-key lookup.
- Liquibase creates `transfer_idempotency` with a unique `(initiating_customer_id, idempotency_key)` constraint.
- `transfer_idempotency` stores fingerprint, transfer ID, status, version and timestamps.

## Request flow

1. Validate the transfer request and compute its versioned SHA-256 fingerprint.
2. Insert a reservation using the customer and idempotency key.
3. If insert succeeds, return the new reservation.
4. If insert conflicts, load the existing reservation.
5. Compare fingerprints. Same payload returns the original transfer identity; different payload returns conflict.

The database constraint remains the concurrency authority. Application read/write behavior alone does not provide uniqueness.

## Transaction boundary

The current implementation reserves idempotency state. It does not yet coordinate balance authorization, ledger posting and transfer lifecycle updates in one database transaction.

External payment-provider side effects must remain outside the database transaction and use a durable workflow, outbox and reconciliation.

## Testing boundary

Unit tests cover creation, replay, payload conflict and concurrent service calls. JDBC integration tests cover replay and database uniqueness behavior using H2. PostgreSQL, lock contention and real PostgreSQL constraint behavior require Testcontainers or a dedicated PostgreSQL environment.
