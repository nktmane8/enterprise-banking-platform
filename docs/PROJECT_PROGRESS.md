# Project Progress

This document distinguishes repository changes from planned work. A feature is not considered complete merely because it appears on the roadmap.

## Repository foundation

| Item | Status | Evidence |
|---|---|---|
| GitHub repository | Created | https://github.com/nktmane8/enterprise-banking-platform |
| Java 17 Spring Boot application skeleton | Committed | `banking-platform/` |
| Maven build definition | Committed | `banking-platform/pom.xml` |
| TransferAmount domain value object | Committed | `account/domain/TransferAmount.java` |
| Unit tests for TransferAmount | Committed, not yet executed in this environment | `TransferAmountTest.java` |
| Learning Academy starter documentation | Committed | `learning-academy/` |
| Architecture and safety principles | Documented | `docs/architecture/` |

## Current milestone: M0 — Repository and application foundation

**Implemented:** initial Java 17 Spring Boot application, Maven configuration, health endpoint configuration, immutable transfer amount value object and JUnit 5 tests.

**Not yet verified:** Maven compilation, test execution, application startup and Actuator health response. These require a build execution environment.

**Not implemented yet:** customer/account persistence, ledger, transfer API, authentication, database, messaging, Redis, frontend, containers and deployment.

## Next milestones

1. Execute and verify the Maven unit-test suite.
2. Complete UT coverage for domain rules before starting integration tests.
3. Add domain model and account/customer use cases.
4. Design the double-entry ledger and its invariants before implementing money movement.
5. Introduce PostgreSQL and integration tests only after the relevant unit-test work is stable.

## Definition of done

A feature is marked implemented only when code is committed. It is marked tested only when the relevant tests have actually run and passed. It is marked deployable only after build and runtime validation. Operational readiness additionally requires security, observability, recovery and runbook evidence.
