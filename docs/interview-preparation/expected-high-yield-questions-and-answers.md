# Expected High-Yield Senior Java Interview Questions and Model Answers

**Evidence label:** General-public / research-curated preparation. Questions are developed from public technical specifications, official framework/vendor documentation, recognized engineering standards and broad role-level competencies. No candidate-specific resume, profile, employment history, private transcript or prior conversation is used. See the [public research register](PUBLIC_RESEARCH_SOURCES.md).  
**Priority labels:** Qualitative learning priorities, not measured interview frequency or employer-specific predictions. Labels reflect technical criticality, prerequisite value and the breadth of senior engineering responsibility.

## How the model answers are written

The seven-dimension [answer quality guide](../TECHNICAL_ANSWER_FRAMEWORK.md) is an internal writing control, not a visible response format. Each answer is written as a natural, connected interview response. A complete answer weaves together concept, internal execution, implementation, correctness and failures, alternatives, operational/security/scaling concerns and senior-level judgement. Coding answers additionally explain intuition, DSA pattern, formula, invariant, dry run, optimized Java 17 implementation, complexity, edge/overflow handling and alternatives. Java 17 is the repository baseline; label Java 21-only features.

---

## 1. Java Core and OOP

### Q1. How do you design an immutable class that contains mutable fields?

**Priority: Very high**

- **What:** An immutable object cannot have its observable state changed after construction. Immutability simplifies reasoning, sharing and use as a value/key.
- **How:** Make the class final (or tightly control inheritance), fields private/final, validate constructor inputs, expose no mutators, defensively copy mutable inputs and outputs. Prefer immutable value types such as Instant and immutable collection snapshots. A record is only shallowly immutable.
- **Used:** Money, identifiers, configuration snapshots, command objects and map keys.
- **Correctness / complexity:** Construction is O(size of copied state); accessors are O(1) unless they copy. Defensive copies prevent callers from mutating internal state. Nested mutable elements require deep copying or immutable element types.
- **Trade-offs:** Copying costs allocation and memory. Persistent collections or ownership transfer may be better for large structures.
- **Operations:** Immutability reduces synchronization needs but does not make referenced external resources thread-safe. Do not include secrets in toString or generated record output.

### Q2. Explain equals() and hashCode() and why mutable HashMap keys are dangerous.

**Priority: Very high**

- **What:** equals defines logical equality; hashCode maps equal objects to the same hash bucket family.
- **How:** HashMap spreads the hash and selects a bucket; it then checks stored hashes and equality. Collisions share a bucket; modern JDK implementations can treeify eligible heavily-collided bins.
- **Used:** Stable value objects, deduplication, caches and grouping.
- **Correctness / complexity:** Equal objects must have equal hashes; hash must remain stable while used as a key. Expected get/put is O(1), with collision-dependent worst cases. Mutating fields used by equals/hashCode can make an entry unreachable by normal lookup.
- **Trade-offs:** Identity equality is appropriate for entity lifecycle in some models; value equality is appropriate for value objects. Do not use mutable ORM entities as keys without a deliberate stable-key strategy.
- **Operations:** Use immutable keys, test equality symmetry/transitivity and hash consistency, and profile key distribution before tuning capacity/load factor.

## 2. Collections

### Q3. How does HashMap work internally in Java 17?

**Priority: Very high**

- **What:** HashMap is a hash-table map optimized for expected constant-time key lookup.
- **How:** It computes/spreads hashCode, indexes a power-of-two table, compares hash and equals within a bucket, and resizes when threshold is crossed. Collisions use linked nodes and can become tree bins under implementation conditions.
- **Used:** In-memory indexes, grouping, deduplication and request-local lookup.
- **Correctness / complexity:** Expected O(1) get/put under a reasonable hash distribution; resize is O(n) work for that operation and amortized across inserts. Null key/value are allowed; iteration order is not guaranteed.
- **Trade-offs:** TreeMap gives ordered O(log n); LinkedHashMap adds predictable encounter/access order; ConcurrentHashMap supports concurrent operations but not null keys/values.
- **Operations:** Size maps based on realistic cardinality when useful, use immutable keys, avoid adversarial user-controlled hash keys, and move oversized datasets to a database/streaming design.

### Q4. How does ConcurrentHashMap provide thread safety, and what does it not guarantee?

**Priority: Very high**

