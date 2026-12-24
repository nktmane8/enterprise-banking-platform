# Enterprise Banking Learning Academy

The Academy teaches the engineering concepts needed to build this application. Lessons are sequential and connected to real banking use cases.

## Project status and backlog

- [Canonical progress tracker](../docs/progress.md) — current learning topics, implementation status and validation evidence.
- [Repository learning guide](../docs/REPOSITORY_LEARNING_GUIDE.md) — role-based navigation, learning workflow and evidence boundaries.
- [Master Technical Skills Matrix](../docs/TECHNICAL_SKILLS_MATRIX.md) — topic-level coverage across Java, Spring, microservices, system design, SQL, Redis, messaging, React, testing, DevOps, cloud, security, observability, BFS, DSA and AI; separates learning, application and operational status.
- [Academy and Repository Consistency Audit](../docs/engineering/academy-repository-audit-2026-12-20.md) — inspected repository baseline, track coverage, Java 17/CI contract, documentation gaps and validation boundaries.
- [Academy Baseline Inventory and Week 1 Audit](ACADEMY_BASELINE_AUDIT.md) — dated inventory of existing lessons, curriculum placeholders, sequencing/duplication risks and the next four weekly deliverables.
- [Unfinished Work and Branch Reconciliation](../docs/engineering/UNFINISHED_WORK_RECONCILIATION_2026-12-20.md) — current branch/PR disposition, stale status corrections and prioritized remaining engineering work.
- [Java Engineering Bible — Academy Charter](JAVA_ENGINEERING_BIBLE.md) — authoritative editorial, technical-depth, source-quality and progression standard for the entire Academy.
- [Canonical Lesson Registry](LESSON_REGISTRY.md) — stable lesson IDs, canonical paths, prerequisite edges, aliases and honest material/review states.
- [149-row Skills Matrix Crosswalk](SKILLS_MATRIX_CROSSWALK.csv) — one canonical registry ID/path or explicit gap for every master matrix row.
- [Authoritative References and Version Baseline](REFERENCES_AND_VERSION_BASELINE.md) — verified repository versions, primary technical sources and version governance.
- [Application Implementation Evidence Map](IMPLEMENTATION_EVIDENCE_MAP.md) — inspected source, migration, API, test and ADR links with explicit non-implementation boundaries.
- [Overpacked Placeholder Review](curriculum/OVERPACKED_PLACEHOLDER_REVIEW.md) — documented decomposition decisions and stable-ID policy.
- [Connected Concept Learning Path](CONCEPT_DEPENDENCY_MAP.md) — prerequisite graph and end-to-end concept chain from banking foundations through Java, Spring, databases, concurrency, messaging, security, architecture, operations and technical leadership.
- [Sequential lesson curriculum](curriculum/README.md) — ordered track-by-track placeholders for every matrix topic still marked `Learning: Planned`. These files are intentionally blank and do not count as completed learning.

## Concept-to-code developer backlog

- [Developer Story Workbook](DEVELOPER_STORY_WORKBOOK.md) — Jira-style epics, features, stories, tasks, subtasks, acceptance criteria, local repository workflow, test strategy and a fully worked transfer-idempotency story. Use it to turn lessons into small practical implementations.

## Interview preparation

- [General interview preparation](interview-preparation/README.md) — topic-wise technical model answers, general/behavioural answer frameworks and project-discussion guidance.
- [Interview transcript master](interview-preparation/INTERVIEW_TRANSCRIPTS_MASTER.md) — consolidated interview-wise and technology-wise questions and model answers, with transcript-backed, normalized and reconstructed evidence labels.

## How to study

1. Read the business problem and the expected outcome.
2. Learn the concept and terminology before using abstractions.
3. Trace the internal working of the technology.
4. Implement the smallest useful example in this repository.
5. Write and run unit tests.
6. Explore invalid inputs, concurrency and failure scenarios.
7. Record trade-offs and production practices.
8. Explain the design as if answering a senior engineering interview.

## Tracks

- [Java 17 Learning Track and sequential roadmap](java/README.md)\n- [Engineering Leadership & Communication](engineering-leadership/README.md) — confidence, clear speech, voice impact, focus, stress management, stakeholder communication and technical leadership.
- Java 17 and JVM
- Banking and Financial Services (BFS) — business domain, products, processes, regulations, operations and technology
- Data Structures and Algorithms (DSA)
- Spring Boot and Spring ecosystem, including webhook integrations
- Unit testing, followed by integration testing
- Banking domain, ledger and payments
- REST, SOAP, gRPC and asynchronous messaging
- SQL, JPA/Hibernate, JDBC and jOOQ
- Redis and caching
- Distributed systems and microservices
- Security, fraud and audit
- Docker, Kubernetes, cloud and CI/CD
- AWS serverless: Lambda, API Gateway, SQS, SNS, EventBridge, Step Functions, S3, DynamoDB, Kinesis, IAM, VPC, KMS, CloudWatch and infrastructure as code
- Observability, performance and resilience
- Production engineering scenarios and incident runbooks
- AI engineering and agentic systems\n- Engineering leadership and communication: personal effectiveness, executive communication, influencing, mentoring, conflict resolution and incident leadership

## Banking and Financial Services (BFS)

