# Lesson 05 — Chart of Accounts and Double-Entry Ledger Posting

## Learning objectives

By the end of this lesson, you should be able to:

- explain why a bank needs a chart of accounts;
- classify accounts as assets, liabilities, equity, income or expenses;
- explain debit, credit and normal balance without confusing them;
- construct balanced journal entries for basic banking events;
- explain why posted journals are corrected with compensating entries;
- identify which controls belong in the domain, database and posting transaction.

## 1. What is a chart of accounts?

A chart of accounts (CoA) is the structured catalogue of financial accounts used by an institution to classify and report its financial position and activity. It is not the same as a customer's bank account.

Examples include:

| Ledger account | Category | Normal balance |
|---|---|---|
| Cash at central bank | Asset | Debit |
| Settlement receivable | Asset | Debit |
| Customer deposits payable | Liability | Credit |
| Share capital | Equity | Credit |
| Fee income | Income | Credit |
| Operating expense | Expense | Debit |

A customer deposit account is normally represented as a liability in the bank's books: the bank owes that amount to the customer. The customer's balance is not itself the bank's general-ledger asset.

## 2. Debit, credit and normal balance

Debit means the left side of a journal line; credit means the right side. Neither word inherently means increase or decrease. The account category determines the normal side:

- Assets and expenses normally increase with debits.
- Liabilities, equity and income normally increase with credits.

Normal balance is an interpretation rule, not a posting restriction. A liability can be debited to reduce it; an asset can be credited to reduce it.

## 3. Example — customer cash deposit

A customer deposits INR 1,000 in cash. From the bank's accounting perspective:

| Account | Debit | Credit |
|---|---:|---:|
| Cash at central bank (asset) | INR 1,000 | — |
| Customer deposits payable (liability) | — | INR 1,000 |

The journal balances because debit and credit totals are equal in INR. A deposit is not represented by changing a single mutable balance as the only financial record.

## 4. Example — fee charged to a customer

Assume a fee of INR 25 is charged and collected from a customer deposit:

| Account | Debit | Credit |
|---|---:|---:|
| Customer deposits payable (liability) | INR 25 | — |
| Fee income (income) | — | INR 25 |

The liability decreases with a debit; income increases with a credit.

## 5. Multi-currency journals

Do not add unlike currencies into one numeric total. Each currency must balance independently within the journal. A USD debit cannot be offset by a numerically equal EUR credit. Foreign-exchange transactions require explicit currency legs and suitable FX clearing/position accounts.

## 6. Posting and lifecycle controls

The learning implementation in this repository models:

- a stable ledger account identity;
- account code and name validation;
- account category and derived normal balance;
- ACTIVE and CLOSED lifecycle states;
- an immutable close transition;
- rejection of new postings to a closed account.

The posting application service must validate that every referenced ledger account exists and is active in the same transaction as journal persistence. A unit-level `assertPostingAllowed` call is not a substitute for database constraints or transaction boundaries.

## 7. Corrections and reversals

Never edit or delete a posted financial journal to correct history. Create a new compensating journal with opposite debit/credit sides and a reference to the original. The persistence layer must enforce at most one successful reversal per original journal when that is the business rule.

## 8. Production design checklist

- Scope account codes to the correct legal entity and ledger; enforce uniqueness in the database.
- Keep journal headers and lines in one transaction.
- Validate account status and currency rules before posting.
- Enforce idempotency and unique business references durably.
- Prevent updates/deletes to posted journals through controlled database permissions or constraints.
- Use a transactional outbox when publishing journal events.
- Reconcile balance projections against the journal and support deterministic rebuilds.
- Never use a cached balance as the authority for allowing a debit.
- Keep synthetic data in this learning platform; do not connect to live funds or customer records.

## 9. Implementation and tests

Code: `LedgerAccount`, `LedgerId` and `JdbcLedgerAccountRepository` under `banking-platform/src/main/java/com/enterprisebanking/ledger/`.

Liquibase migration `007-scope-ledger-accounts.yaml` evolves the existing `ledger_account` table instead of recreating it, preserving the foreign keys used by journal lines, bank accounts and reconciliation. It adds a ledger scope, backfills existing rows into one synthetic default ledger, replaces global account-code uniqueness with `(ledger_id, code)` uniqueness, and adds database guards that require ACTIVE inserts and permit only an immutable ACTIVE-to-CLOSED transition.

JUnit 5 tests cover domain invariants, scoped code uniqueness, persistence/reload, case normalization, stale-snapshot compare-and-set close, and database rejection of mutation/deletion. The PostgreSQL Testcontainers test validates the actual Liquibase migration and database trigger; the H2 JDBC test is a faster repository-focused check.

This is a chart-of-accounts persistence foundation, not a complete ledger posting service. `LedgerId` is currently an opaque scope identifier; a ledger/legal-entity registry, account hierarchy, posting service, balance projections and reconciliation orchestration remain separate work.

## 10. Senior interview follow-ups

1. Why is a customer deposit a liability for a bank?
2. Why is normal balance not the same as an allowed posting side?
3. How would you prevent a journal from referencing a closed account under concurrent posting?
4. How would you enforce account-code uniqueness across multiple legal entities?
5. How would you calculate a balance projection and reconcile it with the journal?
6. How would you guarantee a reversal cannot be posted twice?

### Suggested answers

1. A deposit is money the bank owes its customer under the account relationship, so the bank records a liability; the corresponding asset depends on where the funds are held or deployed.
2. Normal balance describes the side that increases an account category. A debit or credit can still be valid on either side when it decreases that account.
3. Lock or conditionally validate the account's ACTIVE state in the same transaction that writes journal lines. Closing must use the same concurrency boundary; a pre-transaction application check alone races.
4. Define the code's scope (for example legal entity plus ledger) and enforce a composite unique constraint in the database, alongside normalization and domain validation.
5. Build a currency-specific projection by aggregating immutable posted journal lines with the account's debit/credit convention. Reconcile it against a deterministic journal rebuild/control totals and investigate differences rather than silently overwriting the journal.
6. Give each reversal a stable idempotency key and enforce a database uniqueness rule for the original journal's successful reversal. Validate and post the compensating lines in the same transaction so concurrent attempts cannot both succeed.
