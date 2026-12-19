# Application startup and health smoke test

## Purpose

The first runtime-quality gate is to prove that the Spring Boot application context can start and that Spring Boot Actuator reports the application health as `UP`.

## Automated check

`banking-platform/src/test/java/com/enterprisebanking/BankingPlatformApplicationTest.java` uses `@SpringBootTest` to bootstrap the real application context and injects Actuator's `HealthEndpoint`. The test asserts that the aggregate health status is `UP`.

This is a context-level smoke test. It exercises Spring Boot configuration and Actuator health contributors available in the current application.

## What this test does not prove

- It does not start an HTTP server or make an HTTP request to `/actuator/health`.
- It does not validate deployment packaging, container startup, ingress, readiness/liveness probes in Kubernetes or cloud infrastructure.
- It does not validate external dependencies because the current application has no configured PostgreSQL, Redis or broker connections.

## Next validation stages

1. Run this test in Java 17 CI.
2. Add an HTTP-level health endpoint test when the web starter and web runtime are introduced.
3. Add dependency-specific readiness checks only when those dependencies are configured.
4. Validate container and deployment health separately when Docker/Kubernetes deployment is implemented.

Do not interpret an `UP` result from this isolated application as production readiness.
