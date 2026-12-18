# Project Progress

This document distinguishes repository changes from planned work. A feature is not considered complete merely because it appears on the roadmap.

## Repository foundation

| Item | Status | Evidence |
|---|---|---|
| GitHub repository and description | Created and verified | https://github.com/nktmane8/enterprise-banking-platform |
| Java 17 Spring Boot application skeleton | Committed | `banking-platform/` |
| Maven build definition | Committed | `banking-platform/pom.xml` |
| TransferAmount value object | Committed | `account/domain/TransferAmount.java` |
| TransferAmount unit tests | Committed; initial CI run succeeded before account additions | `TransferAmountTest.java` |
| CustomerId and AccountId value objects | Committed; latest CI validation pending | customer/account domain packages |
| BankAccount lifecycle aggregate | Committed; latest CI validation pending | `account/domain/BankAccount.java` |
| Account lifecycle unit tests | Committed; latest CI validation pending | `BankAccountTest.java` |
| GitHub Actions Java 17 workflow | Committed and triggered | `.github/workflows/ci.yml` |
| Learning Academy lessons | Committed | `learning-academy/` |
| Architecture and safety principles | Documented | `docs/architecture/PRINCIPLES.md` |

## Current milestone: M0 — Application and domain foundation

**Implemented:** Java 17 Spring Boot application skeleton, Maven configuration, Actuator health configuration, transfer amount validation, customer/account identifiers, account lifecycle aggregate, JUnit 5 unit tests and a Java 17 GitHub Actions workflow.

**CI evidence:** the initial CI run for the application skeleton completed successfully. A subsequent run covering the account lifecycle changes was observed in progress at the time of this update. Do not treat the new tests as passed until that run completes successfully.

**Not yet verified:** latest full Maven test result, application startup and Actuator health response.

**Not implemented:** persistence, customer registration use case, account APIs, ledger, transfers, authentication, database, messaging, Redis, frontend, containers and deployment.

## Testing gate

Unit tests remain the current focus. Integration testing will start only after the current domain unit-test suite has executed successfully, failures have been resolved and the business rules have sufficient unit coverage.

## Next milestones

1. Confirm the latest Java 17 CI run and fix any failures.
2. Complete customer/account domain unit-test coverage.
3. Design the double-entry ledger and its invariants before implementing money movement.
4. Add persistence and integration tests after unit-test exit criteria are met.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when relevant tests have actually run and passed. It is deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.
