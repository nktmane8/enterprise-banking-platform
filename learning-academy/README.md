# Enterprise Banking Learning Academy

The Academy teaches the engineering concepts needed to build this application. Lessons are sequential and connected to real banking use cases.

## Project status and backlog

- [Project Delivery Tracker](../docs/PROJECT_TRACKER.md) — single source of truth for completed work, in-progress items, pending/to-do tasks, priorities and delivery evidence.
- [Master Technical Skills Matrix](../docs/TECHNICAL_SKILLS_MATRIX.md) — topic-level coverage across Java, Spring, microservices, system design, SQL, Redis, messaging, React, testing, DevOps, cloud, security, observability, BFS, DSA and AI; separates learning, application and operational status.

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
- AI engineering and agentic systems

## Banking and Financial Services (BFS)

- [BFS curriculum and concept map](banking-financial-services/README.md)
- [Lesson 01 — Introduction to Banking and the Financial System](banking-financial-services/01-banking-foundations.md)
- [Lesson 02 — Customer Onboarding and KYC](banking-financial-services/02-customer-onboarding-and-kyc.md)
- [Lesson 03 — Transfer Requests and Idempotency Foundations](banking-financial-services/03-transfer-idempotency-foundations.md)
- [Lesson 04 — Transfer Lifecycle and Payment Outcomes](banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md)
- [Lesson 05 — Chart of Accounts and Double-Entry Ledger Posting](banking-financial-services/05-chart-of-accounts-and-ledger-posting.md)
- [Lesson 06 — Durable Transfer Lifecycle Persistence](banking-financial-services/06-durable-transfer-lifecycle.md)
- [Lesson 07 — Append-only Ledger Journal Persistence](banking-financial-services/07-append-only-ledger-persistence.md)
- [Lesson 08 — Atomic Internal Transfer Orchestration](banking-financial-services/08-atomic-transfer-orchestration.md)
- [Lesson 09 — Outbox, Inbox and Reconciliation](banking-financial-services/09-outbox-inbox-reconciliation.md)
- [Lesson 10 — Internal Transfer REST API and Authenticated Command Boundary](banking-financial-services/10-internal-transfer-rest-api.md)

BFS means Banking and Financial Services here. It is separate from DSA.

## Observability and Reliability

- [Production Observability — Metrics, Logs, Traces and SLOs](production-engineering/lesson-observability-slos.md) — metrics design, RED/USE, distributed tracing, structured logs, SLI/SLO/error budgets and incident diagnosis.

## Production Engineering Scenarios

- [Production Engineering Scenario Playbook](production-engineering/README.md) — 20 scenario families covering microservice latency, millions of transactions, consumer outages, idempotency, AML, payment uncertainty, database/cache failures, retries, DLQs, deployments, DR, security incidents and operational response.

## Messaging

- [Lesson 01 — Kafka Outbox Publisher and Inbox Consumer Integration](messaging/lesson-01-kafka-outbox-integration.md) — Kafka keys and headers, producer acknowledgements, bounded publish waits, at-least-once delivery, durable inbox deduplication, retry/DLT handling, ordering, operations and Testcontainers.

## Spring

- [Lesson 01 — Webhooks: design, delivery and production implementation](spring/lesson-01-webhooks.md) — inbound/outbound webhooks, event contracts, outbox delivery, HMAC signatures, SSRF prevention, retries, idempotency, ordering, persistence, tests and observability.

## AWS

- [Lesson 01 — AWS Lambda and Serverless Engineering](aws/lesson-01-lambda-serverless.md) — Java 17 runtime, invocation models, concurrency, event source mappings, API Gateway, SQS, SNS, EventBridge, Step Functions, S3, DynamoDB, Kinesis, IAM, VPC, security, observability, IaC, testing and cost.

## Lessons

### Java

- [Lesson 01 — Money and currency precision](java/lesson-01-money-and-currency.md)
- [Lesson 02 — Account lifecycle](java/lesson-02-account-lifecycle.md)
- [Lesson 03 — JVM runtime memory](java/lesson-03-jvm-runtime-memory.md)

### Data Structures and Algorithms

- [Lesson 01 — Breadth-First Search (graph algorithm)](dsa/lesson-01-breadth-first-search.md)
- [Lesson 02 — Depth-First Search](dsa/lesson-02-depth-first-search.md)

Each DSA lesson will include plain-language concepts, Java 17 implementation, complexity, edge cases, unit-test cases, production use cases and senior interview follow-ups.
