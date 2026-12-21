# BFS Lesson 11B — Webhook subscriptions and durable event contracts

**Track:** Banking and Financial Services / Payments / Partner Integrations  
**Baseline:** Java 17, Spring Boot, PostgreSQL 16  
**Implementation scope:** Subscription and event persistence foundation. Outbound HTTP delivery is not implemented by this lesson.

## 1. Banking use case

A merchant or payment partner wants a notification when a simulated payment reaches a terminal state. The bank must retain the event and the partner's subscription so delivery can be retried after an application or network failure.

A webhook is a notification channel, not the financial source of truth. The payment lifecycle and posted ledger remain authoritative.

## 2. Subscription model

A subscription contains:
- Subscription ID and owner/customer ID.
- HTTPS callback endpoint.
- A bounded set of event types, for example `payment.succeeded` and `payment.failed`.
- A secret-manager reference used to resolve the HMAC key at delivery time.
- ACTIVE or DISABLED status, creation/update timestamps and optimistic version.

The database stores a reference, never the secret value. Disabling a subscription increments its version with a compare-and-set update. A stale operator update must fail instead of overwriting a concurrent change.

## 3. Event envelope

An event has a globally unique event ID, event type, schema version, occurrence time, resource type/ID and the exact payload bytes.

Why retain raw bytes in BYTEA rather than parse and reserialize JSON?

HMAC signatures are calculated over the exact request body (often timestamp + separator + raw bytes). Re-serializing JSON can change whitespace, escaping, property order or number formatting and therefore invalidate a signature. Validate the JSON envelope at ingress, then preserve the original bytes for signing and delivery.

Use decimal strings for monetary values. Do not put PAN, CVV, PIN, access tokens, credentials or unnecessary customer PII in an event.

## 4. Transaction and duplicate handling

- Insert subscription metadata and all event-type rows in one transaction.
- Use a unique event ID; duplicate IDs are conflicts, not overwrite requests.
- Persist a new subscription at version zero.
- Disable using `WHERE subscription_id = ? AND version = expected_version`.
- A zero-row update means the record was concurrently modified or is missing.
- Never delete posted financial events to make a notification problem disappear.

The current repository uses JDBC and Liquibase. JPA is not required for this narrow persistence path; JDBC makes transaction and SQL behaviour explicit.

## 5. Security boundary

Syntactic HTTPS validation is necessary but not sufficient. Before allowing a customer-controlled URL:
- Resolve all A/AAAA records and reject loopback, private, link-local, multicast, reserved and cloud metadata addresses.
- Revalidate DNS at connection time to mitigate DNS rebinding.
- Disable redirects or validate every redirect target.
- Apply egress network controls, connection/read timeouts and response-size limits.
- Keep secrets in a secret manager and rotate them without exposing them in logs.
- Redact endpoint credentials and response bodies from operational logs.

These endpoint protections and outbound HTTP delivery are follow-up implementation tasks. The current domain model alone must not be exposed as a production endpoint-registration API.

## 6. Delivery semantics

A remote receiver may process an event and lose its HTTP response. The sender cannot know whether the effect occurred. Delivery is therefore at-least-once, not exactly-once.

The next delivery increment needs:
- Durable delivery rows per (subscription, event).
- Claim leases with `FOR UPDATE SKIP LOCKED`.
- Attempt count, next-attempt time, sanitized failure category and response status.
- Bounded exponential backoff with jitter and Retry-After handling.
- Stable event ID on every retry.
- Dead-letter/exhausted state, alerting and audited replay.
- Per-endpoint concurrency/rate limits and circuit breaking.

Receiver systems must apply the business effect and record the event ID under a unique constraint in one local transaction.

## 7. Production test scenarios

1. Duplicate event ID does not replace the original bytes.
2. Concurrent disable requests: only the expected version succeeds.
3. Event type subscription rows commit or roll back with the parent subscription.
4. A webhook receiver processes the request but the response is lost; retry uses the same event ID.
5. Endpoint DNS changes between validation and delivery; connection-time policy blocks the private target.
6. Secret rotation occurs between attempts without changing the immutable event body.
7. A slow endpoint cannot exhaust all worker threads or database connections.

## 8. Current implementation boundary

This increment persists subscription metadata and immutable event envelopes and verifies optimistic disable semantics. It does not yet implement event fan-out, HTTP delivery, HMAC key resolution, SSRF/DNS rebinding protection, delivery retries or operator replay. HMAC signing/verification remains in a separate open PR and is not assumed to be merged.
