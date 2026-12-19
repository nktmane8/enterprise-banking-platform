# Webhook subscription/event persistence — delivery status

**Reconciled:** 2026-12-19 against the current `main` branch.

## Merged foundations

- **PR #18 — HMAC signature foundation:** merged. HMAC-SHA256 signs the timestamp and exact body bytes, validates timestamp windows and uses constant-time comparison. This is a cryptographic utility, not a complete inbound/outbound webhook security or delivery system.
- **PR #27 — subscription and event persistence:** merged. Includes immutable subscription/event models, JDBC persistence, Liquibase migration 006, optimistic disable transition, duplicate-conflict handling, ADR-0014, sequence diagram, BFS Lesson 11 and runtime database grants.

## Not implemented / not verified

- Endpoint SSRF protection, DNS rebinding defence, egress restrictions and redirect policy.
- Event fan-out, per-subscription delivery records, managed delivery worker, leases, retry/backoff, DLQ and replay.
- HTTP client timeout/response handling, endpoint rate limiting and delivery observability.
- Runtime database role grants have not been executed against a provisioned runtime role.
- Key resolution/rotation and an authenticated webhook management API.
- No external endpoint, broker, AWS secret manager or real customer data is used.

## Validation boundary

The merged persistence and HMAC foundations must not be described as a complete webhook delivery capability. Verify exact-head CI in the merged PR history and add end-to-end delivery, security and recovery tests before promoting the feature to operationally ready.

## Tracker

`docs/progress.md` is the canonical delivery tracker. PR #26 is closed; it is not an active dependency for this workstream.
