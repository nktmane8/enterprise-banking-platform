# ADR-0003: Transfer lifecycle state machine

- **Status:** Accepted for the in-memory aggregate and JDBC persistence slice
- **Date:** 2026-12-19
- **Scope:** Legal state transitions for a transfer instruction

## Context

Payment operations are asynchronous and can have uncertain outcomes. A single boolean success flag cannot represent initiation, processing, pending, unknown, failure, success and reversal. In particular, a timeout must not be collapsed into failure.

## Decision

Represent lifecycle state explicitly with:

- INITIATED
- PROCESSING
- PENDING
- UNKNOWN
- SUCCEEDED
- FAILED
- REVERSED

Allowed transitions:

| Current | Allowed next states |
|---|---|
| INITIATED | PROCESSING, FAILED |
| PROCESSING | PENDING, UNKNOWN, SUCCEEDED, FAILED |
| PENDING | PROCESSING, UNKNOWN, SUCCEEDED, FAILED |
| UNKNOWN | PENDING, SUCCEEDED, FAILED |
| SUCCEEDED | REVERSED |
| FAILED | None |
| REVERSED | None |

All transitions require a non-decreasing timestamp. A FAILED transfer requires a nonblank failure code. Other states must not carry a failure code.

UNKNOWN is resolved only when authoritative provider status or reconciliation evidence establishes a final outcome. A transfer may be marked REVERSED only after its compensating ledger journal has been successfully posted; the aggregate method itself does not post accounting entries.

## Consequences and boundaries

The immutable Java aggregate enforces state transition rules in memory.

The durable JDBC slice now persists the full lifecycle and request fields in `transfer_lifecycle` with a positive version. Updates use `UPDATE ... WHERE transfer_id = ? AND version = ?`; a changed row count rejects stale writers as `OptimisticLockConflictException`. H2 integration tests verify persistence, resolution and stale-update rejection. PostgreSQL lock semantics and transaction coordination remain to be validated with Testcontainers.

The persistence/application layer must later enforce version-based concurrency (for example, optimistic locking or conditional updates) and transactional coordination with idempotency records and ledger posting. External payment-provider calls remain outside the local database transaction and require durable workflow state plus reconciliation.
