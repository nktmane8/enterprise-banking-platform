# Messaging and Apache Kafka — Interview Questions and Model Answers

Kafka and broker behaviour are configuration- and version-sensitive. Treat delivery guarantees as end-to-end properties of producer, broker, consumer, storage and external side effects—not a single boolean setting. **Repository boundary:** the platform includes Kafka integration and tests, but automatic DLT replay is not implemented; this guide describes general patterns, not a claim that a replay worker is deployed.

## Kafka topics, partitions and ordering

A topic is a named append-only log split into partitions. Each partition is ordered and has a leader that handles reads/writes; replicas provide fault tolerance. A consumer group assigns each partition to at most one consumer in that group at a time. Parallelism within one group is therefore bounded by partition count.

Kafka guarantees order within a partition, not across a topic's partitions. If events for one account must be processed in order, use a stable account ID as the message key so those events map to the same partition. Increasing partition count can change key-to-partition mapping and affect ordering during migration; plan partition expansion for ordering-sensitive workloads.


**Further question: How would you change partition count for an ordering-sensitive account event stream?**

Increasing partitions can remap keys and split a key's historical events across partitions, so per-key ordering across the transition may be disrupted. Plan a controlled migration with a new topic/version, producer cutover, consumer drain and reconciliation, or another explicit ordering strategy. Do not assume the old and new partition mapping preserves order.


## Producer configuration and acknowledgements

For durable production, commonly evaluate:
- `acks=all`: wait for acknowledgement from the leader and required in-sync replicas according to broker configuration.
- `enable.idempotence=true`: suppresses duplicates caused by producer retries within the producer's idempotent session and preserves ordering under supported settings.
- `retries`, `delivery.timeout.ms`, `request.timeout.ms`: bound retry/delivery time; align them with the application deadline.
- `max.in.flight.requests.per.connection`: ensure compatibility with idempotence and ordering requirements.
- Replication factor and `min.insync.replicas`: broker-side durability policy.

`acks=all` is only as strong as ISR and broker configuration. If the ISR falls below min.insync.replicas, writes can fail rather than silently weakening durability. Monitor under-replicated partitions, offline partitions, ISR shrink/expand and produce error rates.


**Further question: What exactly does Kafka's idempotent producer guarantee—and what does it not guarantee?**

It prevents duplicate log entries caused by producer retries within the producer's supported session/sequence semantics. It does not make arbitrary database side effects exactly once, deduplicate application-level commands across unrelated producer sessions, or guarantee end-to-end exactly-once processing by itself.



## What are Kafka replication factor and in-sync replicas?

The replication factor is the number of replicas maintained for each partition. One replica is the leader for reads/writes under the normal protocol, while followers replicate the log. The in-sync replica (ISR) set contains replicas considered sufficiently caught up according to broker policy. Producer acknowledgements and min.insync.replicas together influence the durability/availability trade-off.

With acks=all, the leader waits for acknowledgement from the current ISR; min.insync.replicas sets the minimum ISR size required for writes. A higher replication factor alone does not guarantee that every replica is current or that an acknowledged record survives every correlated failure. Monitor ISR changes, under-replicated partitions and broker health.

**Further question: What happens when ISR size falls below min.insync.replicas?**

A producer configured with acks=all can receive a not-enough-replicas error and the write is rejected rather than accepted under a weaker acknowledgement condition. The application must classify the error and retry within a bounded deadline.

**Further question: Does replication factor three mean the record is always stored on three healthy brokers?**

No. It is the configured replica count, while ISR membership can shrink due to lag or broker failure. Durability depends on the current ISR, acknowledgement policy, minimum ISR, storage and correlated failure assumptions.

## KafkaTemplate and serialization

Spring Kafka's KafkaTemplate sends a ProducerRecord containing topic, optional key, value, headers and optional partition/timestamp. Serializers convert key/value objects to bytes; consumers use matching deserializers. Use an explicit, versioned event schema (Avro/Protobuf/JSON Schema or carefully governed JSON) and schema compatibility rules. Do not serialize arbitrary Java object graphs as a public event contract.