- **What:** ConcurrentHashMap supports concurrent access without locking the entire map for every operation.
- **How:** Modern implementations use volatile/CAS techniques for table initialization and empty-bin insertion, and synchronize at bin level for contended updates; resizing coordinates participating threads. Exact internals are JDK-version-specific.
- **Used:** Shared in-memory registries, counters by key and caches with short computations.
- **Correctness / complexity:** Individual map operations are thread-safe; compound contains-then-put workflows are not atomic. computeIfAbsent/putIfAbsent can make specific transitions atomic. Iterators are weakly consistent.
- **Trade-offs:** ConcurrentHashMap is not a distributed cache and cannot make slow remote loading safe by itself. Mapping functions should be short and must avoid recursive updates to the same map.
- **Operations:** Bound cardinality, avoid blocking inside mapping functions, instrument contention/load latency, and use single-flight/bulkhead patterns for expensive remote loads.

## 3. Concurrency and JVM

### Q5. Compare volatile, AtomicInteger and synchronized.

**Priority: Very high**

- **What:** They solve different concurrency problems: visibility/order, atomic state transitions and compound critical sections.
- **How:** volatile reads/writes establish visibility and happens-before ordering; AtomicInteger uses atomic read-modify-write operations (typically CAS); synchronized provides mutual exclusion and visibility on monitor release/acquire.
- **Used:** volatile for a simple independent state flag; atomics for counters/state transitions; locks for invariants spanning multiple fields.
- **Correctness / complexity:** volatile increment is not atomic. Atomic increment is atomic for one variable but does not protect related state. Lock-protected operations are correct only when all relevant access follows the same lock protocol.
- **Trade-offs:** CAS can retry under contention; locks can block but express larger invariants more clearly. LongAdder scales highly contended metrics but does not provide an exact instantaneous snapshot.
- **Operations:** Handle interruption, lock ordering and timeouts; measure contention; do not use sleeps as synchronization.

### Q6. Why can increasing a thread pool reduce throughput? How do virtual threads change the decision?

**Priority: Very high**

- **What:** Concurrency must be bounded by the capacity of CPU, database pools and downstream services, not by the number of available threads.
- **How:** Excess threads increase context switching, queueing and resource contention. Virtual threads make blocking tasks cheaper in thread-memory terms but do not create more database connections or downstream capacity.
- **Used:** Choose CPU-bound pool sizes near measured CPU capacity; use bounded worker pools or virtual threads for suitable blocking workloads while retaining downstream bulkheads.
- **Correctness / complexity:** Throughput is constrained by the slowest resource. Little's Law (L = λW) relates average in-flight work to throughput and latency; it is a sizing aid, not a target to maximize blindly.
- **Trade-offs:** Fixed pools are predictable; virtual threads simplify blocking code but require careful pinning/resource review and bounded external concurrency.
- **Operations:** Monitor active threads, queue depth, rejection count, CPU, GC, connection acquisition latency and downstream saturation. Java 21 virtual threads are not available in Java 17.

## 4. Streams and Functional Java

### Q7. What is the difference between map(), flatMap() and reduce()?

**Priority: High**

- **What:** map transforms one element to one element; flatMap transforms one element to a stream of zero or more elements and flattens; reduce combines elements into one result.
- **How:** Intermediate operations are lazy; terminal operations trigger traversal. Stateless operations can process elements independently, while stateful operations such as sorted/distinct may buffer or retain state.
- **Used:** map for DTO conversion, flatMap for nested collections/optional values, reduce for associative aggregation; collectors are usually clearer for grouping.
- **Correctness / complexity:** A single map/filter pass is O(n); sorting is generally O(n log n). Parallel reduction requires associative, side-effect-safe combiners and correct identity values.
- **Trade-offs:** Imperative loops may be clearer for complex control flow or early exits. Streams can allocate intermediate objects and obscure debugging.
- **Operations:** Avoid side effects and shared mutable accumulators; do not assume parallelStream improves latency; benchmark realistic workloads.

### Q8. How do groupingBy(), partitioningBy() and concurrent collectors differ?

**Priority: High**

