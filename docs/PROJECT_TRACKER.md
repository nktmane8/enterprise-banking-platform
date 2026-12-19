# Enterprise Banking Platform — Project Delivery Tracker

> This is the single source of truth for delivery status. Update it at the end of every development session and in the same pull request as related work. Do not mark planned work as completed.

**Repository:** https://github.com/nktmane8/enterprise-banking-platform  
**Default branch:** `main`  
**Baseline:** Java 17  
**Last verified update:** 2026-12-19  
**Master skills inventory:** [Technical Skills Matrix](TECHNICAL_SKILLS_MATRIX.md) — tracks curriculum, application and operational status independently.  
**Current delivery state:** Foundation and learning tracks are underway; the complete banking application is not yet implemented or production-ready.

## Status definitions

- **Completed** — committed to the default branch and evidence is linked. For code, include test/CI evidence.
- **In progress** — active branch or pull request exists; not yet merged.
- **Pending / To do** — agreed work not yet implemented.
- **Planned** — future scope not yet started or not yet sufficiently designed.
- **Blocked** — cannot proceed until a named dependency or decision is resolved.

A learning document is not the same as executable application functionality. A passing compilation workflow does not prove runtime, integration, security or production readiness.

## 1. Completed

| Area | Completed scope | Evidence / boundary |
|---|---|---|
| Repository | GitHub repository, description, Java 17 Maven/Spring Boot skeleton and GitHub Actions CI | [Repository](https://github.com/nktmane8/enterprise-banking-platform) |
| Money and account domain | TransferAmount, identifiers, account types/status and BankAccount lifecycle model with unit tests | Earlier Java 17 CI runs passed; verify current test inventory before extending |
| Ledger domain foundation | Journal identifiers, ledger amount, debit/credit lines, draft/posted journal, per-currency balancing and compensating reversal model | 16 ledger unit tests passed in [CI run #33](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378752540); persistence/concurrency guarantees are not implemented |
| Banking and Financial Services (BFS) learning | Banking foundations and customer onboarding/KYC lessons and curriculum index | `learning-academy/banking-financial-services/` |
| DSA learning | Breadth-First Search and Depth-First Search graph algorithm lessons | `learning-academy/dsa/`; DSA BFS is distinct from Banking and Financial Services BFS |
| Java/JVM learning | Money/currency, account lifecycle and JVM runtime memory lessons | `learning-academy/java/` |
| Production engineering learning | 20 production scenario families: latency, scale, consumer outage, idempotency, AML workflow, payment uncertainty, DB/cache/broker failures, deployment, DR and security | [Playbook](../learning-academy/production-engineering/README.md); PR #5 merged after CI run #47 passed |
| Spring webhook learning | Webhook contracts, outbox, retries, idempotency, ordering, HMAC, SSRF, Spring components, tests and observability | [Lesson](../learning-academy/spring/lesson-01-webhooks.md); PR #6 merged after [CI run](https://github.com/actions/runs/50381157676) passed |
| AWS Lambda learning | Java 17 execution model, triggers, concurrency, API Gateway, SQS/SNS/EventBridge, Step Functions, S3, DynamoDB, Kinesis, IAM, VPC, security, IaC, tests and cost | [Lesson](../learning-academy/aws/lesson-01-lambda-serverless.md); PR #6 merged after CI passed |
| Engineering workflow | Parallel branch/PR workflow and scope separation documented | `docs/engineering/PARALLEL_BRANCH_WORKFLOW.md` |
| Application startup smoke test | Merged in PR #8; Java 17 context test and Actuator HealthEndpoint assertion passed | [PR #8](https://github.com/nktmane8/enterprise-banking-platform/pull/8); [CI run #50445998071](https://github.com/actions/runs/50445998071). HTTP endpoint/deployment checks remain pending |
| Transfer request domain | Merged in PR #9; Java 17 CI passed | [PR #9](https://github.com/nktmane8/enterprise-banking-platform/pull/9); [CI run #50446455109](https://github.com/actions/runs/50446455109). Request validation and fingerprinting only; durable idempotency remains pending |
| Transfer lifecycle state machine | Merged in PR #10; Java 17 CI passed | [PR #10](https://github.com/nktmane8/enterprise-banking-platform/pull/10); [CI run #50446736244](https://github.com/actions/runs/50446736244). In-memory lifecycle only; durable persistence and orchestration remain pending |

## 2. In progress

| Item | Current state | Next action |
|---|---|---|
| Durable transfer idempotency reservation | PR #14 is open on `feature/transfer/postgresql-idempotency`; merge commit `ac8b41e` includes latest `main`; 67-test local verification passes | Final Java 17 CI on the rebased head; merge after CI success; then add PostgreSQL/Testcontainers validation |
| Ledger chart of accounts foundation | `feature/ledger-chart-of-accounts` exists for a separate ledger-scope owner | Coordinate file ownership before implementation; do not modify this workstream from the idempotency branch |
| Production observability learning | PR #13 is open on `feature/observability-slo-foundations` | Independent documentation review; merge only after its Java CI result is visible |

## Agent automation handoff

| Agent/workstream | Owned branch | PR | State |
|---|---|---|---|
| Transfer idempotency | `feature/transfer/postgresql-idempotency` | [PR #14](https://github.com/nktmane8/enterprise-banking-platform/pull/14) | Merge commit prepared; final CI pending |
| Ledger foundation | `feature/ledger-chart-of-accounts` | PR not yet opened | New independent branch; inspect scope before assigning implementation |
| Production observability | `feature/observability-slo-foundations` | [PR #13](https://github.com/nktmane8/enterprise-banking-platform/pull/13) | Open documentation workstream |

Before every automated development session:

1. Fetch all remote references and switch to latest `main`.
2. Detect open PRs and active branches by file ownership.
3. Select the highest-priority task whose files are not already owned.
4. Create a unique `feature/<module>-<feature-name>` branch.
5. Update this tracker and `PROJECT_PROGRESS.md` in the assigned feature PR.
6. Run unit tests before integration tests.
7. Fetch main again, rebase or merge as needed, rerun tests and open a PR.
8. Record commit SHA, PR URL and actual CI run evidence before changing the item's status.

## 3. Pending / To do — prioritized execution queue

Work from top to bottom unless a dependency or critical defect changes priority. Keep each item small enough for a separate reviewable PR.

### P0 — Foundation and financial correctness

- [x] Inspect current main branch, source tree, project tracker, recent commits and open pull requests before this documentation update.
- [ ] Inspect full source tree, build and current complete unit-test inventory before the next application-code change.
- [x] Add and pass a Spring application-context + Actuator HealthEndpoint smoke test in Java 17 CI ([PR #8](https://github.com/nktmane8/enterprise-banking-platform/pull/8), [CI #50445998071](https://github.com/actions/runs/50445998071)). HTTP /actuator/health route verification remains pending until a web runtime is added.
- [ ] Review domain boundaries and complete missing account/ledger invariants.
- [ ] Implement durable idempotent transfer application workflow, including atomic reservation, replay/conflict handling and transactional posting. Request validation and fingerprint model are merged; durable persistence is still pending.
- [ ] Persist transfer lifecycle with optimistic locking/conditional updates and coordinate state transitions with idempotency and ledger posting.
- [ ] Prevent concurrent overspending using a clearly chosen persistence/locking strategy; do not claim correctness until tested.
- [ ] Add transactional posting design, database constraints and append-only ledger persistence.
- [ ] Add outbox/inbox design and duplicate-event protection.
- [ ] Keep UT first. Only start integration tests after the unit-test gate passes.

### P1 — Spring webhook executable implementation

- [ ] Define webhook subscription and event domain model.
- [ ] Implement HMAC signing and verification with timestamp/replay protection.
- [ ] Implement outbound delivery attempt lifecycle and bounded retry/backoff.
- [ ] Persist durable delivery state; do not use in-memory async as the only queue.
- [ ] Implement receiver idempotency using a durable unique event ID.
- [ ] Add endpoint registration protections and SSRF/DNS rebinding controls.
- [ ] Add unit tests first, then integration tests, API/black-box tests and failure simulations.
- [ ] Add metrics, dashboards/runbook guidance and audited replay controls.

### P1 — AWS Lambda executable labs

- [ ] Build a small Java 17 Lambda handler with a clear event contract.
- [ ] Add unit tests for duplicate, malformed, retryable and terminal events.
- [ ] Build an SQS-triggered processing lab with partial batch failure and DLQ/redrive.
- [ ] Add API Gateway invocation and authentication lab.
- [ ] Add EventBridge scheduled/routed event lab.
- [ ] Add Step Functions workflow lab with retries, timeout and compensation.
- [ ] Define least-privilege IAM, KMS/Secrets Manager, logs/metrics and IaC.
- [ ] Test in local mocks first; use a dedicated AWS sandbox only after explicit setup and approval. No live banking integrations.

### P1 — Production failure simulations

- [ ] Consumer outage, lag growth, restart and recovery.
- [ ] Poison message, retry exhaustion, DLQ and controlled replay.
- [ ] Provider timeout with unknown payment outcome and reconciliation.
- [ ] Outbox publisher crash between database commit and publish.
- [ ] Redis unavailable/stale and cache stampede.
- [ ] Database pool exhaustion, lock contention and slow query.
- [ ] Circuit breaker, bulkhead, rate limiting and backpressure.
- [ ] Million-transaction synthetic load/capacity exercise with measured bottlenecks.
- [ ] AML alert and governed case workflow with synthetic data, audit and human decision ownership.

### P2 — Banking product capabilities

- [ ] Customer onboarding, KYC/CDD/EDD workflow implementation.
- [ ] Account and deposit product lifecycle.
- [ ] Beneficiary and transfer workflows.
- [ ] Payment orchestration and simulated provider adapters.
- [ ] BBPS bill-payment simulator.
- [ ] Transaction history and statements.
- [ ] Cards and card lifecycle simulator.
- [ ] Loans and repayment schedules.
- [ ] Reconciliation, audit, fraud and reporting.

### P2 — Rewards and commerce

- [ ] Rewards points ledger, earn/redeem/expiry/reversal, tiers, offers and reconciliation.
- [ ] Product catalogue, categories, pricing and search.
- [ ] Inventory reservation, expiry and concurrency controls.
- [ ] Cart and order lifecycle.
- [ ] Payment/order saga, cancellation, returns and refunds.
- [ ] Notifications and duplicate event protection.

### P2 — Engineering platform and frontend

- [ ] React + TypeScript banking UI and API integration.
- [ ] REST, SOAP and gRPC examples and API contracts.
- [ ] JMS, Kafka, RabbitMQ and cloud messaging comparisons plus practical labs.
- [ ] PostgreSQL, JPA/Hibernate, JDBC/jOOQ, Redis and NoSQL decision records.
- [ ] Docker and Compose; Kubernetes, Helm and operational labs.
- [ ] GitHub Actions build, quality, security and deployment pipelines.
- [ ] Linux, networking, Git, Maven and production troubleshooting lessons.
- [ ] On-prem, AWS and Azure architecture/deployment tracks.

### P2 — Security, testing and operations

- [ ] Complete agreed test progression: UT → IT → black-box → white-box → API → UI component → UI automation/E2E → regression → performance → security.
- [ ] Add JaCoCo coverage and SonarQube quality checks; distinguish line, branch and business-rule coverage.
- [ ] Add OWASP-aligned security tests, dependency/SCA checks and secret scanning.
- [ ] Add authentication, authorization, tenant isolation, audit and data protection.
- [ ] Add observability: structured logs, metrics, traces, SLOs, dashboards and alerts.
- [ ] Add load/capacity, resilience, backup/restore and disaster recovery evidence.
- [ ] Add incident runbooks, release/rollback and operational readiness review.

### P3 — AI engineering

- [ ] Spring AI foundations and model integration.
- [ ] Embeddings, vector databases, retrieval and RAG.
- [ ] Document intelligence and knowledge base.
- [ ] Tool calling, MCP and agent workflows.
- [ ] AI evaluation, prompt injection defence, data governance and audit.
- [ ] AI gateway and safe banking assistant using synthetic data.

## 4. Master technical skills inventory

The full topic-level matrix is maintained in [docs/TECHNICAL_SKILLS_MATRIX.md](TECHNICAL_SKILLS_MATRIX.md). It explicitly tracks Java/JVM, Spring, microservices, HLD/LLD/system design, SQL/databases, Redis/caching, messaging, React/TypeScript, testing, Docker/Kubernetes, AWS/Azure/on-prem, CI/CD, security, observability, DSA, BFS, AI engineering and engineering leadership. Learning coverage, executable application implementation and operational validation are separate status dimensions. The matrix is mandatory scope and must be updated with evidence; planned topics must not be represented as implemented.

## 5. Planned learning tracks

These are curriculum commitments, not completed application features.

- [ ] BFS: banking foundations, customer/KYC, deposits, lending, payments/settlement, cards/acquiring, ledger/accounting/treasury, wealth/insurance/pensions, digital channels, fraud/risk/compliance and banking technology.
- [ ] Java 17: collections, concurrency, JMM, JVM/JIT/GC, exceptions, streams, NIO, performance and profiling.
- [ ] DSA: complexity, arrays/strings, lists, maps/sets, stacks/queues, sorting/searching, trees, heaps, tries, graphs, BFS/DFS, shortest path, greedy, backtracking, DP and interview problems.
- [ ] Spring: IoC/DI, Boot auto-configuration, MVC, AOP, Security, transactions, validation, Actuator, Data JPA, webhooks and testing.
- [ ] Data access: JPA specification/Hibernate provider, JDBC, jOOQ, SQL tuning, transactions, locking, caching and migrations.
- [ ] APIs: REST, SOAP, gRPC, HTTP status/error contracts, versioning, authentication and rate limiting.
- [ ] Messaging: JMS, Kafka, RabbitMQ, SQS/SNS, EventBridge, outbox/inbox, CDC and delivery semantics.
- [ ] AWS: Lambda, API Gateway, IAM, VPC, S3, SQS, SNS, EventBridge, Step Functions, DynamoDB, RDS/Aurora, ElastiCache, KMS, Secrets Manager, CloudWatch, X-Ray, CloudTrail, WAF, networking, cost and DR.
- [ ] Distributed systems: consistency, CAP/PACELC, partitioning, ordering, retries, consensus, locks/fencing, backpressure and failure detection.
- [ ] Frontend, containers, Kubernetes, CI/CD, Linux, cloud, observability and AI engineering.

## 6. Architecture and delivery rules

1. Build one integrated digital banking application, not disconnected sample repositories.
2. Keep Java 17 as the baseline unless an explicit upgrade decision is recorded.
3. Inspect existing paths and code before creating or changing files.
4. Use Maven-standard source and test folders; use dedicated learning track folders.
5. Create an ADR for material technology and architecture decisions.
6. Use synthetic data only. No real funds, real customer PII, production credentials or live payment integrations.
7. The ledger is the financial source of truth. Cache never authorizes a debit.
8. A payment timeout is an unknown outcome, not proof of failure. Never blindly retry a financial debit.
9. Do not claim exactly-once delivery. Use idempotency, durable state, outbox/inbox and reconciliation.
10. Unit tests first. Do not start integration testing until unit-test exit criteria pass.
11. Work on isolated branches and PRs; avoid overlapping file ownership. Merge only after required CI succeeds and reviewable changes are inspected.
12. Update this tracker, `docs/PROJECT_PROGRESS.md`, relevant learning indexes and architecture docs in the same PR.
13. Report what is actually implemented, tested, merged, deployable and operationally ready as separate statuses.
14. No claims of background/continuous development between scheduled sessions.

## 7. End-of-session report template

Every development session must end with:

### Completed
- Exact files/features changed.
- Commit/PR/merge links.
- Tests and CI results, including run links.

### In progress
- Branch/PR and current CI state.
- Remaining review or implementation work.

### Pending / To do
- Highest-priority unfinished tasks.
- Dependencies or blockers.

### Next planned task
- One clearly scoped next task and its acceptance criteria.

### Risks / not verified
- Runtime, integration, security, performance or cloud items not yet tested.

## 8. Acceptance criteria for a completed application feature

A feature is complete only when applicable criteria are satisfied:
- Business requirements and acceptance criteria documented.
- HLD/LLD, data model, API/event contracts and ADR updated.
- Implementation committed to a feature branch and merged after review.
- Unit tests pass; integration tests pass when applicable.
- Negative, edge, concurrency and failure cases covered.
- Security, authorization and sensitive-data handling reviewed.
- Metrics/logging/tracing and operational recovery documented.
- Build/runtime validation and deployment evidence recorded.
- Relevant tracker items checked with evidence.

**Current overall status:** The repository has a Java 17 foundation, initial account/ledger domain code, several learning tracks and production scenario documentation. The complete banking application, executable webhook delivery, executable Lambda workloads, database integration, frontend, cloud deployment and production readiness remain unfinished.
