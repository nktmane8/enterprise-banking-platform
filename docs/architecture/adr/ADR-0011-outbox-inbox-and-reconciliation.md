# ADR-0011: Durable outbox, inbox and ledger reconciliation

- Status: Proposed for review
- Date: 2026-12-19
- Scope: Reliable internal event publication/consumption and account-balance projection reconciliation

## Context

Atomic transfer posting now creates an outbox event in the same PostgreSQL transaction as the transfer lifecycle, account balance projection and journal. The event still needs reliable claiming, lease recovery, retry and acknowledgement. Consumers need durable deduplication, and the mutable account-balance projection needs an independent comparison against posted ledger lines.

## Decisions

### Transactional outbox

- Claim due PENDING events and expired PROCESSING leases using PostgreSQL `FOR UPDATE SKIP LOCKED`.
- Assign a worker owner and lease expiry in the same claim statement; increment attempt count on each claim.
- Publish outside the database transaction.
- Mark PUBLISHED only when the worker still owns the lease.
- On publisher failure, schedule capped exponential backoff; move to terminal FAILED after the configured attempt limit.
- An expired lease can be reclaimed after a worker crash. Publish acknowledgement is fenced by both worker identity and claimed attempt count, preventing an older overlapping attempt from acknowledging a newer lease.
- Delivery is at-least-once. A successful broker publish followed by a lost acknowledgement can cause a duplicate publication.

The transport adapter implements `OutboxEventPublisher`. The dispatcher is transport-neutral. An opt-in Spring scheduler now wires the Kafka adapter and dispatcher only when both `banking.messaging.kafka.enabled` and `banking.messaging.outbox.enabled` are explicitly true. Both are disabled by default; no worker starts on ordinary application startup.

### Durable inbox

- Deduplicate by the composite key `(consumer_name, event_id)`.
- Register the message, execute the local database handler and mark it PROCESSED in one transaction.
- A duplicate key returns without executing the handler again.
- A handler exception rolls back both the inbox registration and local database effects, allowing broker redelivery.
- Handlers must not perform network side effects inside this transaction. External effects require another outbox or a separately idempotent integration.

### Reconciliation

- Run against a PostgreSQL REPEATABLE READ snapshot so the account projection and journal are compared consistently while transfers continue.
- Calculate ledger balances using the ledger account's normal side and the account currency.
- Record projection-versus-ledger differences as immutable reconciliation exceptions associated with a run.
- Never silently alter a bank-account balance or rewrite a posted journal to clear a difference. Resolution requires investigation and a separately authorized correcting journal.

## Operational guarantees and limitations

- Outbox rows are durable and lease-recoverable; broker delivery is not exactly-once.
- Inbox deduplication is scoped by consumer name, allowing independent consumers to process the same event.
- Terminal FAILED outbox events need operational alerting and a controlled replay procedure.
- The implementation supplies an opt-in Kafka adapter and scheduler for local/test learning. This is not a production deployment configuration; broker security, cluster sizing, monitoring integration and operational replay tooling remain outside this repository.
- Reconciliation records differences; case management, alerting, automatic scheduling, multi-ledger/tenant boundaries and signed audit exports remain future work.
- The runtime role needs the scoped privileges in `docs/operations/postgresql/banking-app-runtime-grants.sql`; it must not own tables or receive delete/truncate privileges.

## Verification

PostgreSQL 16 Testcontainers tests cover event claim/publish, retry scheduling, terminal failure, lease recovery, concurrent disjoint claims, inbox duplicate suppression, inbox transaction rollback, clean reconciliation and projection-drift detection. No external broker, real funds or customer data are used.


## Kafka failure handling decision

The Kafka error handler is active only when Kafka is explicitly enabled. It retries transient listener failures with a bounded fixed backoff, routes deterministic invalid-envelope failures directly to the source-topic DLT, and waits for a bounded DLT broker acknowledgement. A failed DLT publish is surfaced to the listener container rather than silently treating the original record as recovered.

The listener itself remains separately disabled until a concrete local BankingEventHandler is supplied. The DLT topic is an investigation and controlled-replay boundary, not an automatic retry loop. Replay preserves the original event ID and uses inbox deduplication. See the Kafka DLT and controlled replay runbook.
