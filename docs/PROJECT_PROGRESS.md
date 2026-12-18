# Project Progress

This document distinguishes repository changes from planned work. A feature is not considered complete merely because it appears on the roadmap.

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
| Ledger architecture decision and state diagram | Committed | docs/architecture/adr/ and docs/architecture/diagrams/ |
| Banking and Financial Services (BFS) curriculum | Curriculum, foundation lesson and customer onboarding/KYC lesson committed | learning-academy/banking-financial-services/ |
| DSA graph lessons | Breadth-First Search and Depth-First Search lessons committed; DFS branch CI passed | learning-academy/dsa/ |
| Java/JVM learning | JVM runtime memory lesson committed; Java 17 CI passed | learning-academy/java/lesson-03-jvm-runtime-memory.md |
| Parallel branch workflow | Branching, PR, quality gate and merge policy documented | docs/engineering/PARALLEL_BRANCH_WORKFLOW.md |
| DSA Breadth-First Search lesson | Committed as a DSA algorithm lesson; not the BFS domain track | learning-academy/dsa/lesson-01-breadth-first-search.md |
| Java 17 GitHub Actions workflow | Committed and triggered on pushes | .github/workflows/ci.yml |

## Current milestone: M5 foundation — ledger domain slice

**Implemented in code:** ledger account and journal identifiers, positive exact LedgerAmount, debit/credit side, immutable JournalLine, draft/posted JournalEntry, per-currency balancing validation and compensating reversal creation.

**Important boundary:** the Java aggregate validates in-memory business invariants. It does not yet provide database uniqueness, concurrent posting protection, durable append-only enforcement, exactly-once processing or prevention of duplicate reversals across requests. Those require persistence constraints and transactional application logic.

**Ledger rules documented:** every currency balances independently; posted journals are not edited; corrections use compensating entries; balances are derived from the ledger or rebuildable projections. The ledger remains the source of truth.

**Testing:** The first 15 ledger unit tests passed in Java 17 GitHub Actions run [#19](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378350187). The 16-test suite, including rejection of reversal-of-reversal, passed in [Java CI run #33](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378752540) on commit 7a6fad42fc3e2a4f598f9d091b4fb3859e32bc6c. The earlier 18 account/money tests also passed. No integration tests have been started.

## Production engineering scenarios

A dedicated scenario playbook now covers 20 production incident families, including slow microservices, million-transaction peaks, consumer outages, idempotency, AML alert/case management, payment timeouts, database contention, Redis outages, Kafka lag, poison messages, outbox recovery, fraud false positives, disaster recovery and sensitive-data incidents. Each scenario defines diagnosis, containment, recovery, prevention, observability and tests. AML material is an engineering learning model only; regulatory policy and decisions remain with qualified compliance/legal teams.

## Banking and Financial Services (BFS) track

BFS means **Banking and Financial Services** throughout this project. The initial curriculum index and Lesson 01 — Introduction to Banking and the Financial System are committed under `learning-academy/banking-financial-services/`. The curriculum map includes banking foundations, customers/KYC, deposits/accounts, lending, payments/settlement, cards/acquiring, ledger/accounting/treasury, wealth/insurance/pensions, digital channels, risk/fraud/compliance, and banking technology/architecture. Lesson 01 includes official learning references and a practical transfer lifecycle exercise. Lesson 02 — Customer Onboarding and KYC is now authored with customer/party modelling, CDD/EDD concepts, workflow states, failure handling, a safe simulation lab and official reference entry points. The remaining modules are mapped but not yet authored in full.

The existing Breadth-First Search page is a DSA algorithm lesson only. It is intentionally separate under `learning-academy/dsa/`; it does not define the BFS domain curriculum.

## Verified repository folder conventions

- Production code: banking-platform/src/main/java/com/enterprisebanking/<bounded-context>/domain/
- Unit tests: banking-platform/src/test/java/com/enterprisebanking/<bounded-context>/domain/
- Architecture decisions: docs/architecture/adr/
- Architecture diagrams: docs/architecture/diagrams/
- Java lessons: learning-academy/java/
- Banking and Financial Services lessons: learning-academy/banking-financial-services/
- DSA lessons: learning-academy/dsa/

New ledger files and the BFS lesson were committed to these matching paths. The repository tree was inspected before the additions; folder names are intentional and follow the existing Maven source/test layout.

## Parallel work and merge record

Four isolated feature branches were created from the same verified main base, each owning a separate path. All four pull requests were merged by squash after their branch CI runs passed:

| Scope | Pull request | Merge commit | CI |
|---|---|---|---|
| BFS customer onboarding/KYC | [#1](https://github.com/nktmane8/enterprise-banking-platform/pull/1) | 3a169eb8c3ed02eef68cd3788a8133f28ed80b41 | Run #34 passed |
| DSA DFS | [#2](https://github.com/nktmane8/enterprise-banking-platform/pull/2) | 4cbc0f43b61ffcfd1513d21ed85d9c921c31e636 | Run #35 passed |
| Java JVM memory | [#3](https://github.com/nktmane8/enterprise-banking-platform/pull/3) | 88aaf58e2362c1a4122f381e103542cfbb616b7e | Run #36 passed |
| Parallel branch workflow | [#4](https://github.com/nktmane8/enterprise-banking-platform/pull/4) | c356f123fa968ec402a53f31c7e0b881cabb5533 | Run #37 passed |

All changes were additive and used their scope-specific folders. The shared learning indexes and this progress file were then updated on main.

## Not yet verified

- Application startup and Actuator health response.
- PostgreSQL persistence and integration tests.
- Database-enforced immutability, idempotency and concurrency controls.

## Testing gate

Unit tests remain the current focus. Integration testing starts only after the current domain unit-test suite passes and business-rule failures are resolved. After that, follow the agreed sequence: integration, black-box, white-box, API, UI component, UI automation/E2E, regression, performance and security testing.

## Next milestones

1. Expand production scenarios into executable failure simulations, starting with idempotent transfer processing and consumer outage/recovery.
2. Add AML alert and case-management domain design using synthetic data, controlled access and audit trails.
3. Continue ledger account/chart-of-accounts rules and test boundaries.

4. Design persistence and transactional posting before PostgreSQL integration tests.
5. Begin PostgreSQL integration testing only after the ledger persistence design and unit-test gate are approved.
6. Continue BFS with deposit products, account lifecycle, payments and settlement; verify authoritative sources for every regulated topic.
7. Continue DSA with shortest-path algorithms, graph representations and progressively harder problems.
8. Expand Java/JVM with class loading, JIT, garbage collection and Java Memory Model lessons.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when relevant tests have actually run and passed. It is deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.
