# Interview Frequency Priorities and Production Scenarios

This guide provides general-public revision priorities and synthetic production-scenario practice for 12 technical topics. Its general questions and scenarios are not derived from any candidate's resume, personal profile, employment history, private interview transcript or prior conversation. Use the [public research register](PUBLIC_RESEARCH_SOURCES.md) for source hierarchy and curation policy.

## Priority labels

These are qualitative learning priorities, not measured interview frequencies, employer-specific predictions or guarantees.

- **Foundational / high-value** — core engineering concepts with broad applicability and significant correctness impact.
- **Important** — concepts commonly needed to implement, troubleshoot or operate enterprise backend systems.
- **Role/depth dependent** — advanced material whose relevance depends on platform, architecture, cloud, performance or specialist responsibilities.

No private transcript count, personal interview history or anecdotal candidate data is used to assign these labels. The labels reflect technical criticality, prerequisite value and breadth of role-level responsibility.

## Priority map

| Main topic | Priority | High-yield areas |
|---|---|---|
| 1. Java Core and OOP | **Foundational / high-value** | OOP, immutability, equals/hashCode, String, exceptions, Java 17 records/sealed types |
| 2. Collections | **Foundational / high-value** | HashMap internals, collisions/tree bins, ArrayList vs LinkedList, ordering, ConcurrentHashMap |
| 3. Concurrency and JVM | **Foundational / high-value** | synchronized vs Lock, volatile/atomicity, happens-before, pools, deadlocks; then GC/JMM/virtual threads |
| 4. Streams and Functional Java | **Important** | map/filter/reduce, collectors, grouping/partitioning, ordering, parallel-stream hazards |
| 5. Spring Framework and Boot | **Foundational / high-value** | DI/lifecycle, AOP proxies, @Transactional, propagation, scopes, validation, exception mapping |
| 6. JPA, Hibernate and SQL | **Foundational / high-value** | N+1, fetch strategies, transactions/isolation, locking, indexes/query plans |
| 7. Microservices and Distributed Systems | **Foundational / high-value** | boundaries, sync vs async, retries/timeouts, circuit breakers, idempotency, Saga/outbox |
| 8. Messaging and Kafka | **Important** | partitions/ordering, consumer groups/offsets, duplicates, retries/DLT, delivery semantics |
| 9. Application Security | **Important** | authentication/authorization, JWT, OAuth2/OIDC, CSRF/CORS, resource-level access |
| 10. DevOps and Cloud | **Important** | Docker, Kubernetes probes/resources, CI/CD, secrets/config, observability |
| 11. System Design | **Senior-level core competency** | requirements, APIs, data model, capacity, consistency, failure modes, security, SLOs |
| 12. Coding and DSA | **Foundational / high-value** | arrays/strings/maps, sorting/searching, complexity, edge cases; then concurrency/rate limiter |

## Topic-by-topic scenario practice

### 1. Java Core and OOP
**Priority: Foundational / high-value**

**Scenario 1 — Mutable account identifier used as a HashMap key**

A service stores AccountKey objects in a HashMap. A key's account reference changes after insertion. Later, get(key) returns null even though the entry appears in a map dump. Diagnose and fix it.

**Answer guidance:** HashMap chooses a bucket using the key hash at insertion and checks equality within that bucket. Mutating fields used by hashCode/equals changes the lookup hash and breaks reachability. Make key types immutable; use stable identifiers such as validated records with immutable components; avoid mutable entities as keys. Rebuild a map if mutable keys were already inserted. Explain equals/hashCode consistency and collisions.

**Scenario 2 — Extensible payment fee calculation**

New payment rails require different fee rules. The current service has a growing if/else chain and every change risks regression.

**Answer guidance:** Separate the stable contract from variable algorithms with Strategy; select implementations through a registry/factory; validate unknown rail codes; keep strategies stateless/thread-safe; make currency and rounding rules explicit with BigDecimal; test each strategy and selection. Discuss when a simple switch is clearer than a pattern.

### 2. Collections Framework
**Priority: Foundational / high-value**

**Scenario 1 — HashMap latency spikes with poor hash distribution**

A batch job processes millions of synthetic transaction keys. Profiling shows heavy time in HashMap operations and many collisions.

**Answer guidance:** Explain hash spreading, bucket indexing, collision chains, tree bins in modern JDKs, resizing/load factor and expected versus worst-case cost. Inspect key hash quality and equality correctness; size the map when cardinality is known; avoid premature tuning. Consider sorting or database grouping when data exceeds heap. Benchmark representative distributions.

**Scenario 2 — Concurrent cache with compound update**

Multiple request threads use containsKey followed by put to load a missing cache entry. Duplicate expensive loads occur under load.

**Answer guidance:** The two operations are not atomic. Use computeIfAbsent or putIfAbsent with a carefully designed loader; keep mapping functions short and avoid recursive map updates. For remote/slow loads, consider single-flight coordination, bounded executors, TTL and failure policy. ConcurrentHashMap makes individual operations safe, not arbitrary workflows.

### 3. Concurrency, JMM and JVM
**Priority: Foundational / high-value**

