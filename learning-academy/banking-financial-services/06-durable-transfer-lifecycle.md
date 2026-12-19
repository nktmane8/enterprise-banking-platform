# BFS 06 — Durable Transfer Lifecycle Persistence

## 1. Concept

A transfer lifecycle is persisted so independent application instances resume from the same status and stale workers cannot overwrite it.

## 2. Banking need

Provider outages, timeouts and process restarts require durable evidence of whether a transfer is processing, unknown, successful or failed.

## 3. Implementation mapping

- `transfer_lifecycle` stores transfer identity, request fields, status, failure code, timestamps and optimistic version.
- The aggregate validates legal state transitions.
- The repository reloads the current persisted snapshot and compares it with the expected version and immutable fields.
- The next aggregate must preserve transfer ID, request and creation time, and must follow a legal transition with monotonic timestamps.
- JDBC updates use `WHERE transfer_id = ? AND version = ?` as the final concurrency guard.
- A stale or fabricated snapshot throws `OptimisticLockConflictException`; an invalid successor is rejected before mutation.
- Save/update return the reloaded persisted snapshot, avoiding timestamp precision mismatches between Java `Instant` values and database timestamp storage.
- Transfer request equivalence compares all command fields and uses numeric BigDecimal equality so `100.0` and `100.00` remain the same monetary instruction after database normalization.
- Failure codes are limited to 128 characters to match the database schema.

## 4. Failure and recovery

On a stale update, reload the authoritative record, inspect status and reconcile before any retry or compensation. Never interpret a provider timeout as failure.

## 5. Testing

Cover save/load, state transitions, failure codes, UNKNOWN resolution, stale/fabricated snapshots, immutable request and creation-time changes, and migration execution.

The H2 repository tests cover focused validation. PostgreSQL 16 Testcontainers tests verify Liquibase schema creation, save/reload, lifecycle updates, optimistic stale-write conflicts and immutable-field rejection. A successful unit-test run alone is not proof of PostgreSQL semantics.

## 6. Production boundary

PostgreSQL/Testcontainers coverage validates the current repository and optimistic-version behavior. It does not yet prove account-level debit concurrency, nor does it coordinate idempotency, lifecycle and ledger posting in a single application transaction. The repository performs a persisted-snapshot read before its version-guarded update; this adds one round trip, while the conditional update remains the race guard.

Architecture decision: [ADR-0007 — Durable Transfer Lifecycle Persistence](../../docs/architecture/adr/ADR-0007-durable-transfer-lifecycle.md).
