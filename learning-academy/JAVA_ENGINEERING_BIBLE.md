# Java Engineering Bible — Academy Charter

> **Purpose:** Build one coherent, continuously maintained reference and learning system for Java engineers—from first principles to senior engineering, technical leadership and software architecture. It is a practical engineering authority for this repository, grounded in primary specifications, reproducible experiments and verified implementation evidence. It is not a claim to replace the Java Language Specification, JVM Specification, official API documentation or expert judgement.

## 1. What this Academy must become

This Academy is not a glossary, a pile of tutorials, a collection of interview answers or a list of technology definitions. It is a connected body of knowledge that teaches a person to:

- Understand Java language semantics and the JVM deeply enough to explain what the runtime actually guarantees.
- Write clear, correct, maintainable Java 17 code and understand the trade-offs behind language and library choices.
- Build and test complete application behaviour with Spring and persistence technologies.
- Reason about data integrity, transactions, concurrency, distributed failure, security, performance and operational reliability.
- Design systems from requirements, domain boundaries and constraints rather than starting with fashionable technology.
- Review code and architecture, explain alternatives, make decisions with evidence and lead delivery responsibly.
- Explain concepts clearly at code, service, system and business levels.

The goal is **depth with connected breadth**. A learner should not merely know that a feature exists; they should know why it exists, how it works, what it guarantees, what it does not guarantee, when it is useful, how it fails and how to prove its behaviour.

## 2. Authority and source-of-truth hierarchy

When sources disagree, use this hierarchy and state the version/context:

1. **Normative Java specifications:** Java Language Specification (JLS), Java Virtual Machine Specification (JVMS), Java SE API specifications and applicable standards.
2. **Official platform documentation:** OpenJDK JEPs, OpenJDK source and design notes, official Java release notes, Spring reference documentation, PostgreSQL manuals, Kafka documentation and other vendor/project primary documentation.
3. **Reproducible evidence:** small Java programs, bytecode/JVM observations, benchmarks with disclosed methodology, focused tests, integration tests and source-level investigation.
4. **Well-regarded books and expert material:** used for explanation and synthesis, checked against primary sources where claims are normative or version-sensitive.
5. **Community articles and videos:** useful as pointers or alternative explanations, never the final authority for a disputed technical guarantee.

Every version-sensitive statement must identify the Java or framework version. This repository's baseline is Java 17 unless a lesson explicitly compares later versions. Never silently teach a Java 21+ feature as Java 17.

The Academy must distinguish:
- **Specification guarantee** — required by a normative specification.
- **Documented API contract** — promised by an API.
- **Implementation detail** — true of a named implementation/version, but not universally guaranteed.
- **Observed behaviour** — reproduced in a stated environment.
- **Design recommendation** — contextual judgement, not a language guarantee.

## 3. The knowledge architecture

The Academy is organized as a dependency graph with one recurring application journey—not as independent subject silos.

### Layer A — Foundations and mental models

- Computing and programming fundamentals; binary representation, numeric limits and data representation.
- Java syntax, primitive/reference types, expressions, control flow, methods and packages.
- Object identity, value semantics, encapsulation, composition, inheritance and polymorphism.
- Immutability, equality, hashing, generics, exceptions and resource lifecycle.
- Data structures, algorithms, complexity and mathematical reasoning.
- Banking domain foundations, money, currency, accounts, transfers and ledger invariants.

### Layer B — Java language, libraries and runtime mastery

- Java 17 language model: types, overload resolution, generics/type erasure, annotations, nested types, records, sealed types and pattern matching available in Java 17.
- Object contracts: equals/hashCode, Comparable/Comparator, immutability and defensive copying.
- Collections internals and contracts: maps, lists, sets, queues, iterators, ordering, fail-fast behaviour and concurrent collections.
- Functional programming: lambdas, method references, functional interfaces, streams, collectors, Optional and side-effect control.
- Exceptions, try-with-resources, I/O, NIO, serialization boundaries and large-file processing.
- Concurrency: threads, synchronization, locks, atomics, CAS, AQS, executors, futures, CompletableFuture, ForkJoinPool and safe shutdown.
- Java Memory Model: visibility, atomicity, ordering, happens-before, volatile, safe publication and data races.
- JVM: class loading/linking/initialization, runtime data areas, bytecode, interpretation/JIT compilation, garbage collection, safepoints and memory diagnostics.
- Performance engineering: profiling, JFR, JMH, allocation, latency distributions, CPU, heap/thread dumps and evidence-led tuning.

