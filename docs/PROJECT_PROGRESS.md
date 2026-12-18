# Project Progress

This document distinguishes repository changes from planned work. A feature is not considered complete merely because it appears on the roadmap.

## Repository foundation

| Item | Status | Evidence |
|---|---|---|
| GitHub repository and description | Created and verified | https://github.com/nktmane8/enterprise-banking-platform |
| Java 17 Spring Boot application skeleton | Committed | `banking-platform/` |
| Maven build definition | Committed | `banking-platform/pom.xml` |
| TransferAmount value object | Committed | `account/domain/TransferAmount.java` |
| TransferAmount unit tests | Passed in Java 17 GitHub Actions CI | `TransferAmountTest.java` |
| CustomerId and AccountId value objects | Committed | customer/account domain packages |
| BankAccount lifecycle aggregate | Committed | `account/domain/BankAccount.java` |
| Account lifecycle unit tests | Passed in Java 17 GitHub Actions CI | `BankAccountTest.java` |
| GitHub Actions Java 17 workflow | Committed and triggered | `.github/workflows/ci.yml` |
| Learning Academy lessons | Committed | `learning-academy/` |
| Architecture and safety principles | Documented | `docs/architecture/PRINCIPLES.md` |

## Current milestone: M0 — Application and domain foundation

**Implemented:** Java 17 Spring Boot application skeleton, Maven configuration, Actuator health configuration, transfer amount validation, customer/account identifiers, account lifecycle aggregate, JUnit 5 unit tests and a Java 17 GitHub Actions workflow.

**CI evidence:** GitHub Actions run for commit `193927c5b5104f1747a93a7caae6f82a4d19c95d`, which includes the account lifecycle implementation and unit tests, completed with `success`. The run executes `mvn clean verify` using Java 17. The latest documentation-only commits do not change application code.

**Not yet verified:** application startup and Actuator health response.

**Not implemented:** persistence, customer registration use case, account APIs, ledger, transfers, authentication, database, messaging, Redis, frontend, containers and deployment.

## Testing gate

Unit tests remain the current focus. Integration testing will start only after the current domain unit-test suite has executed successfully, failures have been resolved and the business rules have sufficient unit coverage.

## Next milestones

1. Extend customer/account unit tests for additional business policies and boundaries.
2. Design the double-entry ledger and its invariants before implementing money movement.
3. Add persistence and integration tests after unit-test exit criteria are met.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when relevant tests have actually run and passed. It is deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.
