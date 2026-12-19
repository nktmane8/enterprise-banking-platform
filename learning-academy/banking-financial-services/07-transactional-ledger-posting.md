# BFS Lesson 07 — Transactional, Append-Only Ledger Posting

> **Track:** Banking and Financial Services (BFS), databases and persistence
> **Status:** Initial persistence slice; not a complete transfer or debit-authorization workflow
> **Example:** synthetic USD/INR journal entries only

## 1. What this concept is

A ledger is the bank's durable accounting history. A journal entry records a financial event as two or more debit/credit lines. Every currency represented in the entry must balance on its own. Once posted, the entry is part of the accounting record: do not edit or delete it. Correct it by posting a new, linked compensating entry.

The chart of accounts is the bank's catalogue of accounting destinations, such as cash, customer deposits payable, fee income and operating expense. It is not the same as a customer's bank account.

## 2. Why the business needs it

A mutable balance alone cannot show why the balance changed or provide an auditable history. A balanced, append-only journal makes each financial effect explainable and gives the bank a basis for reporting, reconciliation, dispute handling and rebuilding projections.

This lesson does **not** make a customer debit safe by itself. A future transfer workflow must coordinate authorization, idempotency, account concurrency, lifecycle state and ledger posting in a single well-defined transaction.

## 3. Who uses it

- **Product and banking teams** define the business event and the accounts that should be affected.
- **Backend developers** validate the journal and persist its complete lifecycle atomically.
- **Database engineers** enforce uniqueness, referential integrity and append-only rules.
- **Finance, risk and operations teams** reconcile recorded entries and investigate exceptions.
- **Engineering leads** own the cross-service transaction boundary, rollout, recovery and operational evidence.

## 4. How this implementation works

The application uses a domain check and a database backstop:

1. `JournalEntry.postedCopy()` creates a balanced posted copy without changing the caller's draft.
2. `JdbcJournalEntryRepository` opens one Spring transaction and locks all referenced ledger-account rows in sorted identity order.
3. It writes a DRAFT header and all journal lines, then performs the one allowed DRAFT → POSTED update.
4. PostgreSQL triggers verify at commit that the entry has both sides, at least two lines and equal debit/credit totals for every currency. Each line must reference an active account.
5. Database constraints reject duplicate references, missing account references, self-reversals and more than one reversal of an original. A reversal must mirror the original's account, amount, currency and opposite side.
6. PostgreSQL triggers reject later edits/deletions to posted entries and lines. Ledger accounts cannot be deleted or edited; their only allowed update is ACTIVE → CLOSED.

The account locks serialize posting against account closure. Locking account IDs in a consistent order reduces deadlock risk; it does not make deadlocks impossible.

## 5. Synthetic banking example

For a customer depositing USD 100 in cash:

| Ledger account | Side | Amount |
|---|---|---:|
| Cash at bank (asset) | Debit | USD 100 |
| Customer deposits payable (liability) | Credit | USD 100 |

If the journal also includes EUR, the EUR debit and credit totals must match independently. A numerically equal USD debit and EUR credit is not a balanced journal.

## 6. Java and database mapping

- Domain invariants: `banking-platform/src/main/java/com/enterprisebanking/ledger/domain/JournalEntry.java`
- Durable chart accounts: `JdbcLedgerAccountRepository`
- Atomic journal write/read: `JdbcJournalEntryRepository`
- Tables and constraints: Liquibase change `003-create-ledger-posting.yaml`
- Decision record: [ADR-0009 — Transactional, append-only ledger posting](../../docs/architecture/adr/ADR-0009-transactional-ledger-posting.md)

The repository currently has no HTTP API or frontend for this feature. The persistence methods are internal application building blocks.

## 7. Failures and recovery

- **Unbalanced or invalid journal:** reject before persistence; no header or lines should commit.
- **Missing or closed account:** reject the transaction. Reconcile account lifecycle and command data; do not bypass the account check.
- **Duplicate reference or reversal:** database uniqueness rejects it. Reload the existing financial record and resolve the business outcome; do not create a new reference blindly.
- **Database/commit failure:** treat the posting result as unknown until transaction outcome is established. Use a durable command identity and reconciliation when this slice is integrated into transfer orchestration.
- **Deadlock/lock timeout:** the database rolls back one transaction. This implementation does not automatically retry; a future caller needs idempotency and a bounded retry/reconciliation policy.
- **Correction required:** post a compensating journal; preserve the original.

## 8. Testing strategy and current boundary

