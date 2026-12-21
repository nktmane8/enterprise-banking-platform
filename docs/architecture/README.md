# Architecture

This directory contains the current architecture review, principles, decision records and diagrams for the learning-only modular monolith.

## Start here

- [Architecture audit — 2026-12-21](ARCHITECTURE_AUDIT_2026-12-21.md): scoped evidence-based review, findings, risks and prioritized implementation order.
- [Architecture principles](PRINCIPLES.md): financial correctness, distributed workflow, service-boundary and testing principles.
- [Architecture Decision Records](adr/): decisions and trade-offs. Check each ADR's status before treating a proposal as accepted.
- [Architecture diagrams](diagrams/): transfer, ledger, webhook and messaging sequence diagrams.

## Current architecture

The executable backend is a single Java 17 / Spring Boot Maven application organized as a modular monolith. Feature packages are not independently deployable microservices. PostgreSQL/JDBC is the persistence baseline; Kafka publishing and dispatch are opt-in learning integrations.

## Review discipline

Do not refactor solely to satisfy a pattern. Every proposed boundary change must preserve financial invariants, transaction ownership, idempotency, security and testability. Use synthetic data and disposable local/test infrastructure only. A green CI run is not production certification.
