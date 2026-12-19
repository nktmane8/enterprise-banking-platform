# ADR-0014: Scoped chart-of-accounts persistence

- **Status:** Proposed for review
- **Date:** 2026-12-19
- **Scope:** Learning-only persistence foundation for ledger account identity and lifecycle

## Context

The existing `ledger_account` table is referenced by journal lines, bank accounts and reconciliation records. The earlier chart-of-accounts branch proposed creating a second table definition with different column names and a new primary key. That would conflict with the existing schema and break its foreign-key relationships.

Account codes also need a defined uniqueness boundary. A code may be reused in separate ledgers, but must be unique within one ledger.

## Decision

- Evolve the existing `ledger_account` table with Liquibase migration 007; do not drop/recreate it or rename its referenced primary key.
- Add a non-null `ledger_id` scope identifier.
- Backfill pre-existing rows to a documented synthetic default ledger identifier so the migration remains deterministic for existing learning databases.
- Replace global uniqueness on `code` with a composite unique constraint on `(ledger_id, code)`.
- Keep the existing `id` primary key and all foreign keys that reference it.
- Use immutable `LedgerAccount` values and `LedgerId` as an explicit scope value object.
- Persist and look up accounts through `JdbcLedgerAccountRepository`.
- Close an account with compare-and-set semantics using the complete expected snapshot; a stale snapshot raises `LedgerAccountConflictException`.
- Add PostgreSQL triggers that require accounts to be inserted ACTIVE, prevent deletion, and permit only the ACTIVE-to-CLOSED transition without changing account identity or descriptive fields.

## Consequences

### Positive

- Account codes are unique within their ledger scope rather than globally.
- Existing journal, bank-account and reconciliation foreign keys remain stable.
- Concurrent/stale close attempts cannot silently overwrite a changed account state.
- Database mutation guards protect the account lifecycle even when application conventions are bypassed.

### Trade-offs and limitations

- `LedgerId` is an opaque scope identifier in this slice; a ledger/legal-entity registry and its authorization model are not included.
- Existing rows are assigned to one synthetic default ledger during migration. A real multi-ledger migration would require an authoritative mapping and reconciliation plan.
- This work does not implement journal posting, account hierarchy, balance projection, reversal orchestration or production controls.
- H2 tests do not prove PostgreSQL DDL/trigger behaviour; PostgreSQL Testcontainers validation is required.

## Validation

- Domain JUnit 5 tests cover account invariants and lifecycle.
- JDBC tests cover scoped lookup and uniqueness.
- PostgreSQL Testcontainers tests apply the real Liquibase changelog and verify scoped uniqueness, compare-and-set closing and database mutation guards.

This ADR describes a learning platform design only. It does not authorize production deployment or live financial integration.