- **What:** groupingBy partitions into arbitrary keys; partitioningBy creates exactly two boolean groups; concurrent grouping supports parallel accumulation under collector-specific rules.
- **How:** Collectors provide supplier, accumulator, combiner and finisher functions. Parallel streams combine partial containers; downstream collectors define the result shape.
- **Used:** Department totals, transaction classifications and reporting aggregates.
- **Correctness / complexity:** Usually O(n) expected grouping plus downstream work; memory O(number of groups + retained values). Mutable shared state outside the collector can race.
- **Trade-offs:** groupingByConcurrent may trade encounter ordering for concurrent accumulation; database GROUP BY may be better for large persisted datasets.
- **Operations:** Define null-key policy, numeric precision and rounding. Use BigDecimal for money; avoid assuming a collector is concurrent unless its characteristics and downstream collector support that.

## 5. Spring Framework and Boot

### Q9. How does @Transactional work, and why does self-invocation bypass it?

**Priority: Very high**

- **What:** @Transactional declares transaction boundaries around method execution.
- **How:** Spring commonly applies transaction advice through an AOP proxy. An external call through the proxy is intercepted; a direct this.method() call stays inside the target object and bypasses proxy advice.
- **Used:** Service-layer use cases that must atomically update related database rows.
- **Correctness / complexity:** Transaction correctness depends on proxy entry, transaction manager, propagation, rollback rules and resource participation. Checked exceptions do not trigger rollback by default unless configured.
- **Trade-offs:** Proxy-based declarative transactions are concise; explicit TransactionTemplate can clarify unusual boundaries. AspectJ weaving has different interception semantics.
- **Operations:** Keep transactions short; do not hold DB transactions across slow network calls; inspect connection-pool usage and transaction duration. Test commit/rollback against the actual database.

### Q10. Explain REQUIRED vs REQUIRES_NEW and transaction isolation.

**Priority: Very high**

- **What:** Propagation decides whether work joins or starts a transaction; isolation controls which concurrent database effects a transaction can observe.
- **How:** REQUIRED joins an existing transaction or creates one. REQUIRES_NEW suspends the outer transaction and starts an independent one (with resource/connection implications). Isolation is implemented by the database and its concurrency-control model.
- **Used:** REQUIRED for one atomic business use case; REQUIRES_NEW for independently durable audit/retry state only when the business semantics justify it.
- **Correctness / complexity:** Isolation names do not guarantee identical behaviour across vendors. Non-repeatable reads, phantoms and write skew depend on engine/isolation. Optimistic version checks detect conflicting writes.
- **Trade-offs:** Stronger isolation can increase blocking/retries; REQUIRES_NEW can commit even when the outer transaction rolls back.
- **Operations:** Define lock timeout/deadlock retry policy, monitor pool exhaustion and test concurrency with the production database engine, not only H2.

## 6. JPA, Hibernate and SQL

### Q11. What causes the N+1 query problem, and how do you fix it?

**Priority: Very high**

- **What:** N+1 occurs when one query loads a parent set and later triggers one additional query per parent for related data.
- **How:** ORM proxies/collections may lazily fetch on access; iterating across parents triggers repeated SQL.
- **Used:** Account/customer/transaction list APIs and reporting screens.
- **Correctness / complexity:** Query count can grow from 1 to 1+N; latency and DB load grow with result size. Fixes include fetch joins, entity graphs, batch fetching or DTO projections, selected according to pagination/cardinality.
- **Trade-offs:** Fetch joins on multiple collections can multiply rows and break pagination; eager loading everywhere can over-fetch.
- **Operations:** Capture SQL and query counts, inspect execution plans, measure rows/bytes and pool wait time. Add regression tests that assert bounded query counts.

### Q12. Compare optimistic and pessimistic locking.

**Priority: Very high**

- **What:** Optimistic locking detects conflicts at write time; pessimistic locking acquires database locks to prevent competing modifications.
- **How:** JPA @Version adds a version predicate to updates; a stale update affects zero rows and becomes an optimistic-lock exception. Pessimistic modes issue database locking reads such as SELECT ... FOR UPDATE where supported.
- **Used:** Optimistic for low-contention profile/catalog updates; pessimistic for short, high-contention critical sections where waiting is preferable to repeated retries.
- **Correctness / complexity:** Optimistic retry cost grows with conflict rate; pessimistic lock duration and deadlock risk grow with contention. All writers must respect the same invariant and transaction boundaries.
- **Trade-offs:** Optimistic locking scales well under low contention; pessimistic locking may be safer under hot-row contention but reduces concurrency.
- **Operations:** Keep transactions short, lock rows in consistent order, set lock timeouts, monitor deadlocks and retry only idempotent operations.