**Scenario 1 — Intermittent stale shutdown flag**

A worker thread occasionally fails to observe a shutdown flag changed by another thread.

**Answer guidance:** There is a data race without a happens-before edge. Use volatile for a simple independent state flag, or a lock/atomic transition when invariants span fields. Explain volatile visibility and ordering, not compound atomicity. Prefer ExecutorService lifecycle APIs, bounded waits and interruption handling. Do not rely on sleeps as synchronization.

**Scenario 2 — API latency rises after increasing thread-pool size**

A service increases its worker pool from 50 to 500, but throughput falls and database timeouts rise.

**Answer guidance:** More threads can increase context switching and queueing while oversubscribing the connection pool/downstream capacity. Measure active threads, queue depth, rejections, CPU, GC, connection acquisition latency and downstream saturation. Bound concurrency/queues, apply backpressure and align pool sizes with measured bottlenecks. Virtual threads reduce thread cost for blocking workloads but do not create more database connections.

### 4. Streams and Functional Java
**Priority: Important**

**Scenario 1 — Parallel stream causes inconsistent report totals**

A developer uses parallelStream().forEach with a shared mutable total. Results vary between runs.

**Answer guidance:** Shared mutable state is raced; parallel execution does not make side effects safe. Use reduction/collectors with associative, stateless operations, or an explicit concurrency-safe accumulator. For money use BigDecimal with defined scale/rounding. Verify collector characteristics and ordering requirements. Parallelism may be slower for small inputs or blocking I/O.

**Scenario 2 — Millions of rows grouped and sorted in memory**

A report groups millions of transaction rows by customer and sorts each group.

**Answer guidance:** Estimate cardinality and memory. groupingBy retains grouped data and sorting costs sum of group sort costs, worst-case O(n log n). Push filtering/aggregation/order to SQL where appropriate, stream pages with stable ordering, or use partitioned batch processing. Stream laziness does not make terminal collect memory-free.

### 5. Spring Framework and Spring Boot
**Priority: Foundational / high-value**

**Scenario 1 — @Transactional does not apply to an internal method call**

A public method calls another method in the same bean annotated with REQUIRES_NEW. The expected new transaction is not created.

**Answer guidance:** In proxy-based Spring AOP, self-invocation bypasses the proxy. Move the transactional operation to another bean or deliberately establish a proxy boundary; avoid relying on private/final method interception. Explain transaction manager participation, propagation, rollback rules and connection usage. Test with the real application context. REQUIRES_NEW can commit independently and consume another connection.

**Scenario 2 — Production startup fails with a circular dependency**

Service A injects B and B injects A through constructors after a refactor.

**Answer guidance:** The dependency graph has no valid construction order. Extract a third collaborator, invert a dependency through a port/event, or move orchestration to an application service. @Lazy/ObjectProvider can defer resolution but may hide the design problem. Add context tests and preserve transaction/event boundaries.

### 6. JPA, Hibernate and SQL
**Priority: Foundational / high-value**

**Scenario 1 — Endpoint slows as returned account count grows**

A page loads 50 accounts and then issues hundreds of additional queries for transactions and customer details.

**Answer guidance:** Diagnose N+1 using SQL logs/APM and query counts. Choose targeted fetch join, entity graph, DTO projection or batch fetching based on cardinality and pagination. Avoid multiple to-many fetch joins because of row multiplication and pagination issues. Add indexes based on predicates and validate the execution plan.

**Scenario 2 — Concurrent transfers overdraw one account**

Two requests read the same balance and both approve a debit that individually appears valid.

**Answer guidance:** A read-check-write sequence is unsafe without concurrency control. Options include optimistic locking with @Version and retry, pessimistic row locking, or an atomic conditional update where balance >= amount with affected-row validation. Keep ledger postings atomic and balanced; enforce idempotency; define lock ordering and deadlock retry policy. Explain isolation limits and test concurrent transactions against the target database.

### 7. Microservices and Distributed Systems
**Priority: Foundational / high-value**

**Scenario 1 — Client times out after transfer command was accepted**

The client retries because it received no response. The first transfer may already have committed.

**Answer guidance:** Timeout means outcome unknown, not necessarily failure. Require an idempotency key scoped to caller/operation; persist request identity and outcome atomically with the business change; return the prior result for duplicates. Retry only safe/idempotent operations. Provide status lookup for uncertain outcomes and define key retention/reuse semantics.

**Scenario 2 — Downstream slowness causes cascading outage**

A payment API synchronously calls identity, limits and notification services. One dependency degrades.

**Answer guidance:** Set end-to-end deadlines and per-hop timeouts; use bounded concurrency, bulkheads, circuit breakers and load shedding. Retry only transient failures with backoff/jitter and a retry budget. Notifications may be asynchronous if the business contract permits. Propagate trace context and monitor saturation, errors and latency. Explain degraded-mode choices and which checks must fail closed.

### 8. Messaging and Kafka
**Priority: Important**

**Scenario 1 — Consumer commits offset, then crashes before database commit**

On restart, an event is skipped although the business update was not persisted.

