# Kafka Consumer Failure Handling, Dead Letter Topics and Controlled Replay

> Learning-only runbook. Use synthetic events, disposable local Kafka and PostgreSQL, and non-production credentials only.

## Configuration and activation

The Kafka error-handler configuration is created only when:

- banking.messaging.kafka.enabled=true

The consumer listener has a second, independent opt-in:

- banking.messaging.kafka.consumer.enabled=true

Both values default to false. The consumer also requires a concrete BankingEventHandler bean. Do not enable the listener merely to make the container start; the handler must implement local transactional work and have its own tests.

Current retry defaults:
- Retry interval: 1,000 ms.
- Maximum retries: 3 after the first delivery.
- IllegalArgumentException from malformed event envelopes is non-retryable and goes to DLT immediately.
- DLT suffix: .DLT.
- A DLT send failure is surfaced as a recovery failure; it must not be treated as successful handling.

The recoverer publishes to the source topic plus the configured suffix. It preserves the original record key and payload and adds Spring Kafka dead-letter metadata headers. Partition is left for the broker partitioner; DLT ordering is not guaranteed to match the source partition. Provision the DLT topic with explicit retention, ACLs, replication and capacity policy before enabling a real consumer.

## Failure matrix

| Failure | Expected behaviour | Operator response |
|---|---|---|
| Consumer process is unavailable | Consumer lag and oldest-record age increase; source records remain subject to source retention | Restore the consumer and dependencies; scale only after checking DB capacity and partition assignment |
| Handler transaction fails before commit | Inbox key and local handler writes roll back together; listener throws and the record is retried | Diagnose DB/dependency failure; do not manually delete inbox rows |
| Process crashes after DB commit but before offset commit | Kafka may redeliver; durable inbox key suppresses duplicate local effects | Allow normal redelivery; verify inbox identity and handler transaction boundary |
| Transient handler exception | Retry after the configured fixed interval, up to the retry limit | Inspect retry rate and exception category; fix the dependency or code |
| Malformed event envelope | IllegalArgumentException is non-retryable and routed to DLT on first failure | Inspect headers and producer contract; correct upstream schema or event construction |
| Retries exhausted | DeadLetterPublishingRecoverer sends to source-topic + suffix | Investigate DLT record and correlate by event-id, source topic, partition and offset |
| DLT broker send fails | Recoverer fails; the original record is not acknowledged as recovered | Restore DLT broker/topic/ACLs; do not skip or commit the source offset manually |
| DLT topic is full or retention is too short | DLT publication may fail or evidence may expire | Restore capacity and retention; preserve DLT records before replay |

## Inbox and idempotency contract

Kafka delivery is at least once. The listener parses a stable event-id and aggregate-id, then calls InboxProcessingService.processOnce. That service inserts the inbox identity, runs local handler work and marks the message processed in one database transaction. A handler exception rolls back the inbox insert and local writes.

A handler must not call an external service inside that transaction. For an external side effect, write a new outbox event in the same local transaction and let an independently idempotent dispatcher publish it.

A replay must preserve the original event-id. Generating a new event-id for the same business event defeats inbox deduplication.

## Controlled DLT replay procedure

1. Capture the DLT record, event-id, original topic, original partition, original offset and exception headers.
2. Confirm the failure cause is corrected and the handler version is reviewed.
3. Check whether the event's business effect already committed. Query the inbox by consumer name and event-id; do not infer from Kafka offset alone.
4. Validate the event envelope, schema version, aggregate key and payload with synthetic test fixtures.
5. Replay through an approved tool or controlled producer to the source topic, preserving event-id and required headers. Do not bulk replay the entire DLT.
6. Use a bounded batch, rate limit and pause/stop condition. Monitor consumer lag, processing latency, DB pool wait, retry rate and DLT growth.
7. Record operator, reason, event IDs, source offsets, replay batch and outcome in an audit log.
8. Verify the inbox result and downstream state before declaring recovery complete.

This repository does not include an automatic DLT consumer, replay API, operator UI or production audit workflow. Replay above is a design/runbook exercise, not an implemented production capability.

## Observability and alerts

For a real deployment, instrument and alert on:
- source consumer lag and age of oldest unprocessed record;
- records consumed, successful inbox deduplications and handler failures;
- retry count and retry delay;
- DLT publish count, DLT publish failure and DLT backlog;
- database connection-pool wait, transaction duration and deadlocks;
- outbox pending age, lease expiry and publish failure.

Do not log raw event payloads or customer data. Use event IDs and correlation IDs with access-controlled logs.

## Safe local failure drills

Use only a disposable broker and synthetic events:
1. Stop the consumer and observe lag growth; restart it and verify catch-up.
2. Make the local handler throw before commit; verify the inbox row rolls back and the message is retried.
3. Re-deliver an already processed event ID; verify the handler is not invoked twice.
4. Send a malformed envelope; verify immediate DLT routing.
5. Make the DLT topic unavailable; verify recovery fails and the source offset is not treated as successfully recovered.
6. Restore the DLT topic and perform a single-record replay preserving the original event ID.

Never point these exercises at production or a shared environment.