## 7. Microservices and Distributed Systems

### Q13. Explain timeout, retry, circuit breaker and bulkhead as one resilience strategy.

**Priority: Very high**

- **What:** These controls bound failure propagation across service calls.
- **How:** Timeout bounds waiting; retry repeats selected transient failures; circuit breaker temporarily stops calls after failure thresholds; bulkhead limits concurrent resource consumption.
- **Used:** Calling a payment-risk or notification dependency from a service.
- **Correctness / complexity:** Retry amplification can multiply load; retries require idempotency and a total deadline. Backoff with jitter reduces synchronized retry storms. A circuit breaker is not a substitute for a timeout.
- **Trade-offs:** Fail-fast improves isolation but may reduce availability when dependencies are briefly unhealthy; fallback may return stale or degraded data.
- **Operations:** Measure timeout/retry/breaker state, queue depth and dependency latency. Set per-hop budgets under an end-to-end deadline; classify retryable errors and avoid retrying business rejections.

### Q14. What is the transactional outbox, and how does it help with Saga workflows?

**Priority: Very high**

- **What:** The outbox atomically persists a business state change and the event to publish, avoiding a dual-write gap between database and broker.
- **How:** Write business rows and an outbox row in one DB transaction. A publisher claims pending rows, publishes, and records acknowledgement; consumers deduplicate with an inbox/idempotency key. Saga coordinates local transactions and compensating actions across services.
- **Used:** Transfer lifecycle, ledger events, order/payment workflows and notifications.
- **Correctness / complexity:** Delivery is typically at least once; duplicate-safe consumer effects are required. Claim/lease fencing prevents stale workers from acknowledging another worker's lease. Outbox insertion must verify the intended business row changed.
- **Trade-offs:** Adds tables, polling/CDC, retention and replay operations. It does not create a global ACID transaction or guarantee exactly-once side effects in arbitrary external systems.
- **Operations:** Monitor oldest pending age, retries, poison events, DLQ/replay, lease expiry and reconciliation. Version event schemas and protect replay operations.

## 8. Messaging and Kafka

### Q15. How do Kafka partitions, keys and consumer groups affect ordering and scaling?

**Priority: Very high**

- **What:** A partition is Kafka's ordered append log; a consumer group distributes partitions among its active consumers.
- **How:** A record key normally determines partition placement under the configured partitioner. Ordering is guaranteed within a partition, not across the topic. Group membership changes trigger partition assignment/rebalancing.
- **Used:** Preserve per-account or per-aggregate event order by using a stable aggregate key.
- **Correctness / complexity:** Maximum active consumer parallelism in one group is bounded by partition count. More partitions increase potential parallelism but also metadata, file and rebalance overhead.
- **Trade-offs:** Hot keys create partition skew; increasing partition count can change key-to-partition mapping and ordering expectations for future records.
- **Operations:** Monitor consumer lag, rebalance frequency, partition skew, broker health and processing latency. Keep handlers bounded and commit offsets only after durable processing.

### Q16. What does exactly-once mean in Kafka, and how do you handle duplicate consumer delivery?

**Priority: Very high**

- **What:** Exactly-once is scoped to a defined Kafka processing transaction; it is not a universal guarantee that an external side effect happens once.
- **How:** Idempotent producer and Kafka transactions can atomically write output records and consumed offsets in Kafka. For DB effects, use an inbox/deduplication key and commit the DB effect plus inbox record atomically.
- **Used:** Event-driven ledger projections, order state and notification scheduling.
- **Correctness / complexity:** At-least-once delivery can replay after a crash between DB commit and offset commit. A unique constraint on event identity makes duplicate effects rejectable; business idempotency must include the right aggregate/version semantics.
- **Trade-offs:** Transactions and deduplication add latency/state; end-to-end exactly-once across Kafka, SQL and external APIs requires a protocol, not a broker flag.
- **Operations:** Monitor retries, duplicates, DLQ, lag and schema failures; make replay safe and auditable.

## 9. Application Security

### Q17. Explain JWT, OAuth2 and OIDC. Are they interchangeable?

**Priority: Very high**