### Layer C — Application engineering

- Clean code, modularity, SOLID where useful, design patterns with trade-offs, API design and error modelling.
- Build systems, dependency management, Maven, reproducibility and repository workflows.
- Spring Core, IoC/DI, bean lifecycle, Boot auto-configuration, MVC, validation, security, AOP/proxies and transactions.
- SQL, relational modelling, constraints, indexes, isolation, MVCC, locks, deadlocks and query planning.
- JDBC first principles, then JPA/Hibernate and jOOQ as distinct abstractions with explicit trade-offs.
- Unit, integration, contract, component, end-to-end, performance, mutation and security testing.

### Layer D — Distributed and production engineering

- HTTP, REST, SOAP, gRPC and service communication.
- Timeouts, retries, idempotency, ordering, delivery semantics and unknown outcomes.
- Kafka, RabbitMQ, JMS, outbox, inbox, CDC, DLQ, replay and schema evolution.
- Distributed transactions, Saga, eventual consistency, CQRS and event sourcing—taught only after local transactions and service boundaries.
- Redis and local caching, cache consistency, stampede, expiry, eviction and distributed coordination.
- Authentication, authorization, OAuth2/OIDC, JWT, TLS/mTLS, secrets, threat modelling, audit and fraud controls.
- Observability, logs, metrics, traces, SLI/SLO, alerting, incident response, resilience, backup and disaster recovery.
- Linux, networking, Docker, Kubernetes, CI/CD, cloud/on-prem infrastructure and infrastructure as code.

### Layer E — Architecture, leadership and mastery

- Requirements discovery, functional/non-functional requirements and domain modelling.
- HLD/LLD, C4/context/container/component views, sequence/state diagrams and ADRs.
- Capacity estimation, bottleneck analysis, consistency, availability, scalability, security and cost trade-offs.
- Modular monoliths, DDD, service boundaries and evidence-based microservice extraction.
- Design reviews, code reviews, mentoring, delivery planning, risk management and technical communication.
- Architecture evaluation, migration strategy, operational ownership and long-term evolution.

AI engineering, frontend engineering and other adjacent disciplines are included as connected extensions. They must build on software, API, identity, security, data and evaluation foundations—not appear as disconnected trend topics.

## 4. The learning graph must be explicit

Every track and lesson must declare:

- **Prerequisites:** concepts the learner must already understand, with links to canonical lessons.
- **Why this comes next:** the limitation or question created by the previous concept.
- **Core mental model:** what problem the concept solves and the simplest accurate explanation.
- **Mechanics:** how the language, runtime, framework, database or protocol actually behaves.
- **Contracts and guarantees:** what is guaranteed, implementation-specific or merely observed.
- **Application connection:** where the concept appears in the banking case study or another concrete workload.
- **Verification:** exercises and tests that expose correct behaviour and important failure modes.
- **Trade-offs:** alternatives, costs, constraints and when not to use the technique.
- **Next dependency:** what new problem this knowledge enables the learner to understand.

The canonical sequence and cross-track dependencies live in the [Connected Concept Learning Path](CONCEPT_DEPENDENCY_MAP.md). That map governs teaching order; the track indexes organize the subject inventory.

## 5. One continuous engineering case study

Use the same synthetic banking platform to connect concepts:

**Business requirement → domain invariant → Java model → API contract → Spring request path → database transaction → concurrency control → ledger posting → asynchronous event → reconciliation → observability and recovery.**

The case study is a teaching vehicle, not a claim that all features are implemented. Every lesson must link to actual source, tests, migrations, ADRs and progress evidence where they exist. If a capability is planned, say so and use a clearly labelled exercise rather than inventing a production implementation.

The same concepts should also be tested against non-banking examples where that helps generalization. The learner must understand the principle, not memorize a banking-specific recipe.

## 6. Required lesson depth

A substantial lesson should contain, as appropriate:

1. Learning outcomes and prerequisite readiness check.
2. Business or engineering problem and consequences of incorrect behaviour.
3. Plain-language mental model, terminology and precise definitions.
4. Step-by-step mechanics and internal implementation details.
5. Java 17 examples that compile, with output or expected behaviour.
6. Relevant bytecode, runtime, SQL execution or protocol evidence when it materially improves understanding.
7. Banking application mapping and exact repository code/test paths.
8. Unit tests, edge cases, failure injection and concurrency tests where relevant.
9. Complexity, resource usage and performance implications.
10. Security, reliability and operational implications.
11. Alternatives and design trade-offs; explain when not to use the approach.
12. Exercises from basic understanding to implementation and design.
13. Interview questions with complete, technically defensible answers and meaningful follow-ups.
14. A concise explanation task: teach the concept to a peer or defend a design decision.
15. Links to prerequisites and the next concept in the learning graph.

