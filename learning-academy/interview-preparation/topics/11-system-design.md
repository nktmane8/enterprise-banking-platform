# System Design Interview Guide

> **Answer quality:** Explain the underlying concept and mechanism, demonstrate a practical solution, address correctness/performance and edge cases, compare alternatives, and cover production concerns where relevant. Tailor the depth to the problem and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Start by clarifying requirements and assumptions before drawing components.

## Recommended design sequence

1. Functional requirements and exclusions.
2. Non-functional requirements: throughput, latency, availability, durability, consistency, security and cost.
3. Capacity estimates: request rate, data growth, storage, bandwidth and peak factors.
4. APIs and event contracts.
5. Data model, indexes, partitioning and ownership.
6. Components and request/data flow.
7. Concurrency, idempotency and transaction boundaries.
8. Caching and invalidation.
9. Messaging, retries, dead-letter handling and replay.
10. Failure handling, observability, deployment and recovery.
11. Bottlenecks, alternatives and trade-offs.

## Common senior-level prompts

### Design a high-volume transaction processing platform
Clarify transaction types, balance semantics, authorization, reversals, throughput, consistency and audit requirements. Discuss immutable journal entries, balanced postings, idempotency, concurrency control, transactional outbox, reconciliation and unknown outcomes. Explain how correctness is enforced by durable constraints rather than application locks alone.

### Design a notification platform
Clarify channels, delivery guarantees, preferences, ordering, rate limits and provider failures. Separate business-event creation from delivery. Use durable queues/outbox, idempotent workers, bounded retries, dead-letter handling, provider adapters and delivery-state tracking.

### Design a distributed job scheduler
Clarify schedule precision, overlap policy, ownership, retry semantics and missed-run behaviour. Discuss durable job state, leases, fencing tokens, idempotency, worker coordination and crash recovery.

### Design a URL shortening service
Clarify read/write ratio, key length, collision policy, expiry, analytics and availability. Discuss key generation, uniqueness constraints, caching, hot keys, partitioning, abuse prevention and redirect latency.

### Design an inventory or reservation service
Clarify oversell policy, reservation expiry, cancellation and consistency. Discuss atomic conditional updates, optimistic/pessimistic locking, reservation state machines, idempotency and reconciliation.

## Evaluation checklist

Make assumptions explicit, identify the source of truth, protect invariants under concurrency, explain partial failure and recovery, and justify complexity with requirements. Do not introduce Kafka, Kubernetes or microservices without explaining why they are needed.