- **What:** JWT is a token format; OAuth2 is an authorization framework; OIDC adds an identity layer on OAuth2.
- **How:** A resource server validates token signature, issuer, audience, expiry and required claims/scopes. OIDC ID tokens describe authentication to a client; access tokens authorize API access.
- **Used:** Secure API access with delegated authorization and service/user identity.
- **Correctness / complexity:** Signature verification alone is insufficient; algorithm/key selection and claim validation matter. JWTs are usually self-contained and do not automatically support immediate revocation.
- **Trade-offs:** Opaque tokens with introspection simplify central revocation but add network dependency; JWT reduces lookup but needs key rotation and revocation strategy.
- **Operations:** TLS, key rotation, short token lifetime, secure refresh-token storage, audience/scope checks, clock-skew policy and secret-free logs.

### Q18. Explain CORS vs CSRF and how authorization should be enforced.

**Priority: High**

- **What:** CORS is a browser cross-origin access policy; CSRF exploits ambient browser credentials; authorization decides whether a principal may perform an action on a resource.
- **How:** CORS response headers control browser script access. CSRF defenses use SameSite cookies and/or anti-CSRF tokens for cookie-authenticated flows. Authorization checks identity, permission and resource ownership at the server.
- **Used:** Browser SPA, cookie-based session and API security.
- **Correctness / complexity:** CORS is not authentication and does not stop non-browser clients. Authentication does not imply access to every account or tenant.
- **Trade-offs:** Bearer tokens in Authorization headers change CSRF exposure but introduce XSS/token-storage risks; cookie sessions need CSRF defenses.
- **Operations:** Default-deny origins/methods/headers, validate tenant/resource ownership, rate-limit sensitive operations and test negative authorization paths.

## 10. DevOps and Cloud

### Q19. What makes a production-quality Docker image for a Java service?

**Priority: High**

- **What:** A container image packages an application and its runtime dependencies reproducibly.
- **How:** Use a multi-stage build, pinned base image, minimal runtime, non-root user, explicit JVM/container memory settings and immutable artifact promotion.
- **Used:** Consistent local/CI runtime for a Spring Boot service.
- **Correctness / complexity:** Image size affects pull/start time; build caching affects CI time. Smaller is not automatically safer if required CA certificates, timezone data or diagnostics are missing.
- **Trade-offs:** JRE/distroless images reduce attack surface but make live debugging harder; retain debug symbols/artifacts separately.
- **Operations:** Scan OS and application dependencies, generate SBOM, sign/promote immutable digests, avoid secrets in layers and configure graceful shutdown.

### Q20. Explain Kubernetes readiness, liveness and startup probes.

**Priority: High**

- **What:** Probes tell Kubernetes whether a container has started, should be restarted, or should receive traffic.
- **How:** Startup probe protects slow initialization; readiness gates endpoint traffic; liveness detects a process that should be restarted.
- **Used:** Spring Boot startup, dependency warmup and controlled traffic admission.
- **Correctness / complexity:** A liveness probe that depends on a transient database outage can restart every replica and amplify an incident. Probe intervals/timeouts determine detection delay and load.
- **Trade-offs:** Readiness may remove an instance during a dependency outage; liveness should usually test local process health, not every downstream dependency.
- **Operations:** Set resource requests/limits, termination grace period, preStop/drain behaviour, PodDisruptionBudget and rollout maxUnavailable/maxSurge. Monitor restarts and readiness flapping.

## 11. System Design

### Q21. Design a distributed rate limiter for a multi-instance API.

**Priority: Very high for Senior/Lead/Architect**

- **What:** Enforce quotas across instances while allowing controlled bursts and protecting downstream capacity.
- **How:** Choose token bucket or sliding-window semantics. Use an atomic Redis script or gateway-native limiter to update shared state; key by authenticated tenant/principal and route policy.
- **Used:** Per-tenant API quotas and protection of expensive operations.
- **Correctness / complexity:** Atomic read-modify-write is essential across replicas. Token bucket O(1) state per key; sliding log costs O(number of retained events). Define clock source, key TTL and precision.
- **Trade-offs:** Redis centralizes decisions but adds latency and a dependency; local limits are faster but multiply effective quota by instance count. Decide fail-open vs fail-closed by endpoint risk.
- **Operations:** Bound key cardinality, protect Redis, monitor allowed/rejected rates and latency, set fallback policy, and avoid exposing tenant identifiers in logs.