Unit tests check balanced posting, rejected imbalance, draft immutability and safe reconstitution. H2 repository tests check transactional writes, reads, account closure, duplicate reversals and rollback on invalid account references. PostgreSQL Testcontainers tests target deferred balance checks, multi-currency balance, database append-only triggers and exact reversal constraints.

H2 cannot prove PostgreSQL trigger behaviour. Do not call the PostgreSQL guarantees verified until the Testcontainers suite runs successfully in Docker-enabled CI. No performance, security or production-operational validation is implied by these tests.

## 9. Trade-offs and exclusions

JDBC keeps transaction boundaries explicit and supports targeted PostgreSQL SQL rules, but requires careful migrations and database-specific tests. Triggers protect against bypassing the application, while increasing schema complexity. H2 is faster for repository feedback but is not a substitute for PostgreSQL.

Not implemented here: customer available-balance checks, concurrent overspending protection for transfers, durable transfer-to-ledger coordination, outbox/inbox delivery, balance projections, legal-entity code scoping, reconciliation jobs, monitoring or a production runbook.

## 10. Interview questions with model answers

### Question 1: How do you ensure that a journal is balanced and cannot be changed after posting?

**Developer answer:** I validate the draft in `JournalEntry` and persist its header and lines in one transaction. The database permits only a DRAFT → POSTED transition. A deferred PostgreSQL trigger checks the committed line set and sums debits and credits separately for each currency. Triggers reject later updates/deletes and reject adding lines to a posted entry. If any check fails, the transaction rolls back.

**Lead answer:** I put the invariant at both the domain and persistence boundaries: domain validation gives fast, clear feedback, while database enforcement protects against other callers and process bugs. The design includes migration compatibility and PostgreSQL integration tests because H2 cannot verify deferred triggers. Corrections use compensating entries, and we must reconcile a possibly unknown commit outcome before retrying.

### Question 2: How do you prevent a journal from posting to an account while another transaction closes it?

**Developer answer:** Posting locks every referenced ledger-account row with `SELECT ... FOR UPDATE`, in stable sorted order, and checks that each is ACTIVE. Account closure updates only an ACTIVE row. PostgreSQL's line-insert trigger checks and locks the account again, so the active-state check is enforced in the database too. One transaction wins; the other observes the changed state or is aborted.

**Lead answer:** I define the lifecycle rule and a shared lock order, then enforce it at the persistence layer rather than trusting a prior application read. I test the real PostgreSQL behaviour and monitor lock waits/deadlocks. A deterministic order reduces deadlocks but cannot eliminate them, so failures must roll back and be surfaced. This is account lifecycle protection, not protection against a customer overspending.

### Question 3: How would you prevent a transfer from overspending an account?

**Developer answer:** This ledger slice does not solve that. I would first define the authoritative available-funds rule and ensure transfer debits are serialized through a durable account-level mechanism in the same transaction as the journal posting. A cache or an in-memory balance is not authoritative. I would test two concurrent debits against the same starting funds and prove at most the affordable debit commits.

**Lead answer:** I would not approve the feature based on a domain check or cached balance. We need an explicit funds-authorization design, durable concurrency control, transaction coordination with the ledger and idempotent command identity. The acceptance gate is a multi-connection PostgreSQL test showing no overspend, plus rollback, contention, timeout and reconciliation evidence. That capability remains pending.

### Question 4: Why keep both application checks and database constraints?

**Developer answer:** The aggregate catches malformed or unbalanced commands before SQL. The database handles races and bypasses: unique references, foreign keys, reversal uniqueness, account status and immutable posted rows. I test the domain rules with unit tests and PostgreSQL-only triggers with Testcontainers.

**Lead answer:** They protect different failure boundaries. Domain checks make business behaviour understandable; database constraints are the final integrity barrier under concurrency and multiple writers. The cost is migration and database-specific test complexity, which we accept for financial records and manage with versioned Liquibase changes and PostgreSQL CI.

### Question 5: What would you say in a design review before calling this production-ready?

**Developer answer:** This is only an internal persistence slice. It has no transfer orchestration, customer-balance authorization, HTTP API, outbox, projection, reconciliation or operations. H2 tests do not establish PostgreSQL trigger behaviour; I need the PostgreSQL suite to pass before claiming those invariants.

**Lead answer:** I would report implemented, tested, deployable and operationally validated separately. Before production, we need end-to-end transfer-to-ledger atomicity, overspending protection, idempotency, reconciliation, observability, runbooks, security review, load/lock testing, backup recovery and a reviewed rollout plan. Until each has evidence and an owner, this is not production-ready.
