# ADR-0010: Atomic internal transfer orchestration

- Status: Proposed for review
- Date: 2026-12-19
- Scope: Same-currency internal account-to-account transfers

## Context

Durable idempotency, transfer lifecycle persistence and append-only journal persistence existed independently. They were not yet coordinated by one transaction. Account lifecycle state alone is insufficient to authorize a debit, and an in-memory balance is not a concurrency guarantee.

## Decision

Execute an internal transfer in one PostgreSQL transaction:

1. Reserve the customer-scoped idempotency key using `INSERT ... ON CONFLICT DO NOTHING`.
2. Compare the stored request fingerprint. A matching replay returns the original persisted transfer without a second debit; a mismatched payload is a conflict.
3. Lock both bank-account rows and their linked ledger-account rows in ascending bank-account ID order using `SELECT ... FOR UPDATE`.
4. Verify source ownership, both account statuses, both ledger-account statuses, currencies and available funds.
5. Persist INITIATED → PROCESSING transfer lifecycle.
6. Debit and credit account balance projections using version predicates while row locks are held.
7. Construct and validate a balanced double-entry journal; persist its header and lines.
8. Persist the SUCCEEDED lifecycle and idempotency status.
9. Insert a `TransferSucceeded` outbox event.
10. Commit once. Any failure rolls back reservation, lifecycle, both balances, journal and outbox event.

Customer deposit accounts are represented by liability subledger ledger accounts. An internal same-currency transfer debits the source liability and credits the destination liability. The bank-account available balance is a transactionally maintained projection; journal entries remain the financial audit record and reconciliation must detect projection drift.

## Concurrency and safety

- Both account rows are locked in deterministic order to serialize competing transfers and reduce deadlock risk when two transfers use the same pair in opposite directions.
- The conditional debit update includes the expected version, ACTIVE status and sufficient-balance predicate as a final guard.
- Account and linked ledger-account rows are locked together so freeze/close operations cannot race authorization.
- Idempotency reservation, lifecycle, balance projection, journal and outbox event share one transaction and PostgreSQL datasource.
- No network/provider call is made inside the database transaction.
- Cross-currency/FX, external rails, AML decisioning, fees, holds, overdrafts, limits, reversals and asynchronous settlement are outside this slice.

## Operational privileges

The transfer runtime role needs narrowly scoped reads, balance-projection updates, transfer/idempotency lifecycle writes, journal inserts and outbox inserts. It must not own tables, alter schema, update/delete journal rows or truncate tables. Setup:
- `docs/operations/postgresql/ledger-runtime-role.sql` — create NOLOGIN roles before migrations.
- `docs/operations/postgresql/banking-app-runtime-grants.sql` — grant table/column privileges after migrations.

## Consequences and remaining work

- Successful internal transfer side effects commit atomically.
- Failed account authorization and insufficient-funds commands roll back the reservation; invalid commands can be evaluated again after business state changes.
- Account balance projection is not independently authoritative; reconciliation is required and is not implemented here.
- The outbox row is persisted atomically, but polling/lease/retry/publish delivery is a subsequent slice.
- Durable inbox deduplication and reconciliation are not implemented here.
- Chart-of-accounts maintenance and account opening/closure require a separate authorization boundary.
- Existing journal rows must be mapped to ledger-account master data before deploying the new foreign key in any environment containing prior postings.

## Verification

PostgreSQL 16 Testcontainers tests cover successful posting, replay, fingerprint conflict, ownership rejection, frozen account rejection, insufficient funds, concurrent debit protection and transaction rollback when ledger persistence fails. No real customer data or funds are used.