**Answer guidance:** Offset and database are separate resources unless coordinated. Prefer process → persist business state and inbox/deduplication record in one DB transaction → commit offset after successful DB commit. A crash before offset commit causes redelivery, handled idempotently. Kafka transactions help Kafka-to-Kafka processing but do not automatically make an external database exactly-once.

**Scenario 2 — Events for one account are processed out of order**

Events arrive concurrently from multiple producers and consumers.

**Answer guidance:** Use a stable partition key such as account ID so related events map to one partition; ordering is per partition, not global. Use sequence/version numbers and reject, buffer or reconcile gaps. Understand partition-count changes and key remapping. Keep consumers idempotent and monitor lag/rebalances.

### 9. Application Security
**Priority: Important**

**Scenario 1 — JWT accepted although issued for another API**

A service validates only the JWT signature and expiry.

**Answer guidance:** Validate issuer, audience, signature using trusted key material, allowed algorithms, expiry/not-before and required scopes/claims. Map authorities safely and perform resource-level authorization (tenant/account ownership), not only role checks. Handle key rotation/JWKS refresh and clock skew. Never trust client-supplied identity headers or log raw tokens.

**Scenario 2 — Browser transfer API disables CSRF because it is stateless**

The application uses cookies for authentication but has disabled CSRF globally.

**Answer guidance:** CSRF depends on ambient credentials automatically attached by the browser, not merely server-side sessions. Cookie-authenticated browser flows need CSRF protection and appropriate SameSite/Secure/HttpOnly policy. Explicit bearer tokens in Authorization have a different threat model, but XSS/token storage risks remain. Define CORS separately; CORS is not CSRF protection.

### 10. DevOps and Cloud Platform
**Priority: Important**

**Scenario 1 — Container is OOMKilled in Kubernetes**

The same JAR runs locally but restarts under production-like memory limits.

**Answer guidance:** JVM heap is only part of container memory: metaspace, code cache, direct buffers, thread stacks and native allocations also count. Inspect pod events, limits, JVM flags, heap/GC metrics and memory profiles. Set heap headroom; inspect thread counts/direct memory; use graceful shutdown and realistic load tests. Do not raise limits without understanding capacity.

**Scenario 2 — Deployment passes CI but fails readiness after rollout**

The process starts, but Kubernetes keeps the pod out of service.

**Answer guidance:** Separate startup, readiness and liveness semantics. Readiness reflects ability to serve; liveness should detect a stuck process, not temporary dependency loss; startup probes protect slow initialization. Inspect events/logs, probe path/port, startup duration, dependency policy and resource throttling. Use rolling safeguards, backward-compatible DB migrations, graceful termination and rollback criteria.

### 11. System Design
**Priority: Senior-level core competency**

**Scenario 1 — Design a high-volume money transfer platform**

Support transfers, safe retries, auditability, concurrent debits, downstream notifications and reconciliation.

**Answer guidance:** Clarify throughput/latency/availability and consistency. Define API/idempotency contract, account/ledger model, double-entry balanced postings, transaction boundary, concurrency strategy and unique constraints. Use an outbox for reliable event publication; consumers use inbox/idempotency. Add authorization, encryption, audit, observability, capacity estimates, partitioning, disaster recovery and reconciliation. Explain why ledger is source of truth and how projections rebuild.

**Scenario 2 — Design notification delivery under burst traffic**

A business event triggers email/SMS/push; providers throttle or fail.

**Answer guidance:** Separate event acceptance from delivery; use durable queues, per-channel workers, provider adapters, bounded retries/backoff, DLQ and replay controls. Define deduplication, ordering, preferences, consent, rate limits and provider failover. Track accepted/sent/delivered/failed states without promising exactly-once external delivery. Protect PII and monitor queue age/provider errors.

### 12. Coding and DSA
**Priority: Foundational / high-value**

**Scenario 1 — Find top K frequent transaction codes in a large file**

The input is too large to sort every distinct code repeatedly.

**Answer guidance:** Count frequencies in O(n) expected time and O(u) space for u unique keys; maintain a size-k min-heap for O(u log k) selection. If u exceeds memory, discuss partitioning/external aggregation or approximate heavy-hitter algorithms with explicit accuracy trade-offs. Define deterministic ties; handle k <= 0, k > u and empty input.

**Scenario 2 — Thread-safe rate limiter across application instances**

An in-memory token bucket works on one JVM but users exceed quota when requests hit multiple pods.

**Answer guidance:** Local synchronized state is per process. Use a shared atomic store/script or dedicated gateway/limiter with atomic token updates and server-side time; define key dimensions, refill math, burst capacity and TTL. Handle Redis outage policy, clock source, hot keys, latency and fairness. Explain token bucket versus sliding window and test concurrent updates across instances.

## Suggested revision order

1. Master the Foundational / high-value concepts and explain one failure mode for each.
2. Practise the two scenarios per topic aloud: state assumptions and invariants, explain the design, then cover failure/recovery and trade-offs.
3. Move to Important and specialist areas relevant to the job description.
4. Separate what you personally implemented from what you understand conceptually. Never convert a general scenario into a claim about personal production experience.