The send operation is asynchronous. Observe its completion/failure callback or returned future; do not assume a successful method return means the broker durably accepted the record. Define timeout and error handling and include trace/correlation identifiers in headers.


**Further question: Why must event schemas be versioned and validated?**

Producers and consumers deploy independently, so incompatible changes can break consumers that still read older events. Use a schema registry or explicit contract tests, choose compatibility rules, and make optional/additive evolution deliberate.


## Consumer groups, offsets and rebalancing

Consumers poll records and commit offsets. The committed offset represents the next record to consume for a partition. Auto-commit can commit progress before processing has durably completed, causing message loss from the application's perspective after a crash. Manual or container-managed acknowledgements allow commit after successful processing, but duplicates remain possible if a crash occurs after side effect commit and before offset commit.

A rebalance redistributes partitions when group membership or subscription changes. Processing that takes longer than poll interval can trigger rebalances and duplicate work. Tune max.poll.interval, max.poll.records, session/heartbeat settings and processing model together. Keep polling responsive; pause partitions or hand off to bounded workers carefully while preserving per-partition order.


**Further question: What happens if processing exceeds max.poll.interval.ms?**

The consumer can be considered unresponsive and removed from the group, triggering a rebalance. Work already performed may be repeated if its offset was not committed. Bound processing time, use pause/resume or suitable batch sizes, and commit only after durable processing according to the chosen delivery model.



## What is the difference between a Kafka consumer and a consumer group?

A consumer is a client instance that polls records and processes assigned partitions. A consumer group is a set of consumers sharing a group ID; Kafka coordinates partition assignment so each partition is assigned to at most one active consumer in that group at a time. Different groups can independently read the same topic and maintain separate offsets.

The number of active consumers in a group is limited by the number of partitions. Extra consumers remain idle for that topic until partitions become available. Group membership changes can trigger rebalances, so scale-out must be balanced against rebalance cost and downstream capacity.

**Further question: Can two consumers in the same group process the same partition concurrently?**

Under a stable group assignment, one active group member owns a partition at a time. Rebalances and in-flight work can still create duplicate business effects if offsets and external side effects are not coordinated; idempotency remains necessary.

**Further question: How can multiple independent applications consume the same topic?**

Give each application or logical subscriber its own consumer-group ID. Each group tracks its own offsets and receives the topic stream independently, subject to retention and authorization.

## At-most-once, at-least-once and exactly-once

- At-most-once: commit offset before processing; a crash can lose work.
- At-least-once: process then commit; a crash between effect and commit can redeliver, so idempotency is required.
- Kafka transactions can atomically write output records and consumed offsets within Kafka, enabling exactly-once processing semantics for Kafka-to-Kafka pipelines when configured correctly and read with appropriate isolation.
- A database write or external HTTP/payment side effect is outside Kafka's transaction. Kafka EOS does not make arbitrary external systems exactly once.

For database-backed consumers, use a stable event ID with a unique inbox/deduplication record in the same DB transaction as the business effect. Commit the Kafka offset only after that transaction commits. This yields effectively-once business effects under the defined idempotency boundary, while the transport can still redeliver.


**Further question: What does exactly-once mean in a Kafka application?**

Kafka transactions can atomically publish records and commit consumed offsets within Kafka's transactional boundary. They do not automatically include an external database or HTTP side effect. For those, use idempotency, outbox/inbox patterns or a workflow with explicit reconciliation.


## Idempotent consumer pattern

```sql
CREATE TABLE processed_event (
  event_id UUID PRIMARY KEY,
  processed_at TIMESTAMP NOT NULL
);
```

