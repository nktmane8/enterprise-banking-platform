# Learning-Only Project Policy

## Purpose

This repository is a learning platform and a simulated banking case study. It is not a production banking system, a deployable financial product, or a source of operational banking controls.

## Hard boundaries

1. No production deployment. Do not add production deploy workflows, production deployment manifests, release automation, production environment definitions or production credentials.
2. Synthetic data only. All customers, accounts, identifiers, balances, transactions, events and documents must be fabricated examples.
3. No real integrations. Do not connect to real banks, payment networks, card processors, KYC/AML providers, customer databases or production message brokers.
4. Local/test infrastructure only. PostgreSQL, Kafka, Redis and other dependencies are for local development, isolated test containers or disposable learning environments.
5. No real credentials or secrets. Commit only clearly fake examples in configuration templates. Never commit API keys, tokens, certificates, private keys or connection strings containing real credentials.
6. No production readiness claims. Security, resilience, consistency, observability and performance topics are educational exercises. A passing CI pipeline does not certify the application for production use.
7. No live financial activity. The platform must never initiate, settle, reconcile or represent real financial transactions.

## Allowed engineering practices

Teach production-grade engineering concepts in an isolated simulation: domain modelling, immutability, validation, concurrency, transaction boundaries, idempotency, event-driven design, testing, observability and security threat modelling. These are learning objectives, not authorization to use the repository in production.

## Review checklist

Every new feature PR must confirm:
- Synthetic data and deterministic test fixtures only.
- No production endpoint, deployment target, secret or real provider integration.
- No deployment workflow or production release automation added.
- README and learning documentation continue to identify the repository as learning-only.
- Tests run locally or in CI without access to real financial systems.
