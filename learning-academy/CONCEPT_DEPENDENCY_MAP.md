# Connected Concept Learning Path

> This is the Academy's teaching order and dependency map. It is deliberately not a list of independent technology definitions. Every topic must explain which earlier ideas it depends on, what new problem it solves, where it appears in the banking case study, and what later idea it enables.

## The learning rule

Teach **one connected chain of reasoning**:

1. Start with a business outcome and the invariant that must remain true.
2. Introduce only the programming or mathematical concept needed to express that rule.
3. Explain the runtime or framework mechanism that makes the code behave that way.
4. Apply it to the existing simulated banking application.
5. Test normal, boundary, concurrent and failure behaviour as relevant.
6. Use the evidence to motivate the next concept.
7. Compare alternatives and explain the design trade-off at developer, senior and architect levels.

A topic is not ready to be taught as a standalone lesson if its prerequisites are missing. A lesson may briefly recap prerequisites, but must link back to their canonical lessons rather than redefining them inconsistently.

## Complete skills-matrix traceability

The [149-row skills-matrix crosswalk](SKILLS_MATRIX_CROSSWALK.csv) maps every row in `docs/TECHNICAL_SKILLS_MATRIX.md` to exactly one canonical registry ID/path or explicit gap. The complete gap register and canonical aliases are maintained in [LESSON_REGISTRY.md](LESSON_REGISTRY.md). A mapping records traceability only; it does not mark lesson material as authored/reviewed or application/operations as implemented/validated.

## The central case study: one internal transfer

Use one synthetic internal transfer as the recurring thread across the Academy:

**Customer intent → validated command → authenticated API → idempotent request → transfer state → durable transaction → balanced ledger posting → outbox event → consumer/inbox → reconciliation → observable operation.**

Each stage creates the engineering question that motivates the next stage. The learner should be able to trace the same request through domain concepts, Java code, Spring components, PostgreSQL, messaging, tests, security and operations. Do not imply that every stage is already fully implemented; check the canonical progress tracker and source/tests.

## Dependency map

The sequence below is a prerequisite graph, not a requirement to finish every optional technology before progressing. Follow the core path in order; take the named branches only after their prerequisites.

### Stage 0 — Understand the business before the technology

**Banking foundations → customer/account identity → money and currency → account lifecycle → transfer lifecycle → ledger and reconciliation.**

- Learn what an account, available balance, beneficiary, transfer, posting, debit, credit, reversal and reconciliation mean.
- Establish invariants: currency is explicit; money is not floating point; a posted journal balances per currency; posted entries are immutable; a reversal is a compensating posting.
- Learn that a timeout can leave an outcome unknown, not necessarily failed.
- Output: a domain glossary, lifecycle/state diagram and list of invariants.

Existing starting points: [BFS foundations](../banking-financial-services/01-banking-foundations.md), [money and currency](../java/lesson-01-money-and-currency.md), [account lifecycle](../java/lesson-02-account-lifecycle.md), and the [BFS lesson index](../banking-financial-services/README.md).

### Stage 1 — Programming foundations that support domain correctness

**Values and types → classes and encapsulation → immutability → equality/hashCode → exceptions → collections/generics → lambdas/streams.**

- Start with primitive/reference values, object identity, value semantics and type safety.
- Use encapsulation and immutable value objects to protect money, currency and identifiers.
- Learn equals/hashCode before using domain objects as map/set keys; then learn HashMap internals and collision behaviour.
- Learn exceptions and error modelling before designing API errors or retry behaviour.
- Learn generics, functional interfaces and streams after understanding collections and side effects.
- Output: small Java 17 exercises and domain value objects with unit tests.

Existing lessons: [OOP](../java/lesson-05-java-oop-fundamentals.md), [equality and immutability](../java/lesson-06-equals-hashcode-immutability.md), [exceptions](../java/lesson-08-exceptions-error-design.md), [collections](../java/lesson-09-collections-framework-internals.md), [generics](../java/lesson-10-generics-type-erasure.md), [lambdas](../java/lesson-11-lambdas-functional-interfaces.md), [streams](../java/lesson-12-stream-api-collectors.md).

### Stage 2 — Understand what the JVM does with the code

**Object references and allocation → heap/stack/metaspace → reachability and GC → class loading/JIT → profiling.**

This stage explains runtime behaviour behind the Java code, not a disconnected list of JVM terms. Connect object lifetime to allocation, retention, memory pressure and measurement. Then branch into performance tools only after a learner can state a measurable hypothesis.

Existing lesson: [JVM runtime memory](../java/lesson-03-jvm-runtime-memory.md).

### Stage 3 — Algorithms, data structures and complexity (continuous parallel strand)

