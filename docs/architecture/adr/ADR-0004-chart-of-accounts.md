# ADR-0004: Chart-of-accounts domain model

- **Status:** Accepted for the initial domain slice
- **Date:** 2026-12-19
- **Scope:** Ledger account classification, normal balance and account lifecycle

## Context

Journal lines currently reference a stable ledger account ID, but the domain does not yet describe the chart-of-accounts entry behind that identity. Posting needs a clear classification and a lifecycle rule so closed accounts cannot receive new journal lines.

## Decision

Introduce an immutable `LedgerAccount` aggregate with:

- stable `LedgerAccountId`;
- normalized, bounded account code and display name;
- one category: ASSET, LIABILITY, EQUITY, INCOME or EXPENSE;
- derived normal balance;
- ACTIVE or CLOSED lifecycle state;
- opening and optional closing timestamps.

Normal balance is an accounting interpretation, not a restriction on which side may be posted:

| Category | Normal balance |
|---|---|
| Asset | Debit |
| Expense | Debit |
| Liability | Credit |
| Equity | Credit |
| Income | Credit |

A valid journal may debit or credit an account regardless of its normal balance. The normal balance determines how the account's net balance is interpreted and presented.

Closing an account returns a new immutable aggregate. A closed account rejects new postings. Historical journal lines remain valid and are not deleted or rewritten.

## Invariants implemented in the domain

1. Account ID, code, name, category and opening time are required.
2. Account code is stripped, uppercased with `Locale.ROOT`, and restricted to 1–32 ASCII letters, digits, dot, underscore or hyphen.
3. Account name is stripped, restricted to 1–120 UTF-16 code units, and rejects ISO control characters.
4. An active account has no closing timestamp.
5. A closed account has a closing timestamp not earlier than its opening timestamp.
6. Only an active account can be closed.
7. A closed account cannot accept new postings.

## Persistence and application responsibilities still pending

- Enforce account-code uniqueness in the appropriate legal-entity/ledger scope with a database constraint.
- Validate account status in the transactional posting application service; this aggregate alone does not protect a posting workflow.
- Define account hierarchy, control accounts, reconciliation attributes, effective dates and permitted currencies.
- Define balance projections and normal-balance calculation without treating a cache as the debit authorization source.
- Add PostgreSQL persistence and concurrency tests after the unit-test gate.

## Consequences

The model makes accounting classification explicit and gives posting workflows a reusable lifecycle guard. It does not yet implement a persisted chart of accounts, account hierarchy, journal persistence, balance calculation or transactional posting.
