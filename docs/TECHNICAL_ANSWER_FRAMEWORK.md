# CIMPACT — Technical Answer Framework

CIMPACT is the required structure for technical model answers in this repository. It turns a short definition into an explanation that demonstrates implementation knowledge, engineering judgement and production ownership.

## The six layers

1. **C — Concept:** State the concept precisely. Explain the problem it solves, its boundaries and where it belongs in the system.
2. **I — Internal working:** Explain the mechanism and lifecycle. Trace the relevant execution path, data flow, state transitions, JVM behaviour, framework proxy/interceptor behaviour, protocol or broker semantics. Separate specification guarantees from implementation details.
3. **M — Mini implementation:** Show a small, correct Java 17/Spring Boot example or a concrete production-style flow. Explain the important lines and connect the example to a synthetic banking use case. Do not present pseudocode as compilable code.
4. **P — Performance, correctness and complexity:** State time/space complexity when meaningful. Cover invariants, atomicity, consistency, ordering, concurrency, resource bounds, validation and edge cases. Explain what the guarantee does not cover.
5. **A — Alternatives and trade-offs:** Compare realistic alternatives. Explain when each is preferable, what it costs, and why the selected approach fits the stated workload and constraints.
6. **CT — Critical operations and troubleshooting:** Cover configuration, failure modes, timeouts, retries, recovery, security, observability, capacity, deployment/runtime concerns and operational runbooks where relevant.

The mnemonic is **C-I-M-P-A-CT**: Concept, Internal working, Mini implementation, Performance/correctness, Alternatives, Critical operations.

## Required answer shape

For a substantial technical question, use these headings (combine adjacent layers only when the answer is genuinely small):

- **Concept**
- **Internal working**
- **Implementation / production example**
- **Performance, correctness and edge cases**
- **Alternatives and trade-offs**
- **Production operations**
- **Senior follow-ups** (at least two useful probes)

For a short factual question, keep the answer concise but do not omit a material correctness caveat. Do not add artificial complexity analysis or operational sections when they do not apply; explicitly say "not applicable" only when the interviewer is likely to expect the distinction.

## Apply the framework by topic

| Topic | What the answer must emphasize |
|---|---|
| Java language, OOP and APIs | Language/specification guarantees, object lifecycle, mutability, contracts and version differences |
| Collections and algorithms | Data structure, operations, expected/worst-case complexity, memory, ordering, null/duplicate behaviour and iteration semantics |
| Concurrency and JVM | JMM/happens-before, visibility, atomicity, safe publication, contention, deadlocks, thread lifecycle and diagnostics |
| Spring and Spring Boot | Bean lifecycle/scope, proxy boundaries, auto-configuration, transaction boundaries, exception translation and configuration |
| JPA, SQL and persistence | SQL generated, indexes/query plans, transaction isolation, locking, N+1, connection pools, schema and data integrity |
| Microservices and distributed systems | Network failure, deadlines, partial failure, idempotency, consistency, coordination, resilience and service ownership |
| Kafka, RabbitMQ and JMS | Delivery semantics, ordering, acknowledgements, redelivery, deduplication, backpressure, replay, DLQ and broker operations |
| Redis and caching | Cache ownership, key design, TTL/invalidation, stale reads, stampede/hot keys, eviction and cache-outage behaviour |
| Security | Threat model, trust boundaries, authentication vs authorization, least privilege, secrets, input validation and auditability |
| DevOps, cloud and Kubernetes | Scheduling, health probes, resource limits, rollout/rollback, IAM/network boundaries, logs/metrics/traces and cost |
| System design | Requirements, estimates, API/data contracts, architecture, bottlenecks, failure domains, SLOs, capacity and trade-offs |
| Coding and DSA | Correct baseline, algorithm/invariants, Java implementation, complexity, edge cases, tests and alternatives |

## Example: ConcurrentHashMap for immutable reference data

**Concept:** ConcurrentHashMap is a thread-safe map intended for concurrent access. A useful example is a process-local cache of immutable fee-plan metadata. It must not be treated as the authority for a customer's available balance or debit authorization.

**Internal working:** In modern JDKs, reads generally avoid acquiring a map-wide lock. Updates use atomic operations such as CAS where possible and coordinate updates around affected bins under contention; collision-heavy bins can use tree structures. Resizing can be cooperatively performed. Iterators are weakly consistent rather than fail-fast snapshots. These are implementation details; consult the target JDK source/version before relying on exact mechanics.

**Mini implementation (Java 17):**

```java
final class FeePlanCache {
    private final ConcurrentMap<String, FeePlan> plans = new ConcurrentHashMap<>();
    private final FeePlanRepository repository;

    FeePlanCache(FeePlanRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    FeePlan get(String planCode) {
        Objects.requireNonNull(planCode, "planCode");
        return plans.computeIfAbsent(planCode, repository::loadRequired);
    }
}
```

Assume `FeePlan` is immutable and `loadRequired` returns a non-null value or throws a documented exception. A production version also needs an explicit refresh/expiry policy and a decision about whether a failed load should be retried.

**Performance, correctness and edge cases:** Lookup/update is expected O(1) under a well-distributed hash function; collisions and contention affect latency, so do not promise constant worst-case time. `computeIfAbsent` coordinates creation for a key, but its mapping function should be short, must not recursively update the same map, and should not perform slow remote I/O while holding up competing updates to that bin. ConcurrentHashMap rejects null keys and values. A multi-key business invariant is not made atomic by using this map.

**Alternatives and trade-offs:** Use immutable `Map.of` for fixed startup configuration, Caffeine for bounded/expiring local caching, Redis for shared cache state across replicas, or a database transaction/locking strategy for authoritative financial decisions. A ConcurrentHashMap is not a distributed cache and does not provide cross-instance consistency.

**Production operations:** Define cache freshness and refresh behaviour, bound memory, measure hit/miss/load latency and loader failures, avoid high-cardinality unbounded keys, and decide how the service behaves when the backing repository is unavailable. Never authorize a debit from cached balance data.

**Senior follow-ups:** What happens when the loader throws? How would you prevent stale fee-plan data across multiple application instances?

## Correctness and evidence rules

- Distinguish **JDK/API guarantees**, **version-specific implementation details**, **framework defaults**, **application choices** and **recommended production practices**.
- State assumptions explicitly. If a code sample depends on an interface or configuration not shown, identify it.
- Do not claim exactly-once end-to-end processing, automatic retries, thread safety, transaction atomicity or production readiness without stating the boundary and evidence.
- For banking examples, use synthetic data. Preserve ledger immutability, per-currency balancing, idempotency, durable uniqueness, explicit unknown outcomes and compensating entries.
- For implementation questions, include meaningful tests and failure cases. For design questions, include the failure/recovery path and operational signals.
- Model answers must reflect the repository's actual implementation. Mark proposed or hypothetical designs clearly.
- Do not pad every answer to the same length. A concise answer is acceptable when it still addresses the dimensions material to the question.

## Review checklist

A reviewer should be able to answer "yes" to the applicable items:

- Is the concept precise and scoped?
- Does the answer explain how it works internally?
- Is the example correct, understandable and version-labelled?
- Are complexity, correctness guarantees and edge cases covered where relevant?
- Are alternatives and decision criteria explained?
- Are operational risks, signals and recovery covered where relevant?
- Are claims consistent with the source code, official contract or cited version?
- Are at least two meaningful senior-level follow-ups included for substantial topics?