Do not force every lesson into identical headings when that harms clarity. Do not inflate lessons with repetitive definitions. Prefer a clear progressive explanation, diagrams where useful, runnable examples and evidence.

## 7. Progression: from developer to architect

| Level | Demonstrable capability |
|---|---|
| Foundation learner | Explains basic Java/domain concepts, writes small correct programs and tests them. |
| Java developer | Builds maintainable Java 17 features, understands collection/object contracts, errors, APIs, persistence and tests. |
| Senior Java developer | Reasons about JVM/runtime behaviour, concurrency, transactions, performance, security and distributed failures; leads implementation choices with evidence. |
| Technical lead | Breaks requirements into deliverable work, reviews designs/code, manages risk, mentors others and coordinates quality across boundaries. |
| Software architect | Defines system boundaries and quality attributes, evaluates alternatives, documents HLD/LLD and ADRs, estimates capacity, plans evolution and accounts for security, operations, resilience and cost. |
| Deep Java specialist | Can investigate language/runtime behaviour from specifications, APIs, OpenJDK implementation and reproducible experiments; distinguishes guarantees from implementation details and communicates findings precisely. |

These are capability descriptions, not guaranteed job titles, promotions or certifications. The Academy should support both breadth (architecture) and depth (Java specialization); neither substitutes for the other.

## 8. Evidence and completion rules

A topic is not complete because a page exists or a learner watched a video.

Record separate states for:
- Learning material authored and reviewed.
- Learner exercises completed.
- Code implemented in the application or lab.
- Tests executed and evidence captured.
- Operational behaviour validated in a stated environment.

A lesson author must verify code examples, commands, version claims and links. A reviewer must check technical correctness, prerequisites, clarity, source quality and whether the lesson matches the actual repository. Do not mark the skills matrix complete without evidence. Do not claim a benchmark, test or runtime observation unless it was actually executed and recorded.

## 9. Editorial and maintenance standards

- Java 17 is the default language baseline; comparisons with later releases must be explicitly labelled.
- Prefer official specifications and primary documentation for normative claims.
- Cite the source and version for subtle or disputed claims.
- Keep one canonical explanation for each concept; other lessons link to it and explain only the connection.
- Use consistent vocabulary, diagrams and naming across lessons.
- Include counterexamples and common misconceptions.
- Keep examples small enough to run, but realistic enough to expose engineering constraints.
- Never present a framework annotation as magic; explain the underlying contract and execution path.
- Never present microservices, reactive programming, caching, AI or cloud services as automatically superior.
- Distinguish local demonstrations from production-grade controls.
- Review the Academy as Java and framework versions evolve; record material changes and deprecated guidance.
- Preserve the learning-only boundary: synthetic data, local/disposable infrastructure, no real funds, real customer PII, production credentials or production integrations.

## 10. Definition of a trustworthy reference

A reader should be able to use any substantial chapter to answer five questions:

1. **What is true?** — precise concepts and guarantees.
2. **Why is it true?** — language/runtime/framework/database/protocol mechanics.
3. **How do I prove it?** — runnable examples, tests, specifications and reproducible observations.
4. **When should I use it?** — context, trade-offs, alternatives and failure modes.
5. **What does it mean for the system?** — design, security, performance, operations and business consequences.

That is the standard for the Java Engineering Bible: rigorous enough to trust, practical enough to build with, connected enough to learn progressively, and honest about what is known, implemented and verified.

## Related canonical documents

- [Connected Concept Learning Path](CONCEPT_DEPENDENCY_MAP.md)
- [Academy index and lesson inventory](README.md)
- [Study workflow](STUDY_WORKFLOW.md)
- [Technical skills matrix](../../docs/TECHNICAL_SKILLS_MATRIX.md)
- [Canonical delivery progress](../../docs/progress.md)
- [Repository learning guide](../../docs/REPOSITORY_LEARNING_GUIDE.md)
- [P0–P10 acceptance standard](../../docs/P0_P10_MASTER_ACCEPTANCE_STANDARD.md)
