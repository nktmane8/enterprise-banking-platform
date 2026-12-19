# ADR-0012: Kafka transport for the durable outbox and inbox

- Status: Proposed for review
- Date: 2026-12-19
- Depends on: ADR-0011 (durable outbox, inbox and reconciliation)

## Context

The application has a transport-neutral outbox publisher port and durable inbox processing boundary. A broker adapter must preserve the database/broker failure semantics rather than treating a successful client-side send invocation as proof of delivery.

## Decision

### Producer

- Use Spring Kafka and KafkaTemplate with String serialization.
- Use the aggregate ID as the Kafka record key so events for one aggregate are routed to the same partition under a stable partitioning strategy.
- Carry event ID, event type, aggregate type, aggregate ID and occurrence timestamp in explicit UTF-8 headers.
- Wait for the broker acknowledgement for a bounded configured duration before returning from the outbox publisher.
- Configure producer `acks=all`, idempotence enabled and a replication factor/minimum in-sync replica policy appropriate to the environment.
- A timeout is an uncertain publish outcome. The outbox row is retried and may be published again; the consumer inbox is the durable duplicate barrier.

### Consumer

- Validate required headers, UUIDs, timestamp and that the Kafka key matches the aggregate ID.
- Pass the event through the durable inbox using a consumer-specific identity.
- Execute only local transactional database work inside the inbox handler. Any external side effect must create another outbox event or use an idempotent external API.
- Return from the listener only after the inbox transaction commits. Kafka offset acknowledgement therefore follows durable local processing.
- A crash after DB commit but before offset commit causes redelivery; the inbox suppresses duplicate business effects.

### Failure handling

- Retry retryable listener failures with a bounded fixed backoff.
- Route exhausted or non-retryable malformed messages to a dead-letter topic.
- Provision the DLT with suitable partition count, replication, retention and access controls before enabling the listener.
- Alert on DLT volume, consumer lag, oldest outbox event age, publish latency and retry exhaustion.

## Configuration contract

Enable the adapter explicitly with `banking.messaging.kafka.enabled=true`, configure the topic, consumer group and consumer identity, and configure Spring Kafka bootstrap servers, String serializers/deserializers, `acks=all`, producer idempotence and disabled auto-commit. Keep broker credentials in a secret manager; never commit them.

## Guarantees and limitations

- Producer idempotence reduces duplicates caused by producer retries within a producer session; it does not make a database transaction and Kafka publish exactly-once.
- The outbox remains at-least-once. Consumer idempotency is enforced by the PostgreSQL inbox.
- Kafka keying preserves per-partition order, not global order. Consumers must tolerate duplicates and define handling for stale/out-of-order aggregate versions.
- The implementation does not claim cross-resource Kafka/PostgreSQL transactions.
- Topic creation, ACLs, TLS/SASL, cluster sizing, schema registry, multi-region replication, event schema evolution and production dashboards are deployment/integration work.
- The listener is activated only when the Kafka adapter is enabled and a domain event handler bean is supplied.

## Verification

- Unit tests verify record key/header mapping, acknowledgement failure, bounded timeout, interruption handling, valid consumer envelope handling and malformed-envelope rejection.
- Kafka Testcontainers verifies that the adapter publishes a record that a real Kafka broker can return with the expected key, payload and event ID header.
- PostgreSQL inbox atomicity and duplicate suppression are verified by the dependent PR #22 integration suite.
