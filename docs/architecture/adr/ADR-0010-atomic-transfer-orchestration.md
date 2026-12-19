# ADR-0010: Atomic internal transfer orchestration

- Status: Proposed for review
- Date: 2026-12-19
- Scope: Same-currency internal account-to-account transfers in the learning-only application

## Context

Durable idempotency, transfer lifecycle persistence and append-only journal persistence must be coordinated with account balance projections. A read-then-write balance check without database serialization can allow concurrent transfers to overspend. An in-memory lock is insufficient when requests are served by multiple application instances.

## Decision

Execute an internal transfer in one PostgreSQL transaction:

1. Reserve the customer-scoped idempotency key using `INSERT ... ON CONFLICT DO NOTHING`.
2. Compare the stored request fingerprint. A matching replay returns the original persisted transfer without a second debit; a mismatched payload is a conflict.
3. Lock both bank-account rows and their linked ledger-account rows in ascending bank-account ID order using `SELECT ... FOR UPDATE`.
4. Verify source ownership, both account statuses, both ledger-account statuses, currencies and available funds from the locked source-account snapshot.
5. Persist INITIATED → PROCESSING transfer lifecycle.
6. Debit and credit account balance projections using version predicates while row locks are held. The debit also includes an `available_balance >= amount` predicate.
7. Construct and validate a balanced double-entry journal; persist its header and lines.
8. Persist the SUCCEEDED lifecycle and idempotency status.
9. Insert a `TransferSucceeded` outbox event.
10. Commit once. Any failure rolls back reservation, lifecycle, both balances, journal and outbox event.

Customer deposit accounts are represented by liability subledger ledger accounts. An internal same-currency transfer debits the source liability and credits the destination liability. The bank-account available balance is a transactionally maintained projection; journal entries remain the financial audit record and reconciliation must detect projection drift.

## Concurrency and safety

- Both bank-account rows and linked ledger-account rows are locked in deterministic account-ID order. This serializes competing transfers that share either account and avoids the classic opposite-direction lock-order inversion.
- The conditional debit update includes the expected version, ACTIVE status and sufficient-balance predicate as a final guard.
- The source balance is read only after the row lock is acquired. A second transaction waiting on the same row observes the committed updated row before authorizing its debit.
- The idempotency unique key is customer-scoped. Concurrent inserts with the same key serialize at the unique constraint; the winner creates the transfer and the loser reads the persisted reservation and returns a replay when the fingerprint matches.
- Idempotency reservation, lifecycle, balance projection, journal and outbox event share one transaction and PostgreSQL datasource.
- No network/provider call is made inside the database transaction.
- Cross-currency/FX, external rails, AML decisioning, fees, holds, overdrafts, limits, reversals and asynchronous settlement are outside this slice.

## Failure and recovery semantics

- A failure before commit rolls back all transfer-owned writes, including the idempotency reservation. The same command may be retried after the failure is resolved.
- If the client loses the connection while COMMIT is in flight, the caller cannot infer rollback from the timeout. It must retry using the same customer-scoped idempotency key and request fingerprint; the persisted reservation/lifecycle is the source of truth.
- A matching replay returns the original transfer result and must not debit, credit, post another journal or enqueue another outbox event.
- A reused key with a different request fingerprint is rejected as a conflict.
- The application must not issue a compensating journal merely because the client timed out. First resolve the transfer outcome through durable idempotency/lifecycle state.

## Operational privileges

The transfer runtime role needs narrowly scoped reads, balance-projection updates, transfer/idempotency lifecycle writes, journal inserts and outbox inserts. It must not own tables, alter schema, update/delete journal rows or truncate tables. Setup:
- `docs/operations/postgresql/ledger-runtime-role.sql` — create NOLOGIN roles before migrations.
- `docs/operations/postgresql/banking-app-runtime-grants.sql` — grant table/column privileges after migrations.

## Consequences and remaining work

- Successful internal transfer side effects commit atomically.
- The account balance projection is not independently authoritative; reconciliation against the append-only ledger is required.
- The outbox row is persisted atomically, but broker delivery remains at-least-once and is handled by the separate outbox/inbox decision.
- This is a learning implementation, not a production banking control. Production-grade operational monitoring, database failover behaviour, load testing, disaster recovery and formal reconciliation controls remain out of scope.

## Verification

The PostgreSQL 16 Testcontainers suite covers successful posting, sequential replay, fingerprint conflict, ownership rejection, frozen-account rejection, insufficient funds, concurrent debit protection and rollback when ledger persistence fails.

The extended suite adds:
- Concurrent requests with the same idempotency key: both callers receive the same transfer identity, exactly one is a replay, and only one debit, journal, lifecycle and outbox row exist.
- Opposite-direction transfers starting concurrently: both complete with the expected final projections, exercising deterministic account lock ordering.
- Existing concurrent debit test: two distinct transfers compete for the same source balance and no more than the available amount is committed.

No real customer data or funds are used. These tests require Docker/Testcontainers and must be distinguished from the fast unit-test suite.