- [BFS curriculum and concept map](banking-financial-services/README.md)
- [Lesson 01 — Introduction to Banking and the Financial System](banking-financial-services/01-banking-foundations.md)
- [Lesson 02 — Customer Onboarding and KYC](banking-financial-services/02-customer-onboarding-and-kyc.md)
- [Lesson 03 — Transfer Requests and Idempotency Foundations](banking-financial-services/03-transfer-idempotency-foundations.md)
- [Lesson 04 — Transfer Lifecycle and Payment Outcomes](banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md)
- [Lesson 05 — Chart of Accounts and Double-Entry Ledger Posting](banking-financial-services/05-chart-of-accounts-and-ledger-posting.md)
- [Lesson 06 — Durable Transfer Lifecycle Persistence](banking-financial-services/06-durable-transfer-lifecycle.md)
- [Lesson 07 — Append-Only Ledger Journal Persistence](banking-financial-services/07-append-only-ledger-persistence.md)
- [Lesson 08 — Atomic Internal Transfer Orchestration](banking-financial-services/08-atomic-transfer-orchestration.md)
- [Lesson 09 — Outbox, Inbox and Reconciliation](banking-financial-services/09-outbox-inbox-reconciliation.md)
- [Lesson 10 — Internal Transfer REST API](banking-financial-services/10-internal-transfer-rest-api.md)
- [Lesson 11 — Transactional, Append-Only Ledger Posting](banking-financial-services/11-transactional-ledger-posting.md)

BFS means Banking and Financial Services here. It is separate from DSA.

## Observability and Reliability

- [Production Observability — Metrics, Logs, Traces and SLOs](production-engineering/lesson-observability-slos.md) — metrics design, RED/USE, distributed tracing, structured logs, SLI/SLO/error budgets and incident diagnosis.

## Production Engineering Scenarios

- [Production Engineering Scenario Playbook](production-engineering/README.md) — 20 scenario families covering microservice latency, millions of transactions, consumer outages, idempotency, AML, payment uncertainty, database/cache failures, retries, DLQs, deployments, DR, security incidents and operational response.

## Messaging

- [Kafka DLT failure handling and controlled replay runbook](../docs/operations/kafka-dead-letter-and-replay.md)

- [Lesson 01 — Kafka Outbox Publisher and Inbox Consumer Integration](messaging/lesson-01-kafka-outbox-inbox-integration.md) — Kafka keys and headers, producer acknowledgements, bounded publish waits, at-least-once delivery, durable inbox deduplication, retry/DLT handling, ordering, operations and Testcontainers.

## Spring
- [Lesson 01 — Webhooks: design, delivery and production implementation](spring/lesson-01-webhooks.md) — inbound/outbound webhooks, event contracts, outbox delivery, HMAC signatures, SSRF prevention, retries, idempotency, ordering, persistence, tests and observability.
- [Lesson 02 — HTTP security, filters, interceptors and JWT resource servers](spring/lesson-02-http-security-filter-interceptor.md) — servlet filters, MVC interceptors, JWT issuer/audience/scope validation, correlation IDs, security headers and request limits.

## Deployment and Operations

- [Deployment and Operations track](deployment-operations/README.md) — environment configuration, JNDI, LDAP, Vault, CI identity, containers, Kubernetes and cloud secret management. Educational guidance only; no deployment is configured.

## AWS

- [Lesson 01 — AWS Lambda and Serverless Engineering](aws/lesson-01-lambda-serverless.md) — Java 17 runtime, invocation models, concurrency, event source mappings, API Gateway, SQS, SNS, EventBridge, Step Functions, S3, DynamoDB, Kinesis, IAM, VPC, security, observability, IaC, testing and cost.

## Lessons

### Java

- [Java 17 sequential curriculum](java/README.md)
- [Lesson 01 — Money and currency precision](java/lesson-01-money-and-currency.md)
- [Lesson 02 — Account lifecycle](java/lesson-02-account-lifecycle.md)
- [Lesson 03 — JVM runtime memory](java/lesson-03-jvm-runtime-memory.md)
- [Lesson 05 — Java 17 OOP fundamentals](java/lesson-05-java-oop-fundamentals.md)
- [Lesson 06 — Object equality, hashCode and immutability](java/lesson-06-equals-hashcode-immutability.md)
- [Lesson 07 — Strings, String Pool and Unicode](java/lesson-07-strings-string-pool-unicode.md)
- [Lesson 08 — Exceptions and error design](java/lesson-08-exceptions-error-design.md)
- [Lesson 09 — Collections Framework Internals](java/lesson-09-collections-framework-internals.md)
- [Lesson 10 — Generics and Type Erasure](java/lesson-10-generics-type-erasure.md)
- [Lesson 11 — Lambdas and Functional Interfaces](java/lesson-11-lambdas-functional-interfaces.md) — target typing, standard functional interfaces, method references, composition, capture and JVM linkage.
- [Lesson 12 — Stream API and Collectors](java/lesson-12-stream-api-collectors.md) — lazy pipelines, intermediate/terminal operations, grouping, partitioning, reduction, custom collector contracts and parallel-stream trade-offs.

Executable Java labs live in the separate java-learning-labs Maven project. The repository is learning-only; see [the project policy](../docs/LEARNING_ONLY_POLICY.md).

### Data Structures and Algorithms

- [DSA Track Index](dsa/README.md) — learning sequence and evidence contract.
- [Coding Patterns, Formula Reference and Interview Question Map](dsa/coding-patterns-and-formula-reference.md) — common patterns, formulas, task mapping and expected model questions.
- [Lesson 01 — Breadth-First Search (graph algorithm)](dsa/lesson-01-breadth-first-search.md)
- [Lesson 02 — Depth-First Search](dsa/lesson-02-depth-first-search.md)

Each DSA lesson will include plain-language concepts, Java 17 implementation, complexity, edge cases, unit-test cases, production use cases and senior interview follow-ups.
