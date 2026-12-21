# Enterprise Banking Learning Platform

A **learning-only** Java 17 and Spring Boot education repository. It uses a simulated banking domain to teach Core Java, JVM internals, enterprise backend engineering, testing and architecture. It is not a production banking application.

Start here: [Project and Implementation Guide](docs/PROJECT_IMPLEMENTATION_GUIDE.md) · [Architecture Audit and ADR Index](docs/architecture/README.md) — architecture overview, actual technology stack, repository map, transfer flow, ledger and messaging design, security, testing, and implementation boundaries. Follow the mandatory [P0–P10 Master Acceptance Standard](docs/P0_P10_MASTER_ACCEPTANCE_STANDARD.md) for implementation, verification and completion claims.

## Goals

- Build an end-to-end simulated digital banking platform.
- Learn each technology through a practical banking use case.
- Apply production engineering: correctness, security, resilience, observability, performance and operability.
- Maintain architecture decisions, diagrams, tests and operational documentation alongside code.
- Prepare for Senior Java, Lead, Staff, Principal and Solution Architect interviews.

## Technology baseline

| Area | Initial baseline |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot |
| Build | Maven |
| Unit testing | JUnit 5, Mockito |
| Integration testing | Spring Boot Test, Testcontainers (introduced in the integration-testing phase) |
| Database | PostgreSQL |
| Messaging | Kafka, RabbitMQ, JMS (introduced by use case) |
| Cache | Redis |
| Frontend | React + TypeScript |
| Learning infrastructure | Local Docker and disposable test containers only |
| CI/CD | GitHub Actions |

These rows describe the intended technology baseline, not a claim that every technology is already integrated. The Maven build and [canonical progress tracker](docs/progress.md) are the evidence for what is currently implemented and verified. Exact dependency versions and infrastructure choices are recorded in the relevant build files and Architecture Decision Records (ADRs).

## Target banking capabilities

The following list defines the intended product scope; it is not a statement that every capability is implemented. Check [canonical project progress](docs/progress.md) for current implementation and validation status.

Identity and access, customer/KYC, accounts, double-entry ledger, beneficiaries, transfers, payment orchestration, BBPS simulation, transaction history, loans, deposits, cards, rewards and loyalty, campaigns/offers, product catalogue, inventory, cart, order management, notifications, fraud controls, reconciliation, reporting, audit and AI-assisted banking capabilities.

All providers and financial flows are simulated. No real funds, customer PII, credentials or production payment integrations are used.

## Learning engineering principles

1. **Simulated financial correctness:** use synthetic accounts and transactions to study ledger invariants and compensating entries.
2. **Idempotency and concurrency:** implement duplicate-safe commands and concurrent access exercises using test fixtures only.
3. **Honest distributed-systems semantics:** study unknown outcomes, retries and delivery guarantees without connecting to real providers.
4. **Test in sequence:** unit tests first, then isolated integration tests and failure simulations.
5. **Architecture as a teaching tool:** model modular monoliths and service boundaries; do not deploy the modules as production services.
6. **Document decisions:** maintain lessons, diagrams, ADRs and test evidence as educational material.

## Repository structure

~~~text
.
├── banking-platform/          # Simulated Java 17 Spring Boot learning application
├── java-learning-labs/        # Isolated, executable Core Java 17 exercises
├── docs/                      # Architecture, ADRs, diagrams, engineering workflow and progress
└── learning-academy/          # Sequential lessons and practical labs
    ├── banking-financial-services/ # Banking business and BFS domain lessons
    ├── java/                  # Java and JVM lessons
    └── dsa/                   # Data structures and algorithms
~~~

## Getting started

Prerequisites: JDK 17 and Maven 3.9+. The isolated Java labs do not require PostgreSQL or external services.

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

The simulated Spring Boot application is optional and may require a local disposable PostgreSQL database. Use synthetic data only. Kafka publishing and the outbox scheduler are disabled by default; enabling them requires both `banking.messaging.kafka.enabled=true` and `banking.messaging.outbox.enabled=true` plus a disposable local broker and database.

## Developer story workbook

Use the [Jira-style Developer Story Workbook](learning-academy/DEVELOPER_STORY_WORKBOOK.md) to turn Academy concepts into local repository work. It defines epics, features, stories, tasks, subtasks, acceptance criteria, a local Git/Maven workflow, a Definition of Ready/Done and a worked transfer-idempotency example.

## Learning workflow

For each topic: understand the business problem → learn the concept → inspect internal workings → design the solution → implement → write unit tests → add integration tests → exercise failure cases → document trade-offs → practise interview questions.

See [repository learning guide](docs/REPOSITORY_LEARNING_GUIDE.md), [contributor instructions](AGENTS.md), [Learning Academy](learning-academy/README.md), [study workflow](learning-academy/STUDY_WORKFLOW.md), [canonical project progress](docs/progress.md), [money and currency lesson](learning-academy/java/lesson-01-money-and-currency.md), [account lifecycle lesson](learning-academy/java/lesson-02-account-lifecycle.md), and [technical skills matrix](docs/TECHNICAL_SKILLS_MATRIX.md), [BFS Academy](learning-academy/banking-financial-services/README.md), [BFS Lesson 01 — Banking Foundations](learning-academy/banking-financial-services/01-banking-foundations.md), [BFS Lesson 02 — Customer Onboarding and KYC](learning-academy/banking-financial-services/02-customer-onboarding-and-kyc.md), [DSA Track Index](learning-academy/dsa/README.md), [DSA Coding Patterns and Formula Reference](learning-academy/dsa/coding-patterns-and-formula-reference.md), [DSA Lesson 01 — Breadth-First Search](learning-academy/dsa/lesson-01-breadth-first-search.md), [DSA Lesson 02 — Depth-First Search](learning-academy/dsa/lesson-02-depth-first-search.md), and [Java Lesson 03 — JVM Runtime Memory](learning-academy/java/lesson-03-jvm-runtime-memory.md), and [Java Lesson 12 — Stream API and Collectors](learning-academy/java/lesson-12-stream-api-collectors.md).

## Learning-only restriction

This repository must never be deployed or connected to production. Do not add production deployment workflows, production manifests, release automation, real financial integrations or real customer data. Use synthetic data and local/disposable test infrastructure only. A successful CI run is a learning-quality signal, not production certification. See [Learning-Only Project Policy](docs/LEARNING_ONLY_POLICY.md).


## Banking and Financial Services (BFS)

BFS in this project means **Banking and Financial Services**. The BFS domain curriculum is maintained separately from DSA at `learning-academy/banking-financial-services/`. Breadth-First Search is a DSA algorithm and is not the meaning of BFS in the banking curriculum.

Kafka failure handling and controlled DLT replay: see [the runbook](docs/operations/kafka-dead-letter-and-replay.md).


## Interview preparation

See the [Interview Preparation Knowledge Base](docs/interview-preparation/README.md) for the general-public, research-curated technical question bank, coding exercises and senior/lead/architect preparation material. The internal answer-quality guide shapes content, but finished answers are natural prose—not visible framework sections. Candidate-specific transcript material is isolated and is not used to create general questions.
