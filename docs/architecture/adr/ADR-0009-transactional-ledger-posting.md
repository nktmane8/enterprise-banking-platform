# ADR-0009: Transactional, append-only ledger posting

- **Status:** Accepted for the initial persistence slice
- **Date:** 2026-12-19
- **Scope:** PostgreSQL/JDBC persistence for chart-of-accounts entries and balanced journal posting

## Context

The ledger domain can validate a balanced journal in memory, but it does not by itself protect persisted records from duplicate references, incomplete postings, duplicate reversals, invalid account state or direct edits. Those guarantees must survive process restarts and direct database access.

## Decision

- Persist ledger accounts, journal headers and journal lines through Spring JDBC and Liquibase.
- Create each journal as a draft, insert all lines, then transition it to posted in one database transaction.
- Use PostgreSQL constraints and triggers to require complete, balanced-per-currency postings, reject writes to posted journal data, and allow only an active-to-closed account transition.
- Enforce unique journal references, foreign-key account references and at most one reversal per original.
- Lock referenced ledger-account rows in a deterministic order before posting; validate active status again in the database.
- Treat reversals as new entries and require them to compensate the original lines.
- Keep H2 for fast repository tests and PostgreSQL 16 Testcontainers for database-specific invariants.

## Alternatives considered

- **Mutable balances as the accounting record:** rejected; they lose the immutable financial history and are not the ledger source of truth.
- **Application-only balance validation:** rejected; callers or another process can bypass it.
- **JPA for this slice:** deferred; explicit JDBC is used for visible transaction ordering and PostgreSQL-specific enforcement.
- **H2-only validation:** rejected for production database guarantees; H2 does not prove PostgreSQL trigger or deferred-constraint behaviour.

## Consequences and limitations

PostgreSQL triggers add migration and operational complexity. The H2 schema validates repository behaviour but cannot establish trigger guarantees. Account-row locks serialize relevant postings and closing operations; deterministic lock order reduces, but does not eliminate, database deadlocks. A deadlock must fail the transaction; automatic retry is not added here.

This slice does not authorize customer debits against available funds, coordinate transfer idempotency with ledger posting, publish an outbox event, derive account balance projections, or provide reconciliation. Those are follow-up capabilities. Journal reference uniqueness is global in this initial model; legal-entity scoping is not implemented.

## Verification

The implementation adds domain and H2 repository tests plus PostgreSQL 16 Testcontainers tests for database constraints, currency balancing, reversals and append-only behaviour. A test is considered passed only when the relevant test command or CI run actually completes successfully.
