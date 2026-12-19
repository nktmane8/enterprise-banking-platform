# Technical Answer Quality Standard

Technical interview answers in this repository should demonstrate precise understanding, implementation ability, engineering judgement and production ownership. This is an editorial standard for authors and reviewers; do not name or recite this standard in the answer delivered to an interviewer. Answers should read naturally and follow the logic of the question.

## Expectations for substantial technical answers

1. **Explain the concept:** Define it precisely, identify the problem it solves, and clarify its boundaries and appropriate use.
2. **Explain how it works:** Describe the execution path, lifecycle, data flow, state transitions and relevant JVM, framework, database, protocol or broker internals. Separate specification guarantees from implementation details.
3. **Show it in practice:** Include a small, correct Java 17/21 or Spring Boot example, or a concrete production-style flow. Prefer synthetic banking/payment scenarios. Identify assumptions and dependencies; do not present pseudocode as compilable code.
4. **Establish correctness and performance:** Cover time/space complexity where meaningful, invariants, atomicity, consistency, ordering, concurrency, resource bounds, validation and edge cases. State what a guarantee does not cover.
5. **Evaluate alternatives:** Compare realistic approaches, explain their costs and limitations, and justify when each is preferable for the workload and constraints.
6. **Address production operation:** Cover configuration, failure modes, timeouts, retries, recovery, security, observability, capacity, deployment/runtime concerns and runbooks where relevant.

Do not force every answer into six visible headings. Use a natural structure suited to the question. A short factual question can receive a concise answer; a design or implementation question needs deeper treatment. Do not add artificial complexity analysis or operational sections when they do not apply.

## Expectations by technical area

| Area | Important dimensions |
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

## Correctness and evidence rules

- Distinguish **JDK/API guarantees**, **version-specific implementation details**, **framework defaults**, **application choices** and **recommended production practices**.
- State assumptions explicitly. If a code sample depends on an interface or configuration not shown, identify it.
- Do not claim exactly-once end-to-end processing, automatic retries, thread safety, transaction atomicity or production readiness without stating the boundary and evidence.
- For banking examples, use synthetic data. Preserve ledger immutability, per-currency balancing, idempotency, durable uniqueness, explicit unknown outcomes and compensating entries.
- For implementation questions, include meaningful tests and failure cases. For design questions, include failure/recovery paths and operational signals.
- Answers must reflect the repository's actual implementation. Mark proposed or hypothetical designs clearly.
- Avoid unexplained jargon. Introduce advanced terminology with enough context to make the explanation understandable.
- Include common interview mistakes and useful Senior/Staff/Architect-level follow-up questions for substantial topics.

## Review checklist

- Is the concept precise and correctly scoped?
- Does the answer explain how it works internally?
- Is the example correct, understandable and version-labelled?
- Are complexity, correctness guarantees and edge cases covered where relevant?
- Are alternatives and decision criteria explained?
- Are operational risks, signals and recovery covered where relevant?
- Are claims consistent with source code, official contracts or the cited version?
- Are useful senior-level follow-ups included for substantial topics?
