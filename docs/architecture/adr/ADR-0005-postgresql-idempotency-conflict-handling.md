# ADR-0005: PostgreSQL conflict-safe idempotency reservation

- **Status:** Accepted for the durable reservation adapter
- **Date:** 2026-12-19
- **Scope:** Atomic insertion/replay behaviour for the transfer idempotency key

## Context

The reservation table has a unique constraint on `(initiating_customer_id, idempotency_key)`. A plain INSERT followed by catching Spring's `DuplicateKeyException` is unsafe when the caller already owns a PostgreSQL transaction: PostgreSQL marks that transaction as failed after a constraint violation, so a subsequent SELECT in the same transaction fails with SQLSTATE 25P02.

The reservation operation must work both as a standalone JDBC call and when composed into a future transaction that coordinates transfer state and ledger posting.

## Decision

Use PostgreSQL's targeted conflict clause:

```sql
INSERT INTO transfer_idempotency (...)
VALUES (...)
ON CONFLICT (initiating_customer_id, idempotency_key) DO NOTHING
```

Interpret the affected-row count:
- **1 row:** this invocation created the reservation.
- **0 rows:** the customer-scoped key already exists; load the existing reservation and let the application service compare the request fingerprint.

The unique constraint remains the concurrency authority. The conflict path does not raise a uniqueness exception and therefore does not poison the caller's transaction.

## Transaction and isolation considerations

- The expected application isolation is PostgreSQL READ COMMITTED for the reservation lookup flow.
- A unique-key conflict waits for an in-flight competing insert to commit or roll back; after a committed conflict, the subsequent SELECT reads the winning row.
- If a future workflow uses REPEATABLE READ or SERIALIZABLE and PostgreSQL reports a serialization failure, retry the entire transaction using a bounded, idempotent retry policy. Do not retry only the SQL statement after a transaction-level serialization error.
- Reservation, local transfer state and ledger journal posting must share one database transaction when they are in the same database.
- Remote provider effects remain outside the DB transaction and require outbox/workflow state plus reconciliation.

## Verification

PR #16 adds PostgreSQL 16 Testcontainers tests for:
- Liquibase schema and customer-scoped unique constraint;
- same-key/same-payload replay;
- same-key/different-payload conflict;
- customer scoping;
- duplicate replay inside an existing transaction;
- concurrent first submissions converging on one transfer identity.

These tests validate the PostgreSQL behaviour; H2 tests alone are not evidence of PostgreSQL transaction semantics.

## Consequences and limits

The change makes the reservation insert/replay path transaction-safe for the selected PostgreSQL isolation model. It does not implement the complete transfer workflow, balance authorization, concurrent debit protection, ledger posting, transfer lifecycle persistence, outbox delivery or external provider reconciliation.
