# ADR-0009: Transactional, append-only ledger posting

- **Status:** Proposed for review
- **Date:** 2026-12-19
- **Scope:** Learning-only PostgreSQL/JDBC persistence for balanced, single-ledger journal entries

## Context

The Java domain can validate a balanced journal, but application-only validation does not protect persisted records from direct SQL, alternate writers, incomplete commits, late line insertion, duplicate reversals or account lifecycle races. The existing journal schema is already referenced by the transfer and reconciliation learning modules, so the implementation must evolve it rather than recreate it.

## Decision

- Keep the existing journal_entry and journal_line primary keys, references and foreign keys.
- Persist a journal header as DRAFT, insert all lines and transition to POSTED in one Spring transaction.
- Lock unique ledger-account IDs in deterministic order with SELECT ... FOR SHARE before posting; independently verify ACTIVE status at the database boundary.
- Use Liquibase migration 008 to permit only DRAFT and POSTED states and enforce the DRAFT-to-POSTED transition.
- Use deferred PostgreSQL constraint triggers to verify at commit: at least two lines, one ledger scope per journal and balanced totals for each currency.
- Prevent line inserts after posting and reject all updates/deletes of posted journal headers and lines.
- Require a reversal to reference an earlier posted non-reversal entry and exactly compensate its account, side, amount and currency lines. Keep unique reversal-of enforcement.
- Keep H2 for fast tests and PostgreSQL 16 Testcontainers for deferred trigger, locking and migration behaviour.

## Alternatives considered

- **Application-only balance validation:** rejected because another writer can bypass the Java aggregate.
- **Insert header directly as POSTED and add lines afterward:** rejected because it leaves no enforceable database state for line insertion and makes late lines difficult to prevent.
- **Immediate row-level balance trigger:** rejected because a valid journal is assembled over multiple line inserts; intermediate states are intentionally incomplete.
- **H2-only validation:** rejected because H2 does not prove PostgreSQL deferred trigger or row-lock semantics.
- **Recreate the journal schema:** rejected because existing foreign keys and application modules depend on the current tables.

## Consequences and limitations

The DRAFT state exists only inside the posting transaction. Deferred triggers reject any transaction that attempts to commit a DRAFT header, empty journal, unbalanced currency or cross-ledger lines. PostgreSQL-specific triggers increase migration complexity and require real PostgreSQL integration tests.

Stable lock ordering reduces deadlocks but cannot eliminate them. A deadlock or lock timeout rolls back the transaction; bounded retries must be implemented by an idempotent command boundary, not inside this repository.

This is a persistence foundation only. It does not implement customer available-balance authorization, transfer idempotency, cross-ledger/intercompany accounting, balance projections, outbox delivery, reconciliation case management or production operations. It does not authorize live financial activity or deployment.

## Verification

The exact-head PostgreSQL Testcontainers suite must prove deferred commit checks, multi-currency balance, one-ledger-per-journal, no late line insertion, account status locking, rollback, append-only behaviour and reversal matching. A passing H2 test is not evidence for PostgreSQL trigger behaviour.
