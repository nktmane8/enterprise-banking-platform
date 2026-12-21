# BFS Lesson 11A — Transactional, Append-Only Ledger Posting

> **Track:** Banking and Financial Services (BFS)
> **Status:** Persistence slice under review; not a complete transfer or debit-authorization workflow
> **Data:** Synthetic journal entries and ledger accounts only

## 1. Business concept

A journal entry records a financial event as debit and credit lines against a chart of accounts. A valid entry has at least two lines, and debit and credit totals must balance **independently for every currency**. USD 100 debit plus EUR 100 credit is not balanced.

The chart of accounts is the bank's accounting catalogue (cash, customer deposits payable, fee income, etc.). It is not the same as a customer's bank account or its available-balance projection.

A posted journal is immutable. Correct an error by creating a linked compensating reversal; never edit or delete the original.

## 2. Production context

A mutable account balance answers "what is the current projection?" but not "why did it change?" The append-only journal provides an auditable accounting history and supports reconciliation, reporting, dispute investigation and projection rebuilding.

This persistence slice does not authorize customer debits or prevent transfer overspending by itself. A complete transfer workflow must coordinate customer authorization, idempotency, account concurrency, transfer lifecycle, journal posting and outbox creation in one transaction.

## 3. Internal flow

JdbcJournalEntryRepository.savePosted performs one Spring-managed PostgreSQL transaction:

1. Validate that the supplied domain entry is already POSTED and has at least two lines.
2. Collect unique ledger account IDs, sort them by UUID string and acquire SELECT ... FOR SHARE locks in deterministic order.
3. Confirm every referenced account exists and is ACTIVE.
4. Insert the journal header as DRAFT.
5. Insert all journal lines.
6. Transition the header from DRAFT to POSTED.
7. Commit. Deferred PostgreSQL constraint triggers validate the complete final journal state before commit.

The database backstop enforces:
- only DRAFT headers may be inserted;
- the only header update is an immutable DRAFT → POSTED transition;
- lines may be inserted only while their header is DRAFT;
- a committed journal has at least two lines;
- every currency balances independently;
- all lines belong to one ledger scope;
- reversal lines exactly mirror the original accounts, amounts and currencies with opposite sides;
- a reversal references an earlier posted original, and an original can be reversed only once;
- posted headers and lines cannot be updated or deleted.

The account lock and existing account-status trigger prevent a journal from being posted against an account while another transaction closes it. Deterministic lock order reduces deadlock risk; it does not eliminate deadlocks.

## 4. Synthetic example

For a synthetic USD 100 cash deposit:

| Account | Side | Amount |
|---|---|---:|
| Cash at bank (asset) | Debit | USD 100.00 |
| Customer deposits payable (liability) | Credit | USD 100.00 |

If the same journal contains an EUR fee component, the EUR debit and credit must balance separately. Never net unlike currencies.

## 5. Java and database mapping

- Domain rules: banking-platform/src/main/java/com/enterprisebanking/ledger/domain/JournalEntry.java
- Persistence: banking-platform/src/main/java/com/enterprisebanking/ledger/persistence/JdbcJournalEntryRepository.java
- Chart of accounts: JdbcLedgerAccountRepository and LedgerId
- Database invariants: Liquibase migration 008-deferred-journal-posting-invariants.yaml
- Decision record: ADR-0009 — Transactional, append-only ledger posting

The repository currently has no HTTP API or frontend for this feature. The persistence methods are internal application building blocks.

## 6. Failure scenarios and recovery

| Failure | Expected result | Recovery |
|---|---|---|
| Domain journal is unbalanced | JournalEntry.post() rejects before SQL | Correct the command; do not weaken validation |
| Direct SQL attempts an unbalanced journal | Deferred trigger rejects commit | Entire transaction rolls back |
| Header is committed without lines | Deferred trigger rejects commit | No partial journal is visible |
| Account is missing or CLOSED | FK/account-status guard rejects posting | Resolve account lifecycle; do not bypass the guard |
| Two postings lock accounts in different input order | Repository sorts lock order to reduce deadlocks | Let database abort a deadlock victim; retry only through an idempotent command boundary |
| Duplicate reference or second reversal | Unique constraint rejects transaction | Load the existing record and resolve the business outcome |
| Reversal does not compensate original lines | Deferred trigger rejects commit | Build a correct compensating entry; preserve original |
| Commit acknowledgement is lost | Caller may not know whether commit succeeded | Query by durable journal reference before retrying |

## 7. Test strategy