Within one database transaction: insert event ID; if uniqueness conflict indicates it was already processed, skip the effect; otherwise apply the business update; commit. The dedupe record and business mutation must commit atomically. Define retention for dedupe records based on the maximum replay/redelivery horizon; deleting them too early reopens duplicate effects.

For a payment command, use a stable idempotency key, enforce uniqueness in the database and return the previously recorded outcome for a duplicate request. Do not generate a new ID for every retry.


**Further question: How would you implement database idempotency and offset commit safely?**

Within one database transaction, insert a unique event/consumer identity and apply the business effect; commit the Kafka offset only after that transaction commits. If the process crashes before offset commit, redelivery hits the unique key and does not repeat the effect. If the effect is in another system, use that system's idempotency mechanism or an outbox/workflow.


## Retry and Dead Letter Topic (DLT)

Retry transient failures with bounded attempts and backoff. Avoid retrying poison messages forever or blocking an entire partition behind one failing record. A DLT captures records that exhausted retry policy with original topic/partition/offset, exception classification, failure timestamp and correlation data.

A DLT is not automatic recovery. Define who inspects it, how corrected events are replayed, how duplicate effects are prevented, how ordering is restored and how replay is audited. Do not automatically replay every DLT record into production without validation and rate controls.

Distinguish deserialization failures from business processing failures. A deserialization error may occur before a typed listener receives the record; configure an appropriate error-handling deserializer/container strategy.


**Further question: Why can DLT replay violate business ordering?**

A failed earlier event may be replayed after later events for the same key have already been applied. Preserve key/partition intent, define whether later events must be paused, and use sequence/version checks or reconciliation. Replay should be bounded, authorized, idempotent and audited—not an indiscriminate bulk republish.


## Kafka versus RabbitMQ

Kafka is a partitioned retained log: consumers track offsets and can replay within retention. It excels at event streams, fan-out to independent consumer groups and high throughput. RabbitMQ routes messages through exchanges/bindings to queues, supports acknowledgements, per-message routing and work-queue patterns. It is often a good fit for task dispatch and flexible routing.

Neither is universally “faster” or “more reliable.” Compare delivery semantics, ordering scope, replay/retention, routing, queue backpressure, message size, operational model and team expertise.


**Further question: Can Kafka replace every queue broker?**

No. Kafka's retained partitioned log and replay model is strong for event streams and consumer-driven offsets. Queue brokers often provide richer routing, per-message acknowledgement and work-queue patterns. Compare retention, replay, ordering, routing, latency, operations and consumer requirements.


## Backpressure and consumer lag

Consumer lag is the distance between the log end and the consumer group's committed/current position; it is not by itself proof of a problem. Track lag growth rate, oldest unprocessed event age, processing latency, poll rate, rebalance count and downstream saturation.

Scale consumers only when there are unassigned partitions and downstream capacity. Adding consumers beyond partition count does not increase active partition parallelism. If a database is saturated, more consumers can make lag and failures worse. Use bounded concurrency, pause/resume, rate limits and capacity-aware autoscaling.


**Further question: How can consumer lag rise even when CPU is low?**

The consumer may be blocked on database connections, remote calls, lock waits, rate limits, rebalance churn or partition skew. Inspect per-partition lag, poll/processing duration, downstream latency, pool saturation and paused partitions before increasing consumer count.


## Schema evolution and event contracts

Events are durable contracts that may outlive the producer version. Add optional fields with safe defaults, avoid reinterpreting existing fields, preserve semantic meaning and define compatibility policy. Consumers should tolerate unknown optional fields where the format permits. Use schema registry or equivalent validation for multi-team ecosystems. Include event ID, event type/version, occurred-at, aggregate key/version and correlation/causation metadata where useful.


**Further question: What is a safe event-field removal process?**

First stop producing the field, deploy consumers that tolerate its absence, wait until all deployed consumers and retained replay horizons no longer require it, then remove it in a new compatible schema version. Verify compatibility in CI and consider historical events that may be replayed.

