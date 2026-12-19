# Lesson 07 — Durable Append-only Ledger Persistence

## Learning objectives

- Persist a posted journal header and its lines atomically.
- Enforce journal-reference and reversal uniqueness in PostgreSQL.
- Explain why application-only immutability is insufficient.
- Distinguish domain validation from database integrity guarantees.
- Identify remaining controls before ledger posting is production-ready.

## 1. Domain validation versus durable guarantees

The JournalEntry aggregate validates debit/credit equality independently for each currency and creates compensating reversals. These are in-memory guarantees: they do not prevent two application instances from persisting the same reference or reversing the same original journal concurrently. The database must enforce cross-request invariants.

## 2. Persistence model

- journal_entry stores identity, unique business reference, description, POSTED status, creation time and optional original-journal reference.
- journal_line stores ordered lines with ledger-account identity, debit/credit side, positive amount and ISO currency code.

The header and all lines are inserted in one transaction. A line-insert failure rolls back the header. A unique reference constraint prevents duplicate business references. A unique index on reversal_of permits at most one reversal for an original entry.

## 3. Append-only enforcement

Java visibility and repository conventions cannot protect rows from another SQL client or an accidental update path. PostgreSQL triggers reject UPDATE and DELETE operations on journal headers and lines.

Row-level triggers do not block TRUNCATE. The runtime database role must therefore be separate from the Liquibase migration owner and must not own the tables or have TRUNCATE, ALTER, trigger-management or schema-owner privileges. Privileged database administrators remain part of the trust boundary and require audited access.

## 4. Posting path

1. Construct a draft journal with immutable lines.
2. Call JournalEntry.post() to validate minimum line count and per-currency debit/credit equality.
3. Pass only the POSTED aggregate to JdbcJournalEntryRepository.
4. Insert the header.
5. Batch-insert the ordered lines.
6. Commit both together; on any database error, roll back the complete transaction.

Duplicate reference and duplicate reversal violations are translated to a domain-specific conflict exception. A retry must not generate a second journal with a different reference to bypass the conflict.

## 5. Production gaps

- Chart-of-accounts records are not yet persisted, so ledger-account foreign keys and account-status checks are pending.
- The database does not independently verify per-currency journal balance; the validated aggregate is the posting boundary.
- Account balance authorization and concurrent debit protection are not implemented.
- Idempotent posting command reservations and a transactional outbox are pending.
- Reconciliation, balance projections, audit export and disaster recovery are pending.
- Legal-entity/tenant scoping of references must be designed before multi-entity deployment.

## 6. Senior interview questions

1. Why use both an immutable Java aggregate and PostgreSQL append-only triggers?
2. How does a unique index prevent two concurrent reversal requests from both succeeding?
3. What happens if the header insert succeeds but one line insert fails?
4. Why is a posted-journal balance check not equivalent to a database constraint?
5. How would you evolve this schema for multiple legal entities and ledgers?
6. How would you atomically publish a JournalPosted event without dual-write risk?
