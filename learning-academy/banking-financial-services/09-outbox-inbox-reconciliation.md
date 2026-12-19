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

## 6. Kafka transport implementation

The platform's follow-on transport adapter is documented in [Kafka Outbox Publisher and Inbox Consumer Integration](../messaging/lesson-01-kafka-outbox-inbox-integration.md). It publishes the outbox event with the aggregate ID as Kafka key and stable event ID/type headers. The publisher waits for a bounded broker acknowledgement before the dispatcher marks the row PUBLISHED.

A Kafka acknowledgement timeout is an unknown publish outcome: the broker may have accepted the event while the acknowledgement was lost. The outbox retries with the same event ID, and the durable inbox suppresses duplicate local effects. Kafka producer idempotence helps with producer retries but does not create a distributed transaction across PostgreSQL and Kafka.

The consumer validates the event envelope and key/header relationship, processes local database work through the inbox transaction, and returns only after commit. Kafka offset acknowledgement follows listener completion. Retryable errors use bounded retry; malformed or exhausted records go to a provisioned dead-letter topic for controlled, audited replay.

## 7. Senior interview questions — Developer and Lead model answers

### Q1. Why is outbox delivery at-least-once rather than exactly-once?

**Developer answer:** The business transaction commits the outbox row in PostgreSQL. A separate worker publishes it to Kafka and then marks the row PUBLISHED. If Kafka accepts the record but the worker crashes or loses the acknowledgement before the database update, the lease expires and another worker publishes the same event again. The stable event ID remains unchanged, and the consumer's durable inbox deduplicates it. Kafka producer idempotence reduces duplicates from producer retries within its producer identity/sequence, but it does not create one atomic transaction across PostgreSQL and Kafka.

**Lead answer:** I design for at-least-once delivery and idempotent effects instead of claiming end-to-end exactly-once semantics. The outbox closes the database/broker dual-write gap; the inbox closes the duplicate-consumer-effect gap. We also need bounded retries, lease fencing, lag/age alerts, reconciliation and a documented response to unknown outcomes. The acceptance criterion is no lost committed event and no duplicate business effect, not "the broker delivered exactly once."

### Q2. How does SKIP LOCKED improve throughput across multiple workers?

**Developer answer:** Each worker starts a short database transaction, selects eligible rows in deterministic order with FOR UPDATE SKIP LOCKED, marks them PROCESSING with a unique lock owner and lease expiry, increments the attempt count, and commits. SKIP LOCKED means a second worker skips rows already claimed instead of waiting behind the first worker. The network publish happens after the claim transaction commits, so a slow broker does not hold database row locks.

**Lead answer:** This supports horizontal workers without a single global dispatcher lock. I would pair it with a selective index for due events, bounded batch size, lease duration based on observed publish latency, worker identity fencing and metrics for oldest pending age, lease expiry and claim contention. SKIP LOCKED can create starvation if ordering and batch policy are poor, so fairness and operational visibility still matter.

### Q3. What happens when a worker crashes after publishing but before marking the event PUBLISHED?

**Developer answer:** The broker may already contain the record, while the outbox row remains PROCESSING. When the lease expires, another worker reclaims the row and republishes the same event ID. The new worker may mark it PUBLISHED only if its lock owner and attempt identity still match. The consumer inbox uses (consumer_name, event_id) as a unique key, so the duplicate record does not execute the local handler twice.

**Lead answer:** This is an expected at-least-once failure window, not an exceptional edge case. I preserve the event identity, fence stale acknowledgements, monitor lease churn and duplicate delivery, and ensure replay does not create a new business event ID. If the publish outcome is uncertain, I never mark the event permanently failed merely because the acknowledgement was lost.

### Q4. Why must inbox registration and consumer database changes share a transaction?

**Developer answer:** The consumer inserts the inbox identity, applies its local database changes and marks the inbox record PROCESSED in one transaction. If the handler fails before commit, the inbox insert and local writes roll back together, so redelivery can retry the work. If the transaction commits but the process crashes before Kafka offset acknowledgement, Kafka may redeliver; the unique inbox key then identifies the duplicate and skips the handler.

**Lead answer:** The transaction creates one local atomic boundary between deduplication and the business effect. Kafka offset commit remains outside the database transaction, so a crash can cause redelivery, but not a second committed local effect. External calls must not be performed inside this transaction; write another outbox event or use an idempotent external contract.

### Q5. How does REPEATABLE READ prevent false reconciliation differences during concurrent transfers?

**Developer answer:** Reconciliation reads the account projection and the posted journal from one PostgreSQL REPEATABLE READ snapshot. If a concurrent transfer commits while the reconciliation is running, both reads continue to observe the same snapshot rather than reading the projection before the commit and the journal after it (or vice versa). This avoids reporting a temporary difference caused solely by observing two sides of one transaction at different times.

**Lead answer:** I use a consistent snapshot for correctness, then keep the reconciliation transaction bounded and observable. Large runs should be partitioned or checkpointed carefully so they do not create long-lived snapshots, retain dead tuples or overload the database. Every discrepancy records the expected balance, projection balance, difference, snapshot/run identity and evidence; it becomes an investigation case, not an automatic balance mutation.

### Q6. Why should reconciliation create an exception rather than update the account balance automatically?

**Developer answer:** A difference can indicate a missing journal, duplicate event, incorrect mapping, projection bug, unauthorized manual change or a timing/consistency problem. Automatically overwriting the balance hides the cause and can create a second accounting error. Record the discrepancy and resolve it through an authorized correction, usually a new compensating journal entry that preserves the original history.

**Lead answer:** Reconciliation is a control, not a self-healing write path. I preserve immutable evidence, require investigation and approval, separate duties between investigation and correction, and audit the decision. A correction must be traceable to the original discrepancy and must not rewrite a posted journal or silently alter a customer balance.

### Q7. Why is a Kafka acknowledgement timeout an unknown outcome rather than proof that publication failed?

**Developer answer:** The broker may have appended the record but the acknowledgement may have been delayed or lost before the producer's bounded wait expired. The producer therefore cannot infer that no record exists. The outbox remains retryable and republishes with the same event ID; a consumer may see the event more than once, and the durable inbox suppresses duplicate local effects.

**Lead answer:** I treat timeout as an uncertain outcome, preserve the same event identity and use bounded retry plus idempotent consumers. I monitor publish timeout rate, outbox age and duplicate inbox hits. I do not generate a new event ID or claim delivery failure without evidence. This is the same principle used for uncertain payment outcomes: query/reconcile by stable identity before deciding whether to retry a business command.

## 8. Interview follow-ups

1. Which database index and ordering strategy would you use for a high-volume outbox claim query, and how would you verify it with EXPLAIN ANALYZE?
2. How do you size a lease when Kafka publish latency has a long tail?
3. What prevents a stale worker from marking a reclaimed event as PUBLISHED?
4. How do you handle poison messages and DLT replay without changing event identity?
5. What metrics distinguish a slow consumer from a broker outage or database bottleneck?
6. How would you reconcile a missing journal against a committed transfer lifecycle record?

