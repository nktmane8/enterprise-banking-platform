# System Design Interview Guide

Use this guide to reason from requirements to a defensible architecture. Avoid introducing technologies before identifying the bottleneck or invariant they solve. All examples are educational and use synthetic data. **Repository boundary:** the designs below are reference solutions for interview practice, not claims that these systems are currently deployed; the banking platform is a modular-monolith learning implementation.

## Design a high-volume transaction processing platform

**Clarify first:** transaction types, authorization versus posting, balance semantics, reversals, idempotency contract, throughput/peak factor, latency objective, audit retention, currencies, consistency and recovery objectives.

**Architecture and flow:** API gateway validates transport-level policy; transaction service authenticates/authorizes and validates command; database transaction records command/idempotency state and immutable journal postings; transactional outbox records events; dispatcher publishes to Kafka; downstream projections/notifications consume idempotently. The ledger/journal is the source of truth; read models are rebuildable projections.

**Correctness:** enforce balanced postings per currency, positive/valid amounts, unique idempotency key scoped to caller/operation, stable transaction identity, database constraints and atomic state transitions. Protect concurrent debits using an atomic conditional update, row-level lock or serializable strategy chosen from measured contention. Do not use JVM-local locks as the cluster-wide correctness boundary.

**Failure handling:** a client timeout is an unknown outcome, not proof of failure. Return a queryable command status keyed by idempotency key. Outbox dispatch is at-least-once; consumers deduplicate event IDs. Reconciliation compares source journal, projections and external settlement files. Reversal is a new compensating posting, not deletion.

**Operations:** measure authorization/posting latency, transaction conflict rate, pool wait, outbox age, Kafka lag, DLT count, reconciliation breaks and unknown-outcome count. Define SLOs, backup/restore, DR and audit access. Capacity-plan DB write IOPS, connection pool, partition key and hot-account skew.


**Further question: Which invariants must be enforced by the database rather than an application lock?**

Enforce uniqueness, referential integrity, valid state transitions where expressible, and conditional balance/quantity constraints with database constraints or atomic statements. Application locks can coordinate code paths but cannot protect against other processes, retries or direct database writers. Use transactions and test concurrent conflicting commands.



**Further question: How do you handle an unknown command outcome after a client timeout?**

The client retries with the same idempotency key or queries the command status by a stable reference. The service stores the key, request fingerprint and outcome atomically with the business effect, so a retry returns the original result and a changed payload under the same key is rejected. A timeout must not be interpreted as rollback.



## What is the difference between functional and non-functional requirements?

Functional requirements describe what the system must do: for example, submit a transfer, validate the source account, post balanced ledger entries and return a stable outcome. Non-functional requirements describe qualities and constraints such as latency, throughput, availability, durability, security, auditability, recovery objectives and cost.

Make requirements measurable and prioritize them. “Fast” should become a latency target at a stated percentile and load; “highly available” should define a service objective and failure assumptions. Requirements drive architecture choices, capacity estimates, data consistency and operational design.

**Further question: Why should you clarify requirements before drawing components?**

The same feature can require very different architectures depending on volume, consistency, latency, regulatory/audit needs and recovery targets. Premature component selection creates complexity without proving that it satisfies the actual constraints.

**Further question: What is an SLI, SLO and SLA?**

An SLI is a measured indicator of service behaviour, such as successful request ratio or p99 latency. An SLO is an internal target for that indicator over a defined window. An SLA is a commitment to customers or partners, often with contractual consequences. Define the measurement and exclusions precisely.

## Design a notification platform

Clarify channels, user preferences, consent, priority, ordering, delivery guarantees, provider quotas, retry window, deduplication and delivery-status requirements.

A domain event is persisted with an outbox record. A notification orchestrator resolves preferences/template and creates delivery tasks. Channel-specific workers call providers through adapters. Persist delivery attempts and state transitions; use provider callbacks/webhooks to reconcile final delivery where available.

Use idempotency keys per notification/channel/recipient, bounded retry with exponential backoff and jitter, DLT for poison tasks, provider rate limits and bulkheads. Avoid synchronous provider calls in the originating business transaction. Handle duplicate callbacks and delayed/out-of-order provider events. Store only necessary PII, encrypt sensitive fields and apply retention.

