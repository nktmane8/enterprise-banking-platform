# Master Interview Bank Audit — 2026-12-20

## Audit scope and result

The audit covered all **50 Senior/Lead/Architect model answers (Questions 102–151)** and all **36 coding tasks (Tasks 1–36)** in docs/interview-preparation/interview-master.md.

The 50 answers were checked against the 12 Academy topic guides for technical correctness, Java 17/21 compatibility, internal mechanisms, failure modes, trade-offs and operational depth. The coding tasks were reviewed for algorithm correctness, arithmetic overflow, null/input contracts, complexity, edge cases and production suitability.

This is an editorial and code-review record, not a claim that every illustrative snippet is a complete standalone application. Spring/JPA/Feign snippets depend on framework types and dependencies; those were reviewed for API usage and documented assumptions.

## Senior/Lead/Architect answers reviewed

| Question range | Coverage | Review result |
|---|---|---|
| 102–108 | API Gateway, load balancing, rate limits, caching and cache failure modes | Reviewed; strengthened weighted-selection validation and transaction-aware cache invalidation |
| 109–119 | JVM memory, GC, OOMEs, JMM, safe publication, deadlocks, ThreadLocal and false sharing | Reviewed; corrected collision-safe lock-order guidance |
| 120–125 | Virtual threads, structured concurrency, pool sizing, JIT, equality and concurrency primitives | Reviewed; Java-version and preview/final distinctions retained |
| 126–129 | Structured logs, metrics, traces, RED/USE, SLOs and incident diagnosis | Reviewed; privacy, cardinality, tail-latency and operational guidance retained |
| 130–137 | Discovery, resilience, outbox, CQRS, CAP, eventual consistency, idempotency and Saga | Reviewed; strengthened outbox row-state validation and event-version gap handling |
| 138–145 | Connection pools, isolation, pagination, indexes, OAuth2/OIDC/JWT, CORS/CSRF, mTLS and API evolution | Reviewed; database/vendor and security-model caveats retained |
| 146–151 | Modular monoliths, DDD, Kubernetes probes, zero-downtime migration, shutdown and capacity | Reviewed; production trade-offs and failure paths retained |

### Senior-answer corrections

- **Q104 — weighted load balancing:** Validate non-empty targets and positive weights; use checked long accumulation and long floor-mod arithmetic to avoid integer overflow and invalid-weight behavior.
- **Q105 — token bucket:** Reject non-finite refill rates and capacities that cannot be represented exactly by the double token accumulator.
- **Q106 — cache invalidation:** Clarify that method-level eviction can occur before the surrounding transaction commits. Recommend after-commit event handling or an outbox when durable invalidation is required.
- **Q117 — deadlock prevention:** Explain the identity-hash collision case and the need for a shared tie-break convention; prefer stable domain lock ordering where possible.
- **Q132 — transactional outbox:** Verify the business update affected the intended row before writing an event record in the same transaction.
- **Q135 — eventual consistency:** Distinguish delta events from full-state snapshots; detect version gaps instead of silently applying a later delta.

No transcript questions or candidate-specific experience claims were added.

## Coding tasks 1–36 reviewed

| Tasks | Review coverage and outcome |
|---|---|
| 1–8 | Employee DTO mapping/pagination, path vs query parameters, JPQL LIKE, stream purity, Factory/Strategy selection, typed RestTemplate response, Feign client operations and whitespace-preserving reversal. Reworked incomplete placeholders and added production constraints. |
| 9–15 | String reversal, word reversal, palindrome, first unique code point, character frequency, anagrams and anagram grouping. Updated string algorithms to avoid splitting supplementary Unicode characters. |
| 16–20 | Duplicate detection, second-highest distinct value, missing number, Two Sum and Kadane. Added duplicate validation and widened Two Sum complement arithmetic; fixed the missing-number sum expression to widen before adding n + 1. |
| 21–25 | Merge sorted arrays, binary search, longest unique substring, bracket matching and LRU cache. Added checked output-length arithmetic, code-point indexing and LRU capacity-overflow validation. |
| 26–30 | Department grouping/averages, word frequency, array intersection, stable zero compaction and maximum product. Changed salary calculations to BigDecimal; fixed the groupingBy supplier overload by supplying its downstream collector. |
| 31–36 | Atomic counter, bounded producer/consumer, CompletableFuture timeout/fallback, top-K frequency, interval merge and token bucket. Clarified overflow/interruption/cancellation contracts, deterministic tie handling and finite token-bucket inputs. |

### Important algorithm and contract decisions

- String tasks operate on Unicode code points where the task is character-oriented; normalization and locale-specific case folding remain explicit business requirements, not implicit behavior.
- Task 18 validates the 1..n input range and uniqueness. Its duplicate-detection set makes the solution O(n) expected time and O(n) extra space.
- Task 19 widens subtraction to long before validating whether the complement fits in an int.
- Task 21 uses checked length addition before allocating the merged result.
- Task 26 uses BigDecimal and an explicit two-decimal HALF_UP average for illustration; a real payroll/currency domain must define its own scale and rounding rule.
- Task 28 returns a set of distinct common values, not a multiset intersection.
- Task 33's future timeout does not guarantee cancellation of the underlying HTTP request. The HTTP client's own timeouts and cancellation semantics remain necessary; production fallback logic should classify expected failures rather than hide programming defects.
- Task 35 merges touching intervals (next.start <= current.end); change the comparison if touching endpoints should remain separate.
- Task 36 is a synchronized single-JVM token bucket. It is not a distributed quota implementation; multi-instance enforcement needs shared atomic state or gateway enforcement.

## Academy alignment

The master bank is cross-linked to the topic-wise Academy guides. The Coding and DSA guide was reconciled with the master examples for code-point-safe whitespace reversal and deterministic top-K tie ordering:

1. Java Core and OOP
2. Collections
3. Concurrency and Multithreading
4. Streams and Functional Java
5. Spring Framework and Boot
6. JPA, Hibernate and SQL
7. Microservices and Distributed Systems
8. Messaging and Kafka
9. Application Security
10. DevOps and Cloud
11. System Design
12. Coding and DSA

The topic-level frequency labels and the 24 scenario prompts are maintained in [Interview Frequency Priorities and Production Scenarios](interview-frequency-and-scenarios.md). Questions 102–151 in the master bank now also carry an individual qualitative preparation-priority label. These labels are qualitative preparation priorities, not statistical probabilities. Transcript-backed topics are distinguished from general interview patterns; unavailable transcripts are not used to infer frequency.

## Validation evidence and limits

- Verified the document contains 50 numbered questions in the 102–151 range and 36 coding tasks in the 1–36 range.
- Reviewed Java syntax/API compatibility against the Java 17 baseline; Java 21-only and preview APIs remain explicitly version-labelled in the answer bank.
- Compiled a standalone audit harness with javac --release 17 and ran targeted checks for corrected algorithm examples, including Unicode code points, duplicate input rejection, integer-boundary Two Sum, BigDecimal averages, deterministic top-K ties, weighted selection and token-bucket behavior. Result: passed.
- Repository CI remains the authoritative validation for project source/tests. Markdown snippets that depend on Spring/JPA/Feign or illustrative application DTOs are not independently compiled as a single application by the repository CI; their assumptions and configuration requirements are documented.
- Seven historical interview sessions whose transcripts were unavailable remain excluded. No attempt was made to reconstruct missing questions.

## Maintenance rule

When adding or changing an interview answer, update the corresponding Academy topic guide or explicitly explain why the master answer is a deeper/specialized treatment. Keep transcript-backed questions distinct from expected questions, and keep frequency classifications qualitative unless a reproducible dataset supports counts.
