# Lesson 08 — Atomic Internal Transfer Orchestration

## Learning objectives

- Coordinate idempotency, account authorization, balances, lifecycle and ledger posting in one transaction.
- Prevent concurrent overspending with deterministic row locking and conditional updates.
- Explain why a balance projection must be reconciled to the ledger.
- Use a transactional outbox to avoid a database/broker dual write.

## 1. Transaction boundary

An internal same-currency transfer is one local database transaction. It reserves the idempotency key, locks both accounts, authorizes the debit, persists lifecycle state, updates balance projections, posts the journal, updates the idempotency result and inserts an outbox event. A failure at any stage rolls back every earlier write.

Do not call Kafka, RabbitMQ, a payment provider or another network service while holding account locks. The outbox is the durable boundary for asynchronous publication.

## 2. Idempotency and replay

The key is scoped by initiating customer. PostgreSQL's unique constraint arbitrates concurrent submissions. A matching fingerprint returns the original transfer identity and persisted lifecycle; a different fingerprint is rejected. The replay path must not lock/debit accounts or create another journal/outbox event.

The reservation and transfer effects commit together. If account authorization or funds validation fails, this initial workflow rolls back the reservation as well; a later retry can be evaluated against changed account state.

## 3. Account authorization and concurrency

The source account must belong to the initiating customer. Both accounts and their linked ledger accounts must be ACTIVE and use the requested currency. The source must have sufficient available funds.

Lock source and destination rows in ascending account-ID order with `SELECT ... FOR UPDATE`. Stable ordering reduces deadlock risk when concurrent transfers use the same accounts in opposite directions. The debit still uses a conditional versioned UPDATE and a sufficient-balance predicate; locks are not a substitute for defensive write predicates.

Available balance is a transactionally maintained projection, not an independent financial source of truth. Journal entries remain the financial record. Reconciliation must compare the projection to the ledger and raise exceptions rather than silently rewriting financial history.

## 4. Double-entry posting

Customer deposit subledgers are liability accounts. Moving funds between two customers debits the source liability and credits the destination liability by the same amount and currency. The domain aggregate validates the journal before the JDBC repository writes its header and ordered lines. Database constraints and active-ledger-account checks defend the persistence boundary.

## 5. Transactional outbox

The `TransferSucceeded` event is inserted into `outbox_event` in the same transaction as the journal and balances. This removes the database/broker dual-write gap: either all database state and the event record commit, or none do.

The outbox publisher still needs polling/lease/retry and a broker adapter. Delivery is at-least-once; consumers must use a durable inbox/deduplication key rather than assume exactly-once delivery.

## 6. Production gaps

- Live broker adapter and scheduled worker lifecycle; lease recovery, bounded retry and terminal FAILED handling are implemented.
- Consumer-specific inbox deduplication and local transaction boundary are implemented; external consumer adapters remain future work.
- Repeatable-read reconciliation of bank-account balance projections against posted journal lines is implemented; case management and alerting remain future work.
- Account opening/closure workflows and secure administration roles.
- Daily limits, holds, overdraft policy, fees, AML/fraud decisions and audit evidence.
- Cross-currency FX and external payment-rail uncertainty/reconciliation.

## 7. Senior interview questions

1. Why reserve idempotency before locking the accounts?
2. Why lock both accounts in a deterministic order?
3. What prevents two concurrent debits from spending the same available balance?
4. Why are the account balance and journal written in the same transaction?
5. How does the transactional outbox address the dual-write problem?
6. Why is outbox delivery still at-least-once, and how should consumers deduplicate?
7. How would you reconcile the account projection against liability subledger postings?
