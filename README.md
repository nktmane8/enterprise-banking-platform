# Enterprise Banking Platform

A production-oriented, learning-driven digital banking platform built incrementally with **Java 17** and **Spring Boot**. The repository combines a realistic banking application with a step-by-step Learning Academy and senior engineering interview preparation.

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
| Runtime | Docker, Kubernetes |
| CI/CD | GitHub Actions |

These rows describe the intended technology baseline, not a claim that every technology is already integrated. The Maven build and [canonical progress tracker](docs/progress.md) are the evidence for what is currently implemented and verified. Exact dependency versions and infrastructure choices are recorded in the relevant build files and Architecture Decision Records (ADRs).

## Target banking capabilities

The following list defines the intended product scope; it is not a statement that every capability is implemented. Check [canonical project progress](docs/progress.md) for current implementation and validation status.

Identity and access, customer/KYC, accounts, double-entry ledger, beneficiaries, transfers, payment orchestration, BBPS simulation, transaction history, loans, deposits, cards, rewards and loyalty, campaigns/offers, product catalogue, inventory, cart, order management, notifications, fraud controls, reconciliation, reporting, audit and AI-assisted banking capabilities.

All providers and financial flows are simulated. No real funds, customer PII, credentials or production payment integrations are used.

## Engineering principles

1. **Financial correctness first:** ledger is append-only; debits equal credits per currency; corrections use compensating entries.
2. **Idempotency:** critical financial commands and message consumers are safe against duplicate delivery.
3. **Honest distributed-systems semantics:** timeouts can mean an unknown outcome; no blanket exactly-once claims.
4. **Test in sequence:** unit tests first, integration tests second, then black-box, white-box, API, UI, E2E, regression, performance and security testing.
5. **Incremental architecture:** begin with a modular application and extract independently deployable services only when justified.
6. **Document decisions:** maintain HLD/LLD, diagrams, ADRs, runbooks and evidence as the implementation evolves.

## Repository structure

~~~text
.
├── banking-platform/          # Java 17 Spring Boot application
├── docs/                      # Architecture, ADRs, diagrams, engineering workflow and progress
└── learning-academy/          # Sequential lessons and practical labs
    ├── banking-financial-services/ # Banking business and BFS domain lessons
    ├── java/                  # Java and JVM lessons
    └── dsa/                   # Data structures and algorithms
~~~

## Getting started

Prerequisites: JDK 17 and Maven 3.9+ (or the Maven Wrapper once added).

~~~bash
# Provision PostgreSQL 16 first, then configure the connection for the application.
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/banking
export SPRING_DATASOURCE_USERNAME=local-development-schema-owner-login
export SPRING_DATASOURCE_PASSWORD=replace-with-local-password

mvn -f banking-platform/pom.xml clean verify
mvn -f banking-platform/pom.xml spring-boot:run

# Local development only: this login must be allowed to run the Liquibase changelog.
# Production must run migrations with the schema-owner identity and run the app
# with a separate least-privilege login that is a member of banking_app_runtime.
~~~

## Learning workflow

For each topic: understand the business problem → learn the concept → inspect internal workings → design the solution → implement → write unit tests → add integration tests → exercise failure cases → document trade-offs → practise interview questions.

See [Learning Academy](learning-academy/README.md), [study workflow](learning-academy/STUDY_WORKFLOW.md), [canonical project progress](docs/progress.md), [money and currency lesson](learning-academy/java/lesson-01-money-and-currency.md), [account lifecycle lesson](learning-academy/java/lesson-02-account-lifecycle.md), and [technical skills matrix](docs/TECHNICAL_SKILLS_MATRIX.md), [BFS Academy](learning-academy/banking-financial-services/README.md), [BFS Lesson 01 — Banking Foundations](learning-academy/banking-financial-services/01-banking-foundations.md), [BFS Lesson 02 — Customer Onboarding and KYC](learning-academy/banking-financial-services/02-customer-onboarding-and-kyc.md), [DSA Lesson 01 — Breadth-First Search](learning-academy/dsa/lesson-01-breadth-first-search.md), [DSA Lesson 02 — Depth-First Search](learning-academy/dsa/lesson-02-depth-first-search.md), and [Java Lesson 03 — JVM Runtime Memory](learning-academy/java/lesson-03-jvm-runtime-memory.md).

## Safety

This is an educational simulation. Never commit secrets, real customer information, card PIN/CVV data, access tokens or production credentials. Use synthetic data and local/test infrastructure only.


## Banking and Financial Services (BFS)

BFS in this project means **Banking and Financial Services**. The BFS domain curriculum is maintained separately from DSA at `learning-academy/banking-financial-services/`. Breadth-First Search is a DSA algorithm and is not the meaning of BFS in the banking curriculum.
