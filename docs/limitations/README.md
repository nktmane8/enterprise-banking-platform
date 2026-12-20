# Engineering Limitation Analysis and Solution Designs

**Status:** Proposed designs — not implemented or verified  
**Project boundary:** Learning-only simulated banking platform; Java 17 / Spring Boot modular monolith; synthetic data and disposable infrastructure only.

This directory turns five known limitations into actionable engineering designs. Each document covers the current gap, threat/problem analysis, recommended architecture, alternatives, implementation sequence, verification strategy, operational considerations and residual risks.

## Documents

1. [External identity provider and JWKS integration](01-identity-provider-and-jwks.md)
2. [Security operations and abuse controls](02-security-operations-and-abuse-controls.md)
3. [Kafka DLT replay and recovery](03-kafka-dlt-replay-and-recovery.md)
4. [Infrastructure deployment and disaster recovery](04-infrastructure-deployment-and-disaster-recovery.md)
5. [Financial correctness and certification boundaries](05-financial-correctness-and-certification-boundaries.md)

## Recommended sequence

| Order | Work | Dependency / rationale |
|---:|---|---|
| 1 | External identity provider | Establish trusted identity before policy enforcement. |
| 2 | Authorization and abuse controls | Build on verified identity and define permitted actions. |
| 3 | Kafka DLT replay | Depends on proven idempotency and domain recovery rules. |
| 4 | Deployment and recovery exercises | Requires stable configuration, security and messaging behaviour. |
| 5 | Financial correctness assurance | Consolidates invariant evidence and independent-review boundaries. |

## Shared engineering rules

- Keep the application labelled a modular monolith unless independently deployable services are actually introduced.
- Use Java 17-compatible implementation and tests unless a later runtime is explicitly approved.
- Use synthetic identities, accounts, transactions and secrets only.
- Keep secrets out of Git, test reports, logs and examples.
- Prefer explicit ports/adapters so local tests do not require public providers or cloud accounts.
- Define failure behaviour and negative tests before declaring a capability complete.
- Use database-backed and broker-backed tests where guarantees depend on PostgreSQL or Kafka.
- Reconcile delivery status into the canonical progress tracker after its current file ownership is released.
- A design document is not implementation evidence. Green CI is not security, banking or regulatory certification.
