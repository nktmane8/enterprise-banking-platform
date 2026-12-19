# ADR-0013: Internal Transfer HTTP API Boundary

- **Status:** Proposed
- **Date:** 2026-12-19
- **Decision owners:** Enterprise Banking Platform

## Context

The platform has a transactional application service for internal same-currency transfers, but no HTTP command boundary. Exposing persistence or domain objects directly would couple the API to internal implementation and could allow a caller to choose the acting customer.

## Decision

- Expose `POST /api/v1/transfers` as a thin Spring MVC adapter.
- Obtain the initiating customer exclusively from the authenticated servlet `Principal`; never accept the actor/customer ID in the request body.
- Keep transfer authorization, idempotency reservation, account locking, balance projection updates, journal posting and outbox insertion inside `TransferOrchestrationService` and its database transaction.
- Return HTTP 201 for a newly executed transfer and HTTP 200 for a replay of the same idempotent command.
- Validate request fields at the HTTP boundary with Jakarta Bean Validation: bounded idempotency key, canonical UUIDs, three-letter uppercase currency codes and a decimal amount bounded to 15 integral digits. Domain validation remains authoritative for currency-specific fraction digits and positive amounts.
- Scope the transfer exception advice to this controller and return stable, non-sensitive messages; never return internal exception text, account identifiers or ledger state.
- Return stable machine-readable error codes: 400 invalid request, 401 missing/invalid principal, 403 source-account authorization failure, 404 account missing, 409 idempotency/account-state conflict and 422 insufficient funds.
- Keep this API limited to internal same-currency transfers. FX, fees, external payment rails and provider uncertainty are separate workflows.

## Security boundary

The controller fails closed when no valid customer principal is present. This PR does not implement an identity provider, Spring Security authentication mechanism, OAuth2/OIDC, JWT validation, MFA, rate limiting or tenant-wide authorization policy. The application must not be exposed publicly until an approved authentication integration populates a trusted principal and deployment security controls are validated.

## Consequences

The HTTP adapter is deliberately thin and reuses the existing transactional application service. The controller does not open its own transaction and does not make independent ledger or balance writes. A replay returns the original transfer identity and does not create a second posting.

## Validation

Controller contract tests cover authenticated actor propagation, missing principal, successful creation, idempotent replay, missing/oversized/invalid amount, ownership failure and idempotency conflict. Existing PostgreSQL orchestration integration tests continue to validate atomic posting and concurrent overspending below the HTTP adapter.