Monitor queue age, provider latency/error/429 rates, retries, DLT, delivery success by channel and cost per delivery. Autoscale workers only within provider quotas.


**Further question: How would you evolve an event schema while old consumers remain deployed?**

Prefer additive, backward-compatible changes, keep old fields during the compatibility window, and validate producer/consumer compatibility in CI against the registry policy. For breaking changes, version the event or topic and coordinate a migration with dual-read/dual-write only where needed; never silently reinterpret an existing field.


## Design a distributed job scheduler

Clarify schedule precision, recurrence/time zone, overlap policy, missed-run behaviour, retries, cancellation, tenant fairness and exactly-once expectations. Persist job definition and each scheduled execution with a unique run identity. Workers claim due work using leases/conditional updates; use fencing tokens so an expired worker cannot commit stale results. Persist attempt count, owner, lease expiry, next run and outcome.

Jobs should be idempotent because workers can crash after side effects and before acknowledging completion. For external side effects, use idempotency keys or outbox patterns. Define misfire policy (skip, catch up, coalesce) and protect against daylight-saving transitions. Monitor scheduler lag, lease expiry, duplicate attempts, run duration and failure categories.


**Further question: How do you prevent a scheduled job from running twice after a worker crash?**

Use durable job state, a lease with expiry and fencing/version tokens, and idempotent job effects. A worker can crash after completing an effect but before recording completion, so exactly-once execution cannot be assumed; reconcile or deduplicate by stable job/operation identity.


## Design a URL shortening service

Clarify expected read/write ratio, key length, collision handling, custom aliases, expiration, analytics, abuse controls and availability. Generate short IDs with collision-safe uniqueness (database constraint) or an allocated ID range; encode a numeric ID using a URL-safe alphabet. Store alias→destination mapping with expiry and ownership metadata.

Cache popular mappings with bounded TTL and protect against hot keys. Redirect path should be read-optimized and avoid expensive analytics inline; publish click events asynchronously. Protect against phishing/malware, open redirect abuse, enumeration and unbounded custom alias creation. Define deletion/expiry semantics and cache invalidation. Partition by key/hash when scale requires it; measure cache hit ratio and hot-key distribution.


**Further question: How do you prevent short-code collisions?**

Use a database uniqueness constraint as the final authority. Generate codes with sufficient entropy or allocate from a sequence/ID encoding, retry only on a uniqueness conflict, and rate-limit creation. Do not rely solely on a prior existence check because concurrent requests can race.


## Design an inventory or reservation service

Clarify whether oversell is allowed, reservation expiry, cancellation, partial fulfilment, stock ownership and consistency requirements. Model available/reserved/committed quantities and reservation state transitions. Use atomic conditional updates such as decrement only when available quantity is sufficient, or lock the inventory row for the short transaction. Add constraints preventing negative quantities where possible.

A reservation has an idempotent command ID, expiry and state. Expiry workers must be safe under duplicate execution; use compare-and-set state transitions and fencing/leases if distributed. Publish reservation events through outbox. Reconcile reservations and stock movements; do not rely on cache as the source of truth for inventory correctness.


**Further question: How do you prevent overselling under concurrent reservations?**

Use an atomic conditional update or row lock inside a transaction, with a uniqueness/idempotency key for the reservation command. Record expiry and release transitions explicitly, and test concurrent requests against the database rather than relying on application memory locks.


## Design a high-throughput read API with caching

Clarify freshness tolerance, hot-key distribution, tenant isolation, invalidation and cache failure behaviour. Use cache-aside for read-heavy data: check cache, load source on miss, populate with bounded TTL. Prevent stampedes using request coalescing/short locks, jittered TTLs or stale-while-revalidate where safe. Cache keys must include tenant/security dimensions; otherwise data can leak across tenants.

Write paths must define invalidation/update ordering. Cache invalidation is hard because concurrent writes and delayed events can repopulate stale values. Use versioned keys or event-driven invalidation where appropriate. Decide fail-open versus fail-closed based on correctness and downstream capacity. Monitor hit ratio, miss latency, evictions, hot keys, stale reads and Redis saturation.


