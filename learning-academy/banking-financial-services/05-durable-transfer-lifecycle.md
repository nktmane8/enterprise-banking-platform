# BFS 05 — Durable Transfer Lifecycle Persistence

## 1. Concept

A transfer lifecycle is persisted so independent application instances resume from the same status and stale workers cannot overwrite it.

## 2. Banking need

Provider outages, timeouts and process restarts require durable evidence of whether a transfer is processing, unknown, successful or failed.

## 3. Implementation mapping

- `transfer_lifecycle` stores transfer identity, request fields, status, failure code, timestamps and optimistic version.
- The aggregate validates legal state transitions.
- JDBC updates use `WHERE transfer_id = ? AND version = ?`.
- A stale update throws `OptimisticLockConflictException`.

## 4. Failure and recovery

On a stale update, reload the authoritative record, inspect status and reconcile before any retry or compensation. Never interpret a provider timeout as failure.

## 5. Testing

Cover save/load, state transitions, failure codes, UNKNOWN resolution, stale versions and migration execution.

## 6. Production boundary

H2 tests do not prove PostgreSQL MVCC or lock behavior. PostgreSQL/Testcontainers and a single transaction coordinating idempotency, lifecycle and ledger posting remain required.
