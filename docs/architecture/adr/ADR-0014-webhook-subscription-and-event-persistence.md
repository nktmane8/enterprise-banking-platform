# ADR-0014: Durable webhook subscriptions and event envelopes

- Status: Proposed for review
- Date: 2026-12-19
- Scope: Webhook subscription metadata and immutable event-envelope persistence; outbound delivery is a later increment.

## Context

The platform has an HMAC signing/verification foundation under review in PR #18, but it does not yet have a durable subscription and event model. A webhook delivery worker must be able to discover active subscriptions by event type, resolve a signing secret without storing the secret itself, and retrieve the exact event bytes that were accepted for publication.

## Decisions

1. A subscription is owned by a platform customer/tenant identifier and has one HTTPS endpoint, a bounded set of event types, a secret-store reference, an ACTIVE/DISABLED state and an optimistic version.
2. Endpoint validation rejects non-HTTPS schemes, user information, query strings and fragments. This is only syntactic validation. Registration must additionally resolve DNS and reject loopback, link-local, private, multicast, reserved and metadata-service destinations; the worker must defend against DNS rebinding and redirects.
3. The application persists a secret reference, never the HMAC secret. Secret resolution, rotation, access policy and audit belong to a dedicated secret provider integration.
4. Event IDs are globally unique UUIDs. The event type, schema version, occurrence time and resource reference are stored separately from the payload.
5. Payload bytes are stored as PostgreSQL BYTEA, not JSONB. The original bytes must remain unchanged because HMAC verification/signing operates over the exact transmitted body. JSON/schema validation belongs at the event-ingress boundary before persistence.
6. Event payload size is limited to 1 MiB. Event type subscriptions are normalized in a separate table with a composite primary key.
7. Subscription disable uses optimistic version checking. Conflicting updates fail rather than silently overwriting another operator's change.
8. Duplicate subscription identity/owner endpoint and duplicate event ID are rejected. The repository never overwrites a prior event payload.

## Transaction and consistency boundaries

- Subscription metadata and all associated event-type rows are inserted in one database transaction.
- An event is inserted as one immutable row. A duplicate primary key is a conflict, not an update.
- Subscription state changes update status, timestamp and version using the previous version in the WHERE clause.
- This increment does not yet fan out events or perform HTTP calls. No remote network side effect is performed in a database transaction.

## Security and operational boundaries

- Endpoint syntax validation is not an SSRF defence; private-network and metadata-service blocking is a required follow-up before enabling customer-controlled endpoints.
- Secret values must never appear in database rows, logs, exception messages or API responses.
- Runtime database grants must be scoped to SELECT/INSERT and the limited subscription status/version update. Runtime roles must not delete event history.
- Event delivery, leases, retry/backoff, response capture, dead-letter handling, per-endpoint rate limits, circuit breakers and operator replay remain future work.
- Delivery semantics will be at-least-once. Receivers must deduplicate by event ID; exactly-once HTTP delivery is not claimed.

## Verification

The Java 17 test suite adds unit coverage for endpoint/event metadata validation, immutable event bytes, subscription disable semantics and PostgreSQL 16 Testcontainers coverage for subscription/event round trips, duplicate event rejection and optimistic stale-update rejection. Passing these tests validates this persistence slice only, not outbound delivery or endpoint safety.
