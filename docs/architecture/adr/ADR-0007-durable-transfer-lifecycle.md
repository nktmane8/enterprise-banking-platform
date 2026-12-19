# ADR-0007: Durable Transfer Lifecycle Persistence

- **Status:** Accepted; initial JDBC implementation merged in PR #17, integrity hardening and PostgreSQL verification in progress
- **Date:** 2026-12-19
- **Scope:** Durable transfer lifecycle storage, immutable request identity and optimistic concurrency

## Context

The transfer aggregate validates lifecycle transitions in memory, but independent application instances require durable lifecycle state and protection against stale or fabricated snapshots. A repository must not return a transfer representation whose immutable request data differs from the row it updated.

## Decision

Persist transfer identity, immutable request fields, status, failure code, timestamps and a monotonic positive version in `transfer_lifecycle`.

A lifecycle update follows this sequence:

1. Load the current persisted record by transfer ID.
2. Require the persisted version and full snapshot to match the caller's expected record.
3. Validate that the next aggregate preserves transfer ID, request and creation time, has a nondecreasing update timestamp and represents an allowed state transition.
4. Apply a conditional update using `WHERE transfer_id = ? AND version = ?`.
5. Treat an update count other than one as an optimistic concurrency conflict.

Failure codes are bounded to 128 characters to match the persistence column.

PostgreSQL 16 Testcontainers tests verify Liquibase table creation, save/reload, lifecycle update, stale competing snapshots and immutable request/time rejection. H2 tests remain useful for focused repository tests but are not evidence of PostgreSQL semantics.

## Consequences and trade-offs

- The persisted row is checked before applying the state transition, preventing fabricated expected records from changing the returned aggregate without matching stored immutable data.
- Save and update return a reloaded persisted snapshot so database timestamp precision (for example, PostgreSQL microseconds) is reflected in the next expected version.
- Transfer request equivalence compares every command field and compares monetary values numerically, independent of BigDecimal scale; persistence normalization must not make a semantically identical instruction appear different.
- Save/update participate in Spring transactions; a surrounding application transaction can include them through REQUIRED propagation.
- The read-before-conditional-update sequence adds a database round trip. The version predicate remains the final race guard if another writer commits between the read and update.
- PostgreSQL READ COMMITTED is the intended baseline. Stronger isolation can surface serialization failures that require retrying the whole transaction.
- A stale or mismatched snapshot must be reloaded and reconciled; callers must not blindly retry a financial action.

## Explicit non-goals

This persistence slice does not:
- coordinate idempotency reservation, lifecycle update, balance authorization and ledger posting in one application transaction;
- prevent concurrent account overspending;
- implement a durable outbox/inbox;
- contact a payment provider or reconcile unknown outcomes;
- prove exactly-once processing or production readiness.

Those are separate application and operational milestones.
