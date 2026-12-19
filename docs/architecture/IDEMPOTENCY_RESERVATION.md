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
2. Execute PostgreSQL `INSERT ... ON CONFLICT (initiating_customer_id, idempotency_key) DO NOTHING`.
3. If one row was inserted, return the newly created reservation.
4. If zero rows were inserted, load the existing reservation.
5. Compare fingerprints. Same payload returns the original transfer identity; different payload returns conflict.

The conflict path does not raise/catch a uniqueness exception. This keeps a caller's PostgreSQL transaction usable after an idempotent replay.

The database constraint remains the concurrency authority. Application read/write behavior alone does not provide uniqueness.

## Transaction boundary

The current implementation reserves idempotency state. It does not yet coordinate balance authorization, ledger posting and transfer lifecycle updates in one database transaction.

External payment-provider side effects must remain outside the database transaction and use a durable workflow, outbox and reconciliation.

**Decision record:** [ADR-0006 — PostgreSQL conflict-safe idempotency reservation](adr/ADR-0006-postgresql-idempotency-conflict-handling.md).

## Testing boundary

PostgreSQL 16 Testcontainers integration tests verify Liquibase schema creation, customer-scoped uniqueness, replay, payload conflict, transaction-safe replay and concurrent first submissions. H2 remains available for the lightweight application-context smoke test; it is not used as evidence of PostgreSQL constraint semantics.
