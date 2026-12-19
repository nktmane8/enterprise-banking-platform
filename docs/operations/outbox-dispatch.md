# Outbox dispatch runtime — learning configuration

This document describes the opt-in local learning runtime. It does not authorize production deployment or connection to a live banking system.

## Default safety posture

Outbox dispatch and Kafka transport are disabled by default:

- `BANKING_KAFKA_ENABLED=false`
- `BANKING_KAFKA_CONSUMER_ENABLED=false`
- `BANKING_OUTBOX_ENABLED=false`

With these defaults, the Spring application does not create the Kafka publisher, outbox dispatch service, scheduler or scheduled polling task.

## Enable a local synthetic run

Use a disposable local PostgreSQL database and Kafka broker, then set:

- `BANKING_KAFKA_ENABLED=true`
- `BANKING_OUTBOX_ENABLED=true`
- `BANKING_KAFKA_TOPIC=banking.events`
- `BANKING_KAFKA_CONSUMER_GROUP=banking-platform`
- `BANKING_KAFKA_CONSUMER_ENABLED=false` (keep the consumer off unless a `BankingEventHandler` bean is deliberately supplied)
- `BANKING_OUTBOX_BATCH_SIZE=100`
- `BANKING_OUTBOX_POLL_INTERVAL=1000` (milliseconds)
- `BANKING_OUTBOX_LEASE_DURATION=30s`
- `BANKING_OUTBOX_INITIAL_RETRY_DELAY=1s`
- `BANKING_OUTBOX_MAXIMUM_RETRY_DELAY=1m`
- `BANKING_OUTBOX_MAXIMUM_ATTEMPTS=5`

The scheduler is registered only when both Kafka and outbox flags are true; setting either flag alone does not start a worker. Use a unique host/pod prefix; the scheduler adds a per-process UUID to the lease owner.

## Dispatch lifecycle

1. The repository claims due rows in a short database transaction using `FOR UPDATE SKIP LOCKED`.
2. Each claimed row is moved to PROCESSING, its attempt count is incremented, and a lease owner/expiry is written.
3. The broker publish happens outside the database transaction.
4. After broker acknowledgement, the repository marks the row PUBLISHED only if the current process still owns the lease and the claimed attempt count still matches. This fencing prevents an old overlapping attempt from acknowledging a lease reclaimed by a newer attempt, even if the same worker identity is reused.
5. On a publish failure, the row returns to PENDING with exponential backoff or becomes FAILED after the configured maximum attempts.
6. Expired PROCESSING leases can be reclaimed after a worker crash.

A successful broker publish followed by a database acknowledgement failure can result in a duplicate delivery. This is at-least-once delivery, not exactly-once delivery. Consumers must use the durable inbox key (consumer name plus event ID) to make business effects idempotent.

## Lease and retry guidance

- Keep the lease comfortably longer than the bounded Kafka send timeout and normal batch processing time. The defaults are 30 seconds versus a 5-second Kafka send timeout.
- Do not set a very large batch with a short lease: events later in the batch may expire before the worker reaches them.
- The retry delay is exponential and capped. A retry is not proof that the previous publish did not reach Kafka.
- A FAILED outbox row is a terminal database state. The current learning slice does not provide a safe operator replay API; do not manually reset rows or edit event payloads in SQL.
- Keep worker IDs unique per process. The UUID suffix distinguishes separate processes with the same hostname, while the attempt-count predicate fences stale attempts within one process.

## Observability and failure drills

The scheduler logs batch counts without logging payloads. A complete operational dashboard is still future work. For a local exercise, inspect:

- count and oldest age of PENDING rows;
- count and age of PROCESSING rows, including expired leases;
- FAILED count and attempt distribution;
- publish failures and acknowledgement/lease-loss exceptions;
- Kafka consumer lag and the `.DLT` topic;
- inbox duplicate detections and processing failures.

Run these failure drills with synthetic events:

1. Stop Kafka before publish; verify retry scheduling and eventual FAILED state after the configured attempt limit.
2. Stop a worker after claim; verify lease expiry and reclaim by a different worker ID.
3. Simulate broker acknowledgement followed by database acknowledgement failure; verify redelivery and inbox deduplication.
4. Make the consumer handler fail; inspect the configured Kafka DLT routing and confirm that replay procedures are still manual/not implemented.

## Explicit limitations

- No live payment events, real customer data, external banking integrations or production credentials.
- No operator-controlled outbox replay API, DLT replay workflow, dashboard, metrics exporter or alert rules yet.
- Kafka DLT routing is configured separately in `KafkaMessagingConfiguration`; its end-to-end retry and replay behaviour remains a separate validation task.