**Big-O and invariants → arrays/strings/lists/stacks/queues → maps/sets → sorting/searching → recursion/trees/graphs → greedy/DP.**

Teach each structure when the application needs it: maps for key lookup and deduplication, queues for work scheduling, sorting for stable reports, graphs for dependency or routing problems. Every algorithm lesson must connect the abstract pattern to an actual workload and discuss time/space complexity, edge cases and Java 17 implementation. DSA is a supporting strand, not a random detour from the main application journey.

Start with the [DSA track](../dsa/README.md) and its [coding patterns reference](../dsa/coding-patterns-and-formula-reference.md).

### Stage 4 — Unit testing as a design feedback loop

**Examples and assertions → boundaries and equivalence classes → test doubles → state/invariant tests → deterministic concurrency tests.**

Introduce tests alongside the first Java domain objects, not as a late isolated subject. Explain what a unit test can establish, what mocks can hide, and why tests should assert business invariants rather than thread scheduling. Integration testing follows only after unit behaviour is stable.

### Stage 5 — Spring and HTTP request execution

**Java interfaces/objects → IoC and dependency injection → bean lifecycle → Boot configuration → servlet/request lifecycle → filters → Spring Security → MVC controllers/validation → service boundaries → exception mapping.**

The learner should understand the request path from network entry to controller and service before learning individual annotations. Teach filters before MVC interceptors because they operate at different layers. Teach authentication before authorization; teach DTO validation before persistence mutation. Explain proxy/AOP mechanics before transaction annotations.

Existing anchors: [HTTP security, filters and interceptors](../spring/lesson-02-http-security-filter-interceptor.md) and [webhooks](../spring/lesson-01-webhooks.md).

### Stage 6 — Relational data and transaction correctness

**Relational modelling and SQL → constraints/indexes → JDBC → ACID → MVCC/isolation → locks/deadlocks → transaction boundaries → JPA/Hibernate alternatives → query plans/tuning.**

Use transfer persistence as the teaching example. First model entities and relationships; then learn why constraints are authoritative; then understand transaction atomicity and isolation; then examine concurrent updates, lock ordering and deadlock recovery. Only after SQL/JDBC fundamentals should ORM abstractions be introduced. Compare JDBC, JPA/Hibernate and jOOQ as choices, not as unrelated tools to memorize.

Connect to [durable transfer lifecycle](../banking-financial-services/06-durable-transfer-lifecycle.md), [append-only ledger persistence](../banking-financial-services/07-append-only-ledger-persistence.md), [atomic transfer orchestration](../banking-financial-services/08-atomic-transfer-orchestration.md) and [transactional ledger posting](../banking-financial-services/11-transactional-ledger-posting.md).

### Stage 7 — Concurrency and the Java Memory Model

**Shared mutable state → race conditions → atomicity vs visibility vs ordering → synchronized/locks → volatile and happens-before → atomics/CAS/AQS → executors/futures → deadlock/starvation/backpressure.**

Teach this after basic Java objects and testing, and before relying on concurrent services or message consumers. Always distinguish JVM-level thread safety from database-level transaction safety. A thread-safe in-memory map does not make a financial operation durable or atomic across application instances.

### Stage 8 — Messaging and distributed-systems reasoning

**Process boundaries → synchronous calls and timeouts → retries and idempotency → delivery semantics → Kafka/RabbitMQ/JMS fundamentals → outbox/inbox → ordering/partitioning → DLQ/replay → Saga/eventual consistency.**

Start from the failure of a synchronous transfer call: the caller may time out after the server commits. This motivates idempotency and outcome lookup. Then introduce asynchronous events and the dual-write problem, which motivates the outbox. Redelivery motivates the inbox. Partial multi-step workflows motivate Saga and reconciliation. Never promise exactly-once network delivery.

Existing anchors: [transfer idempotency](../banking-financial-services/03-transfer-idempotency-foundations.md), [transfer outcomes](../banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md), [outbox/inbox/reconciliation](../banking-financial-services/09-outbox-inbox-reconciliation.md), and the [Kafka integration lesson](../messaging/lesson-01-kafka-outbox-inbox-integration.md).

### Stage 9 — Security as a cross-cutting dependency

**Threat modelling and trust boundaries → identity/authentication → authorization → input/output validation → secrets/cryptography → transport security → audit → abuse/fraud controls → security testing.**

Teach security at the point where the learner first crosses a trust boundary, then revisit it in every stage. JWT is not a substitute for authorization; TLS is not a substitute for application validation; logging is not permission to expose tokens or personal data. Use synthetic identities and local test keys only.

### Stage 10 — System design and architecture

**Requirements and invariants → domain boundaries/DDD → HLD/LLD → capacity estimation → consistency and data ownership → modular monolith → service extraction criteria → resilience patterns → multi-region/DR trade-offs.**

