# ADR-0005: Modular Monolith to Microservices Extraction

- **Status:** Accepted platform direction
- **Date:** 2026-12-19
- **Scope:** Backend deployment and bounded-context extraction

## Decision

The initial application remains a Java 17 Spring Boot modular monolith. Modules keep independent packages, domain rules and persistence ownership:

- Customer and KYC
- Accounts
- Ledger
- Transfer orchestration
- Rewards
- Orders
- Webhooks
- Operations and observability

Extract a module into a microservice only when a measurable requirement justifies independent deployment or ownership:

- independent scaling;
- independent release or fault-domain isolation;
- different security or regulatory data ownership;
- sustained high throughput or latency;
- a dedicated team and operational ownership.

## Required extraction steps

1. Define an explicit API/event contract and data owner.
2. Move the module's database tables and Liquibase changes.
3. Replace direct Java calls with versioned API or event contracts.
4. Use idempotency, outbox/inbox and reconciliation.
5. Add authentication, authorization, audit and distributed tracing.
6. Prove failure containment and rollback before removing the old module.

## Anti-goals

Do not split classes into services merely to use microservices. Do not share tables, perform cross-service transactions, or claim exactly-once delivery.
