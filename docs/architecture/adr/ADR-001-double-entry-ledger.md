# ADR-001: Double-entry ledger as the financial source of truth

- Status: Accepted for the educational platform
- Date: 2026-12-19
- Scope: Ledger domain model and future persistence design

## Context

Account lifecycle and money value objects exist, but the platform must not treat a mutable account balance as the authoritative record of money movement. Transfers, fees, refunds, rewards and reversals require an auditable financial history.

## Decision

Use an append-only double-entry journal:
- A journal entry contains immutable journal lines.
- Every line identifies a ledger account, a debit/credit side and a positive exact amount.
- Every posted journal must balance independently for each currency.
- A posted journal is immutable.
- Corrections are new compensating journal entries; never edit or delete posted history.
- A reversal references the original journal entry.
- The ledger is the source of truth. Account balances are derived from posted lines or maintained as rebuildable, reconciled projections.

The initial Java domain aggregate validates journal balance and creates a compensating reversal. Durable uniqueness, concurrency control and append-only enforcement belong to the persistence/application boundary and are not claimed by the in-memory model.

## Multi-currency rule

Each currency must balance independently inside a journal. An FX transaction therefore needs explicit currency-specific debit/credit legs and FX clearing or position accounts. A USD debit must never be offset by a numerically equal EUR credit.

## Alternatives considered

1. Mutable balance column as the source of truth — rejected because it loses the complete accounting trail and complicates audit/reconstruction.
2. Event sourcing for every account operation — deferred; a ledger journal provides the required immutable financial history without imposing event-sourcing complexity on every bounded context.
3. Cross-currency net balancing — rejected because unlike currencies cannot be added or compared as a single numeric total.

## Persistence requirements before integration testing

- Persist journal header and lines in one database transaction.
- Enforce unique journal reference and idempotency key with database constraints.
- Prevent updates/deletes to posted journal rows through database permissions, constraints/triggers or a tightly controlled write path.
- Serialize conflicting postings when required; use database locking/constraints, not Redis as the correctness authority.
- Enforce one successful reversal per original entry using a durable uniqueness rule.
- Keep the journal and outbox record atomic when publishing ledger events.
- Define account normal-balance rules and balance projection semantics separately from journal balancing.
- Reconcile projections against the journal and provide deterministic rebuild procedures.

## Consequences and trade-offs

- Strong auditability and deterministic reconstruction.
- More rows and more complex queries than a mutable balance-only design.
- Balance reads may use a projection for speed, but stale projections must not authorize debits.
- Reversals increase ledger volume but preserve the original audit trail.
- The aggregate validates local invariants; database transactions and constraints enforce cross-request concurrency and uniqueness.

## Verification

Unit tests cover balanced/unbalanced journals, per-currency balancing, precision, invalid sides, immutable lines, posting state and compensating reversals. PostgreSQL integration tests are deliberately deferred until the unit-test gate is satisfied.
