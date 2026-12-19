# Project Progress

This document distinguishes repository changes from planned work. A feature is not considered complete merely because it appears on the roadmap.

> **Latest verified state (2026-12-19):** main is `90a4997686a82e790c3ee915440013e096422998`. PRs #18, #23, #24 and #27 are merged; PRs #25 and #26 remain open and conflict with main. Their recorded CI runs passed on old heads, not on the synchronized integration branch. The integration branch `integration/pr25-pr26-current-main-2026-12-19` now contains the REST API and rebuilt workstream inventory; its focused controller tests pass (8 tests, JDK 23 with release 17), while full current-head CI remains pending.

## Repository foundation

| Item | Status | Evidence |
|---|---|---|
| GitHub repository and description | Created and verified | https://github.com/nktmane8/enterprise-banking-platform |
| Java 17 Spring Boot application skeleton | Committed | banking-platform/ |
| Maven build definition | Committed | banking-platform/pom.xml |
| TransferAmount value object and tests | Committed; tests passed in earlier Java 17 CI | account/domain/ |
| CustomerId and AccountId value objects | Committed | customer/domain/ |
| BankAccount lifecycle aggregate and tests | Committed; tests passed in earlier Java 17 CI | account/domain/ |
| Double-entry ledger domain | Committed; domain invariants covered by unit tests | banking-platform/src/main/java/com/enterprisebanking/ledger/domain/ |
| Ledger unit tests | 16 test cases; Java 17 CI passed in run #33 | [JournalEntryTest.java](https://github.com/nktmane8/enterprise-banking-platform/blob/main/banking-platform/src/test/java/com/enterprisebanking/ledger/domain/JournalEntryTest.java) / [CI run #33](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378752540) |
| Chart of accounts domain foundation | Merged in PR #15 | Immutable ledger account categories, normal-balance rules, validation and ACTIVE → CLOSED lifecycle; 17 focused unit tests |
| Ledger architecture decision and state diagram | Committed | docs/architecture/adr/ and docs/architecture/diagrams/ |
| Banking and Financial Services (BFS) curriculum | Curriculum, foundation lesson and customer onboarding/KYC lesson committed | learning-academy/banking-financial-services/ |
| DSA graph lessons | Breadth-First Search and Depth-First Search lessons committed; DFS branch CI passed | learning-academy/dsa/ |
| Java/JVM learning | JVM runtime memory lesson committed; Java 17 CI passed | learning-academy/java/lesson-03-jvm-runtime-memory.md |
| Parallel branch workflow | Branching, PR, quality gate and merge policy documented | docs/engineering/PARALLEL_BRANCH_WORKFLOW.md |
| Durable transfer lifecycle persistence | Merged in PR #17; integrity follow-up PR #19 is open | PR #17's original repository tests use H2. PR #19 adds PostgreSQL 16 Testcontainers lifecycle validation and immutable snapshot hardening; [CI #50453158080](https://github.com/actions/runs/50453158080) passed 106 tests. Transfer/ledger orchestration remains pending |
| Durable transfer idempotency reservation | Merged to `main` in PR #14 | JDBC repository and Liquibase schema; Java 17 CI passed |
| Durable transfer lifecycle persistence | Merged to `main` in PR #17; integrity follow-up in open PR #19 | JDBC repository, Liquibase schema and optimistic version update; PR #19 adds PostgreSQL 16 Testcontainers coverage and immutable snapshot checks, with [Java 17 CI #50453158080](https://github.com/actions/runs/50453158080) passing 106 tests. Financial transaction orchestration remains pending |
| Webhook HMAC signing foundation | Merged in [PR #18](https://github.com/nktmane8/enterprise-banking-platform/pull/18) | HMAC-SHA256 over timestamp + exact body bytes; timestamp window, strict header parsing and constant-time comparison. No delivery worker, durable replay protection, key rotation or endpoint security yet |
| Transfer lifecycle persistence integrity hardening | Open PR #19; Java 17 CI run [#50453158080](https://github.com/actions/runs/50453158080) passed: 106 tests, 0 failures/errors/skips | Test-first validation of immutable snapshots, legal transitions, PostgreSQL 16 repository behavior, DB timestamp precision and amount-scale equivalence |
| PostgreSQL idempotency integration validation | Merged to `main` | Six PostgreSQL 16 Testcontainers tests and Java 17 CI passed |
| Chart of accounts domain foundation | Merged to `main` in PR #15 | Immutable ledger account categories, normal-balance rules, validation and ACTIVE → CLOSED lifecycle; persistence and posting integration remain pending |
| Production engineering scenario playbook | 20 scenario families committed; PR #5 CI passed and PR merged | [Playbook](learning-academy/production-engineering/README.md) / [PR #5](https://github.com/nktmane8/enterprise-banking-platform/pull/5) |
| Spring webhook lesson | Merged after PR #6 CI passed | learning-academy/spring/lesson-01-webhooks.md |
| AWS Lambda/serverless lesson | Merged after PR #6 CI passed | learning-academy/aws/lesson-01-lambda-serverless.md |
| Java 17 GitHub Actions workflow | Committed and triggered on pushes | .github/workflows/ci.yml |

## Agent handoff and parallel-work automation

Durable transfer idempotency reservation was merged to `main` in PR #14. PostgreSQL 16 Testcontainers validation was merged in PR #16. Durable transfer lifecycle persistence was merged in PR #17; Java 17 CI run [#50451951201](https://github.com/actions/runs/50451951201) passed. The lifecycle repository's original PR #17 tests used H2 only. PR #19 adds PostgreSQL 16 Testcontainers verification and immutable snapshot hardening; its Java 17 CI run [#50453158080](https://github.com/actions/runs/50453158080) passed 106 tests with zero failures, errors or skips. Transactional transfer/ledger orchestration remains pending.

Production observability learning was merged in PR #13 after Java 17 CI run [#50449997360](https://github.com/actions/runs/50449997360) passed. The lesson is educational content only; no runtime telemetry pipeline, dashboards or alerts are implemented.

Future agents must update this progress report and `docs/PROJECT_TRACKER.md` in their feature PR, never on `main`. They must record exact branch, commit, PR, test count and CI run result. Planned, implemented, tested, merged and deployable statuses remain separate.

## Current milestone: M5 foundation — ledger domain slice

**Implemented in code:** ledger account and journal identifiers, positive exact LedgerAmount, debit/credit side, immutable JournalLine, draft/posted JournalEntry, per-currency balancing validation and compensating reversal creation.

**Important boundary:** the Java aggregate validates in-memory business invariants. It does not yet provide database uniqueness, concurrent posting protection, durable append-only enforcement, exactly-once processing or prevention of duplicate reversals across requests. Those require persistence constraints and transactional application logic.

**Ledger rules documented:** every currency balances independently; posted journals are not edited; corrections use compensating entries; balances are derived from the ledger or rebuildable projections. The ledger remains the source of truth.

**Testing:** The first 15 ledger unit tests passed in Java 17 GitHub Actions run [#19](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378350187). The 16-test suite, including rejection of reversal-of-reversal, passed in [Java CI run #33](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378752540) on commit 7a6fad42fc3e2a4f598f9d091b4fb3859e32bc6c. The earlier 18 account/money tests also passed. PostgreSQL Testcontainers integration tests for durable transfer idempotency are in progress on `test/postgresql-idempotency-integration`; ledger persistence integration tests have not started.

## Production engineering scenarios

A dedicated scenario playbook covers 20 production incident families, including slow microservices, million-transaction peaks, consumer outages, idempotency, AML alert/case management, payment timeouts, database contention, Redis outages, Kafka lag, poison messages, outbox recovery, fraud false positives, disaster recovery and sensitive-data incidents. Each scenario defines diagnosis, containment, recovery, prevention, observability and tests. AML material is an engineering learning model only; regulatory policy and decisions remain with qualified compliance/legal teams.

## Spring webhooks and AWS serverless

Two sequential learning lessons were authored on branch `feature/spring-webhooks-aws-lambda` and merged in [PR #6](https://github.com/nktmane8/enterprise-banking-platform/pull/6), after [CI run #50381157676](https://github.com/actions/runs/50381157676) passed:

- Spring webhooks: inbound/outbound contracts, event envelope/versioning, outbox-backed delivery, retry classification, at-least-once delivery, idempotent receivers, ordering, HMAC signatures, replay defence, SSRF controls, Spring MVC/WebClient responsibilities, persistence model, tests and operational metrics.
- AWS Lambda: Java 17 execution model, synchronous/asynchronous/event-source invocation, cold starts, concurrency, event source mappings and partial batch failures, API Gateway, SQS, SNS, EventBridge, Step Functions, S3, DynamoDB, Kinesis/MSK, IAM, VPC, KMS, observability, IaC, testing, cost and Lambda-versus-container trade-offs.

**Status boundary:** the original webhook and Lambda lessons are learning documents, not executable delivery or AWS workloads. The HMAC-SHA256 foundation is merged in [PR #18](https://github.com/nktmane8/enterprise-banking-platform/pull/18). It is not wired to a delivery worker and does not provide durable event-ID deduplication, key rotation, retries or SSRF protections. AWS labs remain unimplemented. AWS labs should use a sandbox account or local mocks and must not connect to live banking systems.

## Banking and Financial Services (BFS) track

BFS means **Banking and Financial Services** throughout this project. The initial curriculum index and Lesson 01 — Introduction to Banking and the Financial System are committed under `learning-academy/banking-financial-services/`. The curriculum map includes banking foundations, customers/KYC, deposits/accounts, lending, payments/settlement, cards/acquiring, ledger/accounting/treasury, wealth/insurance/pensions, digital channels, risk/fraud/compliance, and banking technology/architecture. Lesson 01 includes official learning references and a practical transfer lifecycle exercise. Lesson 02 — Customer Onboarding and KYC is authored with customer/party modelling, CDD/EDD concepts, workflow states, failure handling, a safe simulation lab and official reference entry points. The remaining modules are mapped but not yet authored in full.

The existing Breadth-First Search page is a DSA algorithm lesson only. It is intentionally separate under `learning-academy/dsa/`; it does not define the BFS domain curriculum.

## Verified repository folder conventions

- Production code: banking-platform/src/main/java/com/enterprisebanking/<bounded-context>/domain/
- Unit tests: banking-platform/src/test/java/com/enterprisebanking/<bounded-context>/domain/
- Architecture decisions: docs/architecture/adr/
- Architecture diagrams: docs/architecture/diagrams/
- Java lessons: learning-academy/java/
- Banking and Financial Services lessons: learning-academy/banking-financial-services/
- DSA lessons: learning-academy/dsa/
- Spring lessons: learning-academy/spring/
- AWS lessons: learning-academy/aws/
- Production engineering scenarios: learning-academy/production-engineering/

New lesson files use dedicated track folders and are linked from the Academy index.

## Parallel branch workflow and merge record

| Scope | Pull request | Merge commit | CI |
|---|---|---|---|
| BFS customer onboarding/KYC | [#1](https://github.com/nktmane8/enterprise-banking-platform/pull/1) | 3a169eb8c3ed02eef68cd3788a8133f28ed80b41 | Run #34 passed |
| DSA DFS | [#2](https://github.com/nktmane8/enterprise-banking-platform/pull/2) | 4cbc0f43b61ffcfd1513d21ed85d9c921c31e636 | Run #35 passed |
| Java JVM memory | [#3](https://github.com/nktmane8/enterprise-banking-platform/pull/3) | 88aaf58e2362c1a4122f381e103542cfbb616b7e | Run #36 passed |
| Parallel branch workflow | [#4](https://github.com/nktmane8/enterprise-banking-platform/pull/4) | c356f123fa968ec402a53f31c7e0b881cabb5533 | Run #37 passed |
| Production engineering scenario playbook | [#5](https://github.com/nktmane8/enterprise-banking-platform/pull/5) | ee2101d50f5120df475da2dfbe21c5e18a2cc110 | Run #47 passed |

## Project delivery tracker

The permanent [Project Delivery Tracker](PROJECT_TRACKER.md) was merged to `main` in [PR #7](https://github.com/nktmane8/enterprise-banking-platform/pull/7) after [Java 17 CI run #50381555333](https://github.com/actions/runs/50381555333) passed. It records completed work, in-progress work, prioritized pending/to-do items, planned learning tracks, acceptance criteria and the required end-of-session report. Keep it synchronized with every feature PR.

## Application startup and Actuator smoke test

Merged in [PR #8](https://github.com/nktmane8/enterprise-banking-platform/pull/8); Java 17 CI run [#50445998071](https://github.com/actions/runs/50445998071) passed. The @SpringBootTest test starts the application context, injects Actuator HealthEndpoint and asserts aggregate health is UP. This is not an HTTP /actuator/health test and does not validate a deployed runtime. Scope and follow-up checks are documented in docs/engineering/APPLICATION_STARTUP_HEALTH_TEST.md.

## Transfer request domain — initial implementation

PR #9 merged the opaque bounded IdempotencyKey, validated TransferRequest and deterministic SHA-256 TransferRequestFingerprint. The request requires distinct source/destination accounts, matching source/destination currencies and an amount currency matching the source. Cross-currency transfers are rejected until an explicit FX workflow is designed. Fingerprint canonicalization normalizes equivalent decimal representations and includes the initiating customer, accounts, currencies and amount; the idempotency key is excluded because it identifies the logical operation rather than its payload.

Unit tests cover required fields, same-account rejection, currency mismatch, cross-currency rejection, key validation, stable fingerprints and payload changes. Java 17 GitHub Actions CI run [#50446312718](https://github.com/actions/runs/50446312718) passed. PR #9 was merged after the final Java 17 CI run [#50446455109](https://github.com/actions/runs/50446455109) passed. Durable idempotency reservation is implemented in PR #14. Complete transfer execution, transactional ledger posting, balance authorization and concurrent debit protection are not yet implemented. Design boundary: docs/architecture/adr/ADR-0002-transfer-idempotency-boundary.md. Learning: learning-academy/banking-financial-services/03-transfer-idempotency-foundations.md.

## Not yet verified

- HTTP /actuator/health response from a running web server and deployed application runtime.
- PostgreSQL/Testcontainers idempotency verification is in progress on `test/postgresql-idempotency-integration`; complete transfer execution, transactional ledger posting and concurrent debit protection remain pending.
- Durable transfer lifecycle persistence and optimistic concurrency control.
- PostgreSQL persistence and integration tests.
- Database-enforced immutability, idempotency and concurrency controls.
- Executable webhook delivery and Lambda application labs.
- Cloud deployment, IAM policies and AWS regional service behaviour.

## Testing gate

Unit tests remain the current focus. Integration testing starts only after the current domain unit-test suite passes and business-rule failures are resolved. After that, follow the agreed sequence: integration, black-box, white-box, API, UI component, UI automation/E2E, regression, performance and security testing.

## Next milestones

1. Implement simulated outbound webhook domain and delivery workflow; unit tests first.
2. Complete PostgreSQL/Testcontainers verification of the merged idempotency reservation, then implement transactional transfer processing and concurrent balance protection.
3. Design durable outbox/inbox and consumer outage/recovery simulations.
4. Add AML alert and case-management domain design using synthetic data, controlled access and audit trails.
5. Continue ledger account/chart-of-accounts rules and test boundaries.
6. Design persistence and transactional posting before PostgreSQL integration tests.
7. Begin PostgreSQL integration testing only after the ledger persistence design and unit-test gate are approved.
8. Start AWS Lambda labs with a Java 17 handler and SQS partial-batch/DLQ exercise using mocks or a sandbox.
9. Continue BFS with deposit products, account lifecycle, payments and settlement; verify authoritative sources for every regulated topic.
10. Continue DSA with shortest-path algorithms, graph representations and progressively harder problems.
11. Expand Java/JVM with class loading, JIT, garbage collection and Java Memory Model lessons.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when relevant tests have actually run and passed. It is deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.


## Transfer lifecycle state machine — current feature branch

PR #10 merged a generated TransferId, explicit TransferStatus values and an immutable Transfer aggregate. It permits INITIATED → PROCESSING/FAILED; PROCESSING → PENDING/UNKNOWN/SUCCEEDED/FAILED; PENDING → PROCESSING/UNKNOWN/SUCCEEDED/FAILED; UNKNOWN → PENDING/SUCCEEDED/FAILED; and SUCCEEDED → REVERSED. FAILED and REVERSED are terminal in this initial model. Failure requires a nonblank failure code and timestamps cannot move backwards.

The aggregate is an in-memory domain model only. It does not persist lifecycle state, execute transfers, authorize balances, perform ledger posting, or protect against concurrent updates across application instances. Marking a transfer REVERSED is permitted only after a compensating ledger journal has been posted by the future application workflow. The 15 lifecycle unit-test methods passed in Java 17 GitHub Actions run [#50446736244](https://github.com/actions/runs/50446736244). Design: docs/architecture/adr/ADR-0003-transfer-lifecycle-state-machine.md. Learning: learning-academy/banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md.


## Production observability learning — merged

The Java 17/Spring Boot lesson covering metrics, structured logs, distributed traces, RED/USE, cardinality, SLIs/SLOs/error budgets, incident triage, alerting and safe instrumentation was merged in PR #13 after Java 17 CI run [#50449997360](https://github.com/actions/runs/50449997360) passed. This is learning content only; no production telemetry pipeline, dashboard, alert or runtime instrumentation is claimed.

The technical skills matrix is merged in PR #12, durable transfer idempotency reservation in PR #14, chart-of-accounts domain foundation in PR #15, and observability learning in PR #13. PostgreSQL idempotency integration verification is in progress; transfer execution and transactional ledger coordination remain pending.

## Master technical skills matrix

The mandatory topic-level inventory is maintained in [docs/TECHNICAL_SKILLS_MATRIX.md](TECHNICAL_SKILLS_MATRIX.md). It covers Java/JVM, Spring, microservices, system design, SQL and persistence, Redis/caching, messaging, React/TypeScript, testing, Docker/Kubernetes, AWS/Azure/on-prem, CI/CD, security, observability, DSA, Banking and Financial Services, AI engineering and engineering leadership. Each topic has separate Learning, Application and Operations statuses. This prevents a lesson from being mistaken for implemented functionality, or committed code from being mistaken for tested/deployable/operationally validated capability.

The matrix is maintained on `main` and is not an implementation status. The next application-code priorities are merging the PostgreSQL-verified idempotency fix, transactional transfer orchestration, chart-of-accounts persistence and concurrent-safe ledger posting.


## Chart of accounts — domain foundation merged

PR #15 adds an immutable `LedgerAccount` model with ASSET, LIABILITY, EQUITY, INCOME and EXPENSE categories, category-derived normal balances, bounded account-code/name validation, control-character rejection and ACTIVE → CLOSED lifecycle rules. The domain prevents new postings through a closed account when the posting workflow invokes its guard. Seventeen JUnit 5 tests cover category mapping, normalization, invalid inputs, lifecycle and timestamp edge cases. PR #15 merged as `ed6cf57eb721814c74918105c4ff4af3c1c3b8e6`; Java 17 CI run [#50450387705](https://github.com/actions/runs/50450387705) passed all 84 repository tests.

ADR-0004 and BFS Lesson 05 document the accounting model, debit/credit semantics, examples, multi-currency balancing and production boundaries. This remains a domain foundation: database uniqueness, legal-entity scoping, hierarchy, transactional posting validation, journal persistence, projections and reconciliation remain pending.


## Latest integrated delivery snapshot — 2026-12-19

| Capability | Main-branch state | Evidence and remaining boundary |
|---|---|---|
| Transfer lifecycle persistence | Merged and PostgreSQL-tested | PR #19; stale/fabricated snapshots, immutable request and optimistic concurrency validated. |
| Append-only ledger journal persistence | Merged and PostgreSQL-tested | PR #20; transactional rollback and append-only protections implemented. |
| Atomic internal transfer orchestration | Merged and PostgreSQL-tested | PR #21; deterministic account locks, ownership/funds checks, projections, journal, idempotency and outbox in one transaction. |
| Outbox/inbox/reconciliation | Merged and PostgreSQL-tested | PR #22; Kafka adapter merged in PR #23. Reconciliation records discrepancies but does not auto-correct. |
| Kafka transport adapter | Merged | PR #23; original exact-head CI run #50460332589 passed. |
| PostgreSQL runtime-role SQL execution | Merged | PR #24; original exact-head CI run #50460159262 passed. |
| Webhook HMAC foundation | Merged | PR #18; original exact-head CI run #50453416724 passed. Durable event-ID replay protection remains separate. |
| Internal transfer REST adapter | In progress; PR #25 open | Head `304992b161e6e05014ddc088a0f764dcddc4fb8e`; CI run #50464326581 passed on that head, but the branch conflicts with current main. |
| Workstream reconciliation | In progress; PR #26 open | Head `0c42f0f7c224511e6cadcda4c3a20049a4ba90fd`; CI run #50464684206 passed on that head, but its dated inventory is stale and the branch conflicts with current main. |

The main branch has no configured identity provider or OAuth2/JWT resource-server validation yet. The new HTTP adapter must fail closed without a trusted principal and must not be exposed publicly until authentication integration is completed and tested.