Do not teach microservices before learners understand a modular monolith, domain boundaries, transactions and failure modes. Teach CAP/PACELC, caching, partitioning, replication, distributed locks and consensus only when the requirements expose the relevant trade-off. Every design exercise must begin with requirements and constraints, then present alternatives and an ADR.

### Stage 11 — Frontend as a client of known contracts

**HTML/CSS/JavaScript → TypeScript → React components/state → routing/forms → API contracts → authentication and safe token handling → accessibility/error states → component/E2E tests.**

The frontend should consume documented backend contracts and reflect actual transfer states, including pending/unknown outcomes. Do not build disconnected mock screens before the API and domain journey are understood.

### Stage 12 — Observability, reliability and operations

**Structured logs → metrics → traces → correlation → SLIs/SLOs → alerting → runbooks → load/failure testing → backup/restore and DR.**

Introduce a signal when the learner first needs to diagnose a failure, then develop it into an operational model. Connect every failure mode to a signal, alert threshold or investigation step and a recovery action. Observability is not a dashboard-only topic.

### Stage 13 — Build, platform and cloud foundations

**Git/build reproducibility → Maven/dependency management → CI gates → Linux/networking/TLS → Docker → Kubernetes fundamentals → infrastructure as code → cloud/on-prem topology → deployment/rollback concepts.**

Teach the local build and CI before containers; containers before orchestration; orchestration before cloud-specific managed services. This repository remains learning-only: exercises use local/disposable infrastructure and do not authorize production deployment.

### Stage 14 — Senior, lead and architect practice

**Explain code → review trade-offs → write ADRs → estimate risk/capacity → plan delivery → mentor/review → lead incidents → communicate decisions and strategy.**

Leadership is built from the preceding technical evidence. A learner should be able to move from a code-level decision to its service, data, security, operational and business consequences. Interview preparation should retrieve concepts from the same learning graph rather than introduce disconnected trivia.

## Cross-track prerequisite rules

- Do not teach Spring transactions before Java exceptions/proxies and database ACID/transaction fundamentals.
- Do not teach Kafka retries/DLQ before timeouts, idempotency and delivery semantics.
- Do not teach Saga before service boundaries and local transaction limits.
- Do not teach Redis distributed locks before concurrency, leases, expiry and fencing-token reasoning.
- Do not teach microservices as the default architecture before modular monoliths, DDD and operational costs.
- Do not teach Kubernetes before Linux/networking and container fundamentals.
- Do not teach performance tuning before measurement, workload definition and profiling basics.
- Do not teach AI agents/tools before API contracts, identity, authorization, data boundaries and evaluation.
- Teach security, testing and observability continuously; they are not final optional chapters.

## Lesson authoring contract

Every lesson must include:

1. **Prerequisites:** exact earlier lessons/concepts and a short readiness check.
2. **Why now:** the concrete problem created by the preceding concept.
3. **Concept:** explanation and vocabulary, with links back to canonical definitions.
4. **Mechanics:** how the language/runtime/framework/database/protocol behaves.
5. **Banking thread:** the same transfer or adjacent synthetic use case.
6. **Code trace:** exact repository path/class/test where available; explicitly say when planned.
7. **Practice:** a small exercise that uses the prerequisite, then extends it.
8. **Verification:** unit/integration/failure tests appropriate to the stage.
9. **Failure and trade-offs:** alternatives, limits and when not to use the technique.
10. **Next concept:** explain which new question this lesson creates and link to the next lesson.

A lesson must not duplicate a canonical explanation. If a prerequisite is not yet authored, mark it as a prerequisite gap and do not pretend the learner has completed it.

## Progression gates

- **Foundation:** can explain the domain terms, model values safely and write deterministic unit tests.
- **Developer:** can trace a request through Java/Spring/data code, implement a bounded change and verify its behaviour.
- **Senior developer:** can reason about concurrency, transactions, security, failure recovery, performance and alternatives using test evidence.
- **Lead/architect:** can turn requirements into boundaries, HLD/LLD, capacity assumptions, ADRs, operational risks and a staged delivery plan.

Progress is demonstrated by explanation, code, tests and design decisions—not by reading a topic title or completing a checklist. Learning status remains separate from application and operations status in the skills matrix.

## Related sources of truth

- [Academy lesson index](README.md)
- [Sequential topic inventory](curriculum/README.md)
- [Study workflow](STUDY_WORKFLOW.md)
- [Technical skills matrix](../../docs/TECHNICAL_SKILLS_MATRIX.md)
- [Canonical delivery progress](../../docs/progress.md)
- [Repository learning guide](../../docs/REPOSITORY_LEARNING_GUIDE.md)