**Further question: How do you prevent cache stampedes and stale data?**

Coalesce concurrent loads for the same key, use bounded refresh concurrency and jittered TTLs, and invalidate or version entries after authoritative writes. Define acceptable staleness and fallback behaviour when the cache is unavailable; never treat cache state as the source of truth for financial invariants.


## Capacity planning and bottleneck analysis

Estimate average and peak requests per second, payload size, read/write mix, fan-out, retention, data growth, cache hit ratio, queue backlog and external provider limits. Convert request rate into concurrency using Little's Law (L = λW) as a starting point, then validate with load tests. For database pools, account for query duration and database's useful concurrency; do not set pool size equal to every web thread.

Identify the actual bottleneck from saturation metrics: CPU, memory/GC, connection pools, locks, disk I/O, network, queue lag or downstream rate limits. Scale the constrained resource or reduce work; horizontal replicas do not solve a single-writer DB bottleneck or hot partition.


**Further question: What is the first bottleneck you expect after horizontally scaling stateless APIs?**

Often a shared dependency—database connections/locks, cache, message broker, or a downstream service—becomes the limit. Measure throughput, saturation and tail latency across the full request path; adding API replicas can increase pressure on the constrained dependency rather than increase end-to-end capacity.



## What is the CAP theorem?

The CAP theorem describes a trade-off during a network partition in a distributed data system: a system cannot guarantee both linearizable consistency and availability for every request while the partition persists. A consistency-oriented choice may reject or delay some requests rather than return potentially stale data; an availability-oriented choice may respond while allowing replicas to diverge temporarily.

CAP is specifically about behaviour under partition, not a general claim that every database chooses only two of three qualities at all times. Real systems make different choices by operation, consistency level, topology and failure mode. Discuss the exact read/write semantics and recovery behaviour rather than labeling a product simply CP or AP.

**Further question: Does CAP mean a system can only ever have two of consistency, availability and partition tolerance?**

No. Network partitions are a failure condition that distributed systems must handle; when no partition exists, systems can often provide both consistency and availability. The theorem concerns the unavoidable choice during a partition under its formal assumptions.

**Further question: Is eventual consistency the same as weak consistency?**

Eventual consistency is a specific convergence guarantee: if updates stop and communication/recovery continues, replicas eventually converge. Other weak consistency models provide different guarantees. State read-your-writes, monotonic reads, causal ordering or convergence properties explicitly when they matter.

## Architecture trade-offs: modular monolith versus microservices

A modular monolith keeps deployment and transaction boundaries simple while enforcing module ownership and dependency rules. Microservices offer independent deployment/scaling and fault isolation, but add network failure, distributed data ownership, versioning, observability, security and operational overhead.

Split when domain boundaries, team ownership, scaling or deployment cadence justify the cost—not because microservices are fashionable. A modular monolith can preserve clear bounded contexts and later extract a service if a real need emerges.


**Further question: What operational capability must exist before splitting a module into a microservice?**

You need independent deployment and rollback, service ownership/on-call, automated build and security controls, observability and tracing, API/event contracts, secrets/network policy, capacity management and distributed failure handling. Without these, a split adds network and operational failure modes without delivering genuine autonomy.


## System design interview evaluation checklist

- State functional requirements, exclusions and assumptions.
- Quantify latency, throughput, availability, durability, consistency, security and cost.
- Identify source of truth, aggregate/data ownership and transaction boundaries.
- Define APIs/events, idempotency and versioning.
- Walk through success and partial-failure paths.
- Explain concurrency control and data integrity.
- Discuss caching, partitioning, backpressure and scaling limits.
- Cover authentication, authorization, secrets and data protection.
- Define logs, metrics, traces, SLOs, alerts, recovery and reconciliation.
- Compare at least one simpler alternative and explain why the chosen design is justified.


**Further question: How do you define SLOs and error budgets for a business-critical API?**

Choose user-visible indicators such as successful request ratio and latency percentiles over a defined window. Set targets based on business impact and measured capability; the error budget is the tolerated unreliability. Use burn-rate alerts and let budget consumption inform release risk and reliability investment.

