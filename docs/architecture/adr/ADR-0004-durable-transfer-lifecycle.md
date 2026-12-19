# ADR-0004: Durable Transfer Lifecycle Persistence

- **Status:** Accepted for the initial JDBC slice
- **Date:** 2026-12-19
- **Scope:** Transfer lifecycle storage and optimistic concurrency

## Context

The transfer aggregate validates state transitions in memory, but independent application instances require durable lifecycle state and protection against stale updates.

## Decision

Persist transfer lifecycle and request fields in `transfer_lifecycle`. Store one monotonic positive version and use a conditional update:

`UPDATE transfer_lifecycle SET status = ?, ... WHERE transfer_id = ? AND version = ?`

Only one stale/current writer may update a row from a given version. The repository returns `OptimisticLockConflictException` when the row count is zero.

## Consequences

This slice preserves lifecycle state and detects stale writers. It does not:

- coordinate transfer, idempotency and ledger writes in one transaction;
- authorize or reserve account balances;
- implement pessimistic locking or account debit fences;
- connect a provider timeout to reconciliation;
- prove PostgreSQL MVCC/lock behavior.

PostgreSQL/Testcontainers validation and transactional integration are follow-up work.