### Q22. Design a high-volume internal transfer service.

**Priority: Very high for Senior/Lead/Architect**

- **What:** Accept transfer commands while preserving monetary correctness, duplicate safety and an auditable lifecycle.
- **How:** Authenticate/authorize, validate command, reserve idempotency key, enforce account/ledger invariants in a database transaction, persist transfer and balanced ledger entries, and write an outbox event atomically. Publish asynchronously; consumers use inbox deduplication.
- **Used:** Internal account-to-account transfer and payment orchestration.
- **Correctness / complexity:** Unique idempotency constraint plus request fingerprint prevents duplicate commands; debit/credit entries balance; concurrency control prevents overspending; event versioning detects gaps. DB transaction cost and hot-account contention dominate algorithmic Big-O.
- **Trade-offs:** Modular monolith can preserve local ACID boundaries; microservices add independent scaling but require Saga/reconciliation and eventual consistency. Do not split ledger invariants across services without a clear protocol.
- **Operations:** SLOs, traces, safe error mapping, audit logs, rate limits, reconciliation, outbox lag, DB lock/deadlock metrics, backup/restore and incident runbooks. Use synthetic data in this learning repository.

## 12. Coding and DSA

### Q23. Explain Two Sum and Subarray Sum Equals K. Why are their HashMap invariants different?

**Priority: Very high**

- **What:** Two Sum finds a pair; Subarray Sum K counts contiguous ranges.
- **How:** Two Sum stores value->index and looks up target-current. Prefix-sum counting stores prefix->frequency and looks up currentPrefix-target.
- **Used:** Complement lookup, duplicate detection and cumulative range analytics.
- **Correctness / complexity:** Both O(n) expected time and O(n) space. Two Sum must look up before inserting to avoid reusing one index; prefix counting seeds 0->1 and counts all earlier prefixes.
- **Trade-offs:** Two pointers can reduce memory for sorted Two Sum; prefix array supports repeated range queries; negative values rule out many simple sliding-window sum approaches.
- **Operations:** Widen arithmetic before subtraction/addition, define duplicates and multiple-answer policy, and test empty, negative and overflow cases.

### Q24. When should you use BFS, DFS, Dijkstra or dynamic programming?

**Priority: High**

- **What:** These solve different structures: BFS shortest unweighted path; DFS exploration; Dijkstra non-negative weighted shortest path; DP overlapping subproblems with an explicit state.
- **How:** BFS uses FIFO queue; DFS uses recursion/stack; Dijkstra relaxes distances using a min-priority queue; DP evaluates state recurrence by memoization/tabulation.
- **Used:** Grid minimum moves, dependency exploration, weighted routing and optimization/counting.
- **Correctness / complexity:** BFS/DFS O(V+E); Dijkstra O((V+E)log V) with adjacency list/binary heap; DP O(states x transitions). Dijkstra requires non-negative weights; recursive DFS can overflow stack; DP needs correct base cases/state.
- **Trade-offs:** Bellman-Ford supports negative edges at O(VE); 0-1 BFS handles weights 0/1; backtracking enumerates all candidates and can be exponential.
- **Operations:** Bound graph/state size, use long distances with overflow guards, avoid recursive depth risk and document whether paths/solutions must be deterministic.

---

## Evidence and maintenance rules

- User-supplied transcript material is isolated in [Interview Master](interview-master.md) and [Transcript-Derived Model Answers](transcript-derived-model-answers.md). It is not used to generate, select, rank, rewrite or validate the general-public questions in this document.
- These prompts are general research-curated questions; do not claim a specific interviewer asked them.
- Qualitative priorities are based on technical criticality and role-level competency coverage, not a statistical survey or guarantee.
- Use [Interview Frequency Priorities and Production Scenarios](interview-frequency-and-scenarios.md) for scenario practice and [Production Scenario Model Answers and Follow-ups](production-scenario-model-answers-and-follow-ups.md) for 24 deeper scenarios plus 48 follow-ups.
- Use [DSA Coding Patterns and Formula Reference](../../learning-academy/dsa/coding-patterns-and-formula-reference.md) for formulae and the 36-task concept map.
- Keep examples Java 17-compatible unless a Java 21-only feature is explicitly labelled. Framework behaviour must be checked against the exact Spring/database version.