- Domain JUnit tests: at least two lines, both sides, per-currency totals, immutable lines and reversal rules.
- PostgreSQL Testcontainers: DRAFT-to-POSTED transition, header/line atomicity, deferred balance validation, no empty journals, independent multi-currency balancing, one-ledger-per-entry, active account enforcement, exact reversal matching and append-only behaviour.
- Failure test: force a line insert or deferred trigger to fail and prove the header and every line roll back.
- H2 is useful for fast repository checks but does not prove PostgreSQL deferred constraint triggers or row-lock behaviour.

Do not claim the database guarantees are verified until the PostgreSQL Testcontainers job passes on the exact PR head.

## 8. Trade-offs and limitations

- Domain validation provides fast feedback; deferred database triggers protect the invariant when another process or direct SQL bypasses the Java model.
- The DRAFT-to-POSTED lifecycle adds a short-lived internal state, but the deferred commit check prevents DRAFT records from becoming durable.
- PostgreSQL triggers are database-specific and increase migration complexity; the exact database engine must be tested.
- Row locks serialize posting against account closure. Deterministic ordering reduces deadlocks but may still increase contention on heavily used control accounts.
- Journal reference uniqueness is global in this learning slice. The ledger scope is inferred from the lines and all lines must belong to one ledger; a ledger/legal-entity registry and cross-ledger accounting are not included.
- No available-balance authorization, transfer idempotency integration, balance projection, reconciliation workflow, operator replay API, performance benchmark or production deployment is included.

## 9. Senior interview questions with model answers

### Q1. How do you guarantee a journal is balanced even if another process writes directly to the database?

**Developer answer:** The domain validates the journal before persistence. The repository inserts a DRAFT header and all lines in one transaction, then transitions it to POSTED. A deferred PostgreSQL constraint trigger evaluates the final committed line set and verifies at least two lines, one ledger scope and equal debit/credit totals per currency. If any check fails, commit fails and the entire transaction rolls back.

**Lead answer:** I enforce the accounting invariant at both the domain and storage boundaries. Domain checks give fast feedback; deferred database checks protect against alternate writers, bugs and race conditions. I require PostgreSQL Testcontainers coverage because H2 cannot validate deferred triggers. The rollout gate includes migration review, rollback planning and exact-head CI evidence.

### Q2. Why use DRAFT → POSTED rather than inserting a POSTED header and adding lines afterward?

**Developer answer:** A DRAFT header provides a database-visible state in which lines may be inserted. The database permits only one immutable DRAFT-to-POSTED transition and blocks line inserts once the header is posted. Deferred checks validate the complete entry at commit, so neither an empty header nor an incomplete journal can become durable.

**Lead answer:** The state transition makes the persistence protocol enforceable instead of relying on repository convention. It narrows the allowed write path and gives us a clear atomic boundary. The trade-off is extra trigger logic and PostgreSQL-specific integration tests, which are justified for financial records.

### Q3. How do you avoid posting to an account that is being closed concurrently?

**Developer answer:** The repository locks unique account IDs in sorted order with SELECT ... FOR SHARE and verifies ACTIVE status before inserting the header. The database line-insert trigger also checks account status while locking the row. Closing needs a conflicting row lock, so posting and closure serialize.

**Lead answer:** I define one lock order for all posting paths and enforce the lifecycle rule in both the application and database. I still plan for deadlocks and lock timeouts: the database rolls back one transaction, and any retry must be bounded and protected by a durable idempotency identity. The lock does not prevent customer overspending; that is a separate authorization/concurrency design.

### Q4. How should reversals work?

**Developer answer:** A reversal is a new journal entry with each original line's account, amount and currency preserved and the debit/credit side inverted. The original is referenced through reversal_of; a unique constraint allows at most one reversal. A deferred trigger compares the complete line sets and rejects a reversal that does not exactly compensate the original.

**Lead answer:** We preserve history and make correction explicit. The business process must authorize and audit the reversal; database rules guarantee structural compensation but do not decide whether a reversal is commercially or legally approved.

### Q5. What is still missing before this can support a complete transfer workflow?

**Developer answer:** This slice does not authorize available funds, serialize competing customer debits, integrate transfer idempotency, create the outbox event or maintain balance projections. Those must be coordinated in a single transaction or through explicitly designed distributed consistency boundaries.

**Lead answer:** I would not call this production-ready. We still need end-to-end transfer-to-ledger atomicity, no-overspend concurrency tests, unknown-outcome recovery, reconciliation, observability, security review, load/lock testing, backup recovery and operational ownership. Each claim needs its own evidence and acceptance criteria.
