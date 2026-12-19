# Webhook subscription/event persistence — delivery status

**Date:** 2026-12-19  
**Branch:** `feature/webhook/subscription-event-persistence`  
**Base SHA:** `c533bf9a978abf3355158a02dbee86538c8f9621`

## Completed in this branch (pending CI)

- Test-first contract: 6 domain unit tests and 4 PostgreSQL 16 Testcontainers integration tests.
- Immutable webhook subscription aggregate with HTTPS URI syntax validation, bounded event types, secret-store references, ACTIVE/DISABLED state and optimistic version.
- Immutable webhook event envelope retaining exact payload bytes for HMAC signing/delivery.
- JDBC persistence for subscriptions, event-type associations and events.
- Liquibase migration 006 with unique keys, status/version/size constraints and lookup indexes.
- Optimistic compare-and-set disable transition and duplicate event/subscription conflict mapping.
- ADR-0014, persistence flow diagram, BFS Lesson 11 and dedicated runtime database grants.

## Not implemented / not verified

- HMAC signer/verifier and key resolution: tracked separately in open PR #18.
- Customer-controlled endpoint SSRF protection, DNS rebinding defense and egress policy.
- Event fan-out, per-subscription delivery records, leases, retry/backoff, DLQ and replay.
- HTTP client timeout, redirect policy, response capture and endpoint rate limiting.
- Runtime role grants have been authored but not executed against a provisioned runtime role.
- No external endpoint, broker, AWS secret manager or real customer data is used.

## Test evidence

Expected new coverage: 10 tests (6 unit + 4 PostgreSQL integration). The branch must not be considered validated until GitHub Actions passes on the final exact head SHA. Test count and CI run link will be recorded after workflow completion.

## Central tracker coordination

PR #26 is still open and already changes `docs/PROJECT_TRACKER.md` and `docs/PROJECT_PROGRESS.md`. This branch deliberately avoids editing those same files to prevent competing changes. The status in this document must be consolidated into the central tracker after PR #26 is merged or its ownership is otherwise resolved.
