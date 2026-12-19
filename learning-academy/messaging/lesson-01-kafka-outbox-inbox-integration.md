# Lesson 01 — Kafka Outbox Publisher and Inbox Consumer Integration

## Learning objectives

- Explain how the outbox bridges a PostgreSQL transaction and Kafka publication.
- Implement an acknowledged Kafka producer with stable event metadata.
- Understand why producer idempotence is not end-to-end exactly-once delivery.
- Consume events through a durable inbox and local transaction.
- Operate retries, dead-letter topics, consumer lag and event ordering.

## 1. End-to-end flow

The transfer transaction writes the account projection, lifecycle, journal and outbox event in one PostgreSQL transaction. A separate dispatcher claims the outbox row, publishes to Kafka and acknowledges the row only after broker acknowledgement. The consumer validates the event envelope, inserts the durable inbox key, applies local database effects and commits before the listener returns and Kafka offset acknowledgement proceeds.

## 2. Producer contract

The aggregate ID is the Kafka key. Events for one aggregate therefore map to one partition using the configured partitioner. The envelope carries:
- `event-id`: globally unique stable event identity.
- `event-type`: versioned business event name.
- `aggregate-type` and `aggregate-id`: event ownership.
- `occurred-at`: UTC timestamp from the persisted outbox event.
- Record value: JSON payload.

The adapter waits for the broker acknowledgement with a bounded timeout. Configure `acks=all`, producer idempotence, suitable retries, replication factor and `min.insync.replicas`. A timeout does not prove that Kafka rejected the event: the broker may have committed it while the acknowledgement was lost. The outbox will retry, so duplicates remain possible.

## 3. Consumer and inbox transaction

The listener validates the event ID, aggregate ID, timestamp and key/header consistency. It calls the inbox service with a stable consumer name. The inbox unique key is `(consumer_name, event_id)`.

The inbox row, local business handler and PROCESSED status share one PostgreSQL transaction. If the handler fails, the inbox insert and local DB writes roll back. If the database commits but the process crashes before Kafka commits the offset, Kafka redelivers and the inbox prevents the business handler from running again.

Do not perform HTTP calls, email delivery or other external side effects in the local handler. Persist another outbox event or use a separately idempotent integration.

## 4. Ordering and concurrency

Kafka ordering is per partition. Using aggregate ID as key gives per-aggregate ordering only while partitioning remains stable. Increasing partition count can change key-to-partition mapping, so treat partition expansion as an ordering-sensitive operational change.

A consumer group distributes partitions among consumers. One partition is processed by one consumer in the group at a time, but rebalances and retries can cause redelivery. Include aggregate version/sequence in evolving event contracts if consumers must detect stale or out-of-order events.

## 5. Retry and dead-letter handling

Retry transient broker/database failures with bounded backoff. Invalid event envelopes are not retryable and should go directly to a dead-letter topic. Exhausted retry attempts also route to DLT. Provision and secure the DLT before enabling the consumer. A DLT is not a discard bin: alert, inspect, remediate and replay with the original event ID and an auditable operator action.

## 6. Production configuration and observability

Example configuration contract:

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS}
    producer:
      acks: all
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
      properties:
        enable.idempotence: true
    consumer:
      enable-auto-commit: false
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
    listener:
      ack-mode: record

banking:
  messaging:
    kafka:
      enabled: true
      topic: banking.events
      consumer-group: banking-platform
      consumer-name: transfer-projection
      send-timeout: 5s
      retry-interval: 1000
      max-retries: 3
```

Use TLS/SASL, least-privilege topic ACLs, externalized credentials and encryption at rest in deployed environments. Do not store broker secrets in source control.

Monitor:
- consumer lag and oldest unprocessed record;
- outbox oldest age, publish latency and retry count;
- DLT event count and age;
- producer request latency, errors and under-replicated partitions;
- inbox duplicate count and handler duration.


### 6.1 Opt-in local outbox worker

The learning application contains a scheduler adapter, but it is deliberately disabled by default. To exercise it against a disposable local PostgreSQL database and a local Kafka broker, explicitly set:

```yaml
banking:
  messaging:
    kafka:
      enabled: true
      topic: banking.events
    outbox:
      enabled: true
      worker-id: local-outbox-worker
      batch-size: 50
      poll-interval: 1000
      lease-duration: 30s
      maximum-attempts: 8
      initial-retry-delay: 1s
      maximum-retry-delay: 5m
```

The worker claims at most the configured batch size using `FOR UPDATE SKIP LOCKED`, publishes outside the claim transaction, and acknowledges only while it still owns the lease and the claimed attempt count matches, preventing a stale attempt from acknowledging a lease reclaimed by a newer attempt. If the process stops, another worker may reclaim an expired lease. A publish can be duplicated when Kafka accepts the record but the acknowledgement is lost; consumers must retain the durable inbox deduplication contract. Keep the worker disabled in environments without an explicitly configured broker and disposable database. The scheduled adapter logs counts and failures, never event payloads.

## 7. Failure walkthrough

**Broker unavailable:** publisher times out or fails; outbox remains pending/retryable. Do not mark it published.

**Broker accepted event but acknowledgement was lost:** outbox retries and Kafka may receive a duplicate. The stable event ID lets the inbox suppress repeated local effects.

**Consumer crashes before DB commit:** inbox and local writes roll back; Kafka redelivers.

**Consumer commits DB but crashes before offset commit:** Kafka redelivers; inbox detects the duplicate and skips the handler.

**Poison event:** bounded retries end in DLT; alert and perform controlled replay after correction.

## 8. Senior interview questions

1. Why does Kafka producer idempotence not make a PostgreSQL-to-Kafka dual write exactly once?
2. Why must the outbox publisher wait for broker acknowledgement?
3. What happens if Kafka accepts the event but the publisher times out?
4. Why commit the inbox transaction before acknowledging the Kafka offset?
5. How does using aggregate ID as key affect ordering and partition scaling?
6. What is the difference between retrying a transient failure and routing a poison message to DLT?
7. How would you replay a DLT message without causing duplicate financial effects?


## 9. Kafka retry, DLT and controlled replay

The listener container uses a bounded fixed retry policy. With the current defaults, a transient handler failure is retried three times after the first attempt. An invalid event envelope raises IllegalArgumentException and is sent to the dead-letter topic immediately because retrying malformed data cannot repair it.

The dead-letter topic is the source topic plus the configured suffix (default .DLT). The recoverer preserves the record key and payload and adds original-topic/partition/offset and exception metadata. It waits for a bounded broker acknowledgement. If the DLT send fails, the recoverer throws; the original record must not be treated as successfully recovered.

The consumer remains disabled by default and requires a concrete BankingEventHandler bean. The durable inbox wraps the local handler work in the same transaction: a handler failure rolls back the inbox identity and local writes; a redelivery after commit is deduplicated by the original event ID.

A DLT record is not an automatic replay queue. An operator must inspect the cause, verify whether the effect committed, correct the cause, replay a bounded batch preserving the original event ID, and verify the inbox/downstream result. Never create a new event ID for a replay of the same business event.

See the [Kafka DLT and controlled replay runbook](../../docs/operations/kafka-dead-letter-and-replay.md) for the failure matrix, consumer-lag response, DLT publish failure and safe replay steps.

