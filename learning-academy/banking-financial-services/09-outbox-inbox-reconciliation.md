# Lesson 09 — Outbox, Inbox and Reconciliation

## Learning objectives

- Explain the database/broker dual-write problem.
- Claim and publish outbox events with leases and bounded retry.
- Handle duplicate delivery using a durable inbox.
- Reconcile a mutable balance projection against immutable posted journals.

## 1. Why an outbox is necessary

A service that commits a database transaction and then publishes to Kafka has a dual-write gap. The process can crash after commit but before publish; publishing first can expose an event for a transaction that later rolls back. Persist the event in the same database transaction as the business state, then publish it asynchronously.

## 2. Claiming and publishing

Workers claim due rows using `FOR UPDATE SKIP LOCKED`. The claim assigns `lock_owner`, `locked_until` and increments `attempt_count`. The claim transaction commits before any network call. A worker crash leaves a PROCESSING row whose lease eventually expires and can be reclaimed.

After a successful publish, the worker marks the event PUBLISHED only if it still owns the lease. On failure, it schedules capped exponential backoff. After the maximum attempts, the event moves to terminal FAILED and needs operational intervention.

Do not hold database row locks while calling a broker. A publish can succeed while the acknowledgement update fails; the event may then be published again. Outbox delivery is therefore at-least-once.

## 3. Inbox deduplication

The consumer's durable key is `(consumer_name, event_id)`. Insert the inbox key, execute local database effects and mark the message PROCESSED in one transaction. A duplicate insert affects zero rows, so the handler is skipped. If the handler fails, the transaction rolls back both the inbox row and local effects, allowing safe redelivery.

The inbox does not make external side effects exactly-once. If a handler must call another service, use an outbound outbox or an idempotent external contract.

## 4. Ledger reconciliation

A bank-account available balance is a mutable projection maintained in the same transaction as ledger postings. Reconciliation compares it with the posted journal balance for the linked ledger subaccount. The expected balance is calculated using the ledger account's normal side:
- Assets and expenses: debit minus credit.
- Liabilities, equity and income: credit minus debit.

Use a REPEATABLE READ snapshot so a transfer's account projection and journal are not observed on opposite sides of a commit. Record the expected balance, projection balance and difference as a reconciliation exception. Never auto-adjust a customer balance or mutate a posted journal to make the numbers match.

## 5. Production operations

- Alert on outbox age, retry count, terminal FAILED events and lease churn.
- Size worker batches and lease duration to the broker's publish latency; keep leases longer than expected processing time and renew them if long-running publication is supported.
- Ensure consumers persist the inbox key in the same transaction as local side effects.
- Track reconciliation run duration, accounts scanned, discrepancy count and exception age.
- Route differences to an investigation/correction workflow; use compensating journals for authorized corrections.
- Protect replay operations with authorization, audit trail and stable event IDs.

## 6. Senior interview questions

1. Why is outbox delivery at-least-once rather than exactly-once?
2. How does SKIP LOCKED improve throughput across multiple workers?
3. What happens when a worker crashes after publishing but before marking the event PUBLISHED?
4. Why must inbox registration and consumer database changes share a transaction?
5. How does REPEATABLE READ prevent false reconciliation differences during concurrent transfers?
6. Why should reconciliation create an exception rather than update the account balance automatically?
