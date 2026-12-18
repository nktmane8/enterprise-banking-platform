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
| Double-entry ledger domain | Committed; new unit tests awaiting CI result | banking-platform/src/main/java/com/enterprisebanking/ledger/domain/ |
| Ledger unit tests | 16 test cases committed; latest CI verification pending | banking-platform/src/test/java/com/enterprisebanking/ledger/domain/JournalEntryTest.java |
| Ledger architecture decision and state diagram | Committed | docs/architecture/adr/ and docs/architecture/diagrams/ |
| BFS learning lesson | Committed | learning-academy/dsa/lesson-01-breadth-first-search.md |
| Java 17 GitHub Actions workflow | Committed and triggered on pushes | .github/workflows/ci.yml |

## Current milestone: M5 foundation — ledger domain slice

**Implemented in code:** ledger account and journal identifiers, positive exact LedgerAmount, debit/credit side, immutable JournalLine, draft/posted JournalEntry, per-currency balancing validation and compensating reversal creation.

**Important boundary:** the Java aggregate validates in-memory business invariants. It does not yet provide database uniqueness, concurrent posting protection, durable append-only enforcement, exactly-once processing or prevention of duplicate reversals across requests. Those require persistence constraints and transactional application logic.

**Ledger rules documented:** every currency balances independently; posted journals are not edited; corrections use compensating entries; balances are derived from the ledger or rebuildable projections. The ledger remains the source of truth.

**Testing:** The first 15 ledger unit tests passed in Java 17 GitHub Actions run [#19](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50378350187). A further test was added for rejecting reversal-of-reversal; the latest 16-test suite is awaiting GitHub Actions verification. The earlier 18 account/money tests also passed. No integration tests have been started.

## DSA track

BFS is now the first DSA lesson under learning-academy/dsa/. It covers graph vocabulary, queue-based traversal, visited handling, shortest path in unweighted graphs, multi-source and bidirectional BFS, connected components, bipartite checking, grid/state-space BFS, complexity, production concerns and interview practice. Remaining DSA algorithms are planned, not yet implemented.

## Verified repository folder conventions

- Production code: banking-platform/src/main/java/com/enterprisebanking/<bounded-context>/domain/
- Unit tests: banking-platform/src/test/java/com/enterprisebanking/<bounded-context>/domain/
- Architecture decisions: docs/architecture/adr/
- Architecture diagrams: docs/architecture/diagrams/
- Java lessons: learning-academy/java/
- DSA lessons: learning-academy/dsa/

New ledger files and the BFS lesson were committed to these matching paths. The repository tree was inspected before the additions; folder names are intentional and follow the existing Maven source/test layout.

## Not yet verified

- Latest combined Java 17 CI result after the additional reversal-of-reversal guard test.
- Application startup and Actuator health response.
- PostgreSQL persistence and integration tests.
- Database-enforced immutability, idempotency and concurrency controls.

## Testing gate

Unit tests remain the current focus. Integration testing starts only after the current domain unit-test suite passes and business-rule failures are resolved. After that, follow the agreed sequence: integration, black-box, white-box, API, UI component, UI automation/E2E, regression, performance and security testing.

## Next milestones

1. Verify the new ledger tests in GitHub Actions and fix any failures.
2. Complete ledger account/chart-of-accounts rules and test boundaries.
3. Design persistence and transactional posting before PostgreSQL integration tests.
4. Continue the DSA track with graph representations, DFS and shortest-path algorithm comparisons.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when relevant tests have actually run and passed. It is deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.
