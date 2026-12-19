# Spring Webhooks — Design, Delivery and Production Implementation

> Track: Spring Boot / Distributed Systems / Banking Integration  
> Baseline: Java 17 and Spring Boot. Examples use synthetic events and simulated receivers only.

## 1. Learning outcomes

By the end of this lesson, you should be able to:
- Explain inbound webhooks versus outbound webhook delivery.
- Design a versioned event contract and secure it with HMAC signatures.
- Deliver events asynchronously without holding a banking request open.
- Handle duplicate delivery, retries, ordering, endpoint outages and unknown outcomes.
- Build an auditable delivery lifecycle using a transactional outbox.
- Test webhook security, correctness, resilience and operational behaviour.

## 2. What is a webhook?

A webhook is an HTTP callback: one system sends an HTTP request to a URL registered by another system when an event occurs.

Example: after a simulated payment reaches `SUCCEEDED`, the Payment service publishes a `payment.succeeded` event. A merchant integration receives an HTTP POST at its registered callback URL.

A webhook is not a replacement for a message broker:
- A broker is normally internal infrastructure for durable service-to-service messaging.
- A webhook is an HTTP integration contract across an application boundary.
- A robust design commonly uses an internal broker or outbox-backed worker to deliver external webhooks.

### Inbound and outbound

| Direction | Meaning | Banking example |
|---|---|---|
| Inbound | Another system calls our endpoint | Simulated payment provider sends a status notification |
| Outbound | Our platform calls a subscriber endpoint | Notify a merchant that a payment completed |

## 3. Why use webhooks, and who uses them?

Use them when a partner needs near-real-time notification without continuously polling an API. Common consumers include merchant platforms, billers, payment partners, notification systems and enterprise integration teams.

Do not use them as the authoritative financial ledger. The ledger and durable payment state remain the source of truth. A webhook is a notification that a state transition occurred; consumers must be able to query or reconcile the authoritative resource.

## 4. Event contract

Use a stable envelope. Keep the event identifier independent from the business resource identifier.

```json
{
  "id": "evt_01J_SYNTHETIC",
  "type": "payment.succeeded",
  "version": 1,
  "occurredAt": "2026-12-19T10:15:30Z",
  "producer": "payment-service",
  "resource": {
    "type": "payment",
    "id": "pay_demo_123"
  },
  "data": {
    "status": "SUCCEEDED",
    "currency": "INR",
    "amount": "1250.00"
  }
}
```

Contract rules:
- Use a globally unique event ID and stable event type.
- Include schema version and event occurrence time.
- Use decimal strings for money; never binary floating point.
- Minimize personal and sensitive data. Prefer a resource reference over a full customer record.
- Define optional versus required fields and compatibility rules.
- Never include credentials, PAN, CVV, PIN, access tokens or unnecessary customer PII.

## 5. Outbound delivery architecture

Recommended flow:

1. A business transaction updates its state and inserts an outbox event in the same database transaction.
2. A publisher claims unpublished outbox records and dispatches them to a durable queue.
3. A webhook delivery worker loads the event and eligible subscriber endpoints.
4. The worker creates a delivery-attempt record and signs the exact request body.
5. It sends an HTTP POST with a strict timeout.
6. A 2xx response marks the delivery as acknowledged.
7. Retryable failures are rescheduled with backoff and jitter.
8. Exhausted deliveries move to a dead-letter/review state; operators can inspect and safely replay them.

The outbox prevents the dual-write gap between committing a payment and publishing its notification. It does not make the remote HTTP call exactly-once.

## 6. Delivery state machine

Suggested states:

- PENDING
- IN_PROGRESS
- DELIVERED
- RETRY_SCHEDULED
- EXHAUSTED
- DISABLED

A lease or claim timeout is needed so a worker crash does not leave a delivery permanently IN_PROGRESS. Claiming must be concurrency-safe. Persist attempt number, next-attempt time, response status, latency and a sanitized error category.

### Retry classification

| Receiver result | Suggested handling |
|---|---|
| 2xx | Acknowledge delivery |
| 3xx | Do not blindly follow redirects; apply explicit endpoint policy |
| 400/401/403/404/422 | Usually configuration or contract failure; do not retry indefinitely |
| 408/425/429 | Retry according to policy; respect Retry-After where valid |
| 5xx | Retry with bounded exponential backoff and jitter |
| Connect/read timeout | Outcome may be unknown; retry with the same event ID |

A receiver may process an event and lose its response. The sender cannot infer that processing failed. Therefore delivery is normally **at least once**, and duplicate notifications are expected.

## 7. Idempotency and ordering

Receiver requirements:
- Store processed event IDs under a unique constraint.
- Apply the business effect and record the event ID in one local transaction.
- Return success for a duplicate already processed event.
- Reject the same event ID if the payload conflicts with the previously accepted payload; log and investigate.
- Do not use timestamps alone as an ordering guarantee.

If per-resource ordering is required, define an aggregate/resource sequence number and serialize delivery per key. Global ordering is expensive and usually unnecessary. A later event may arrive before an earlier one after retries; consumers must detect gaps or fetch current resource state.

## 8. Signature and endpoint security

A common HMAC scheme signs the timestamp plus the exact raw request bytes:

`signature = HMAC_SHA256(secret, timestamp + "." + rawBody)`

Send headers such as:
- `X-Webhook-Id`
- `X-Webhook-Timestamp`
- `X-Webhook-Signature: v1=<hex>`

Receiver validation:
1. Read the raw bytes before JSON re-serialization.
2. Parse the timestamp and enforce a small clock-skew window.
3. Recompute the HMAC using the active and, during rotation, previous key.
4. Compare signatures using a constant-time comparison.
5. Reject stale/replayed requests; use event ID uniqueness as a second defence.
6. Never log the secret or full sensitive payload.

Additional controls:
- HTTPS only; validate certificates.
- Encrypt secrets at rest and rotate keys with a documented overlap window.
- Authenticate endpoint registration and verify ownership using a challenge.
- Prevent SSRF: block loopback, link-local, private and metadata-service addresses unless explicitly allowed; validate DNS results and re-check after resolution; restrict ports and redirects; defend against DNS rebinding.
- Apply tenant isolation, per-endpoint quotas, payload size limits and outbound egress controls.
- Do not let a subscriber supply arbitrary headers that can override Host, Authorization or internal routing headers.

## 9. Spring Boot implementation map

Suggested package ownership when implementation begins:

```text
webhook/
  api/
    WebhookSubscriptionController.java
    WebhookInboundController.java
  application/
    RegisterSubscriptionUseCase.java
    DispatchWebhookUseCase.java
    VerifyWebhookSignatureUseCase.java
  domain/
    WebhookEvent.java
    WebhookSubscription.java
    WebhookDelivery.java
    DeliveryStatus.java
  infrastructure/
    persistence/
    http/
    signing/
    messaging/
    scheduling/
```

Spring components and responsibilities:
- Spring MVC `@RestController`: inbound webhook endpoint and subscription management API.
- `WebClient`: outbound HTTP delivery with connection/read/response timeouts. Do not block servlet threads while waiting for remote systems.
- `@Transactional`: persist business state and outbox record atomically; keep remote HTTP calls outside the database transaction.
- Scheduler or message listener: claim and dispatch due deliveries.
- Spring Security: authenticate subscription-management APIs and protect inbound callbacks where applicable.
- Bean Validation: validate event metadata and subscription configuration.
- Actuator/Micrometer: expose delivery counters, latency, retries and queue depth.
- Configuration properties: timeouts, retry policy, body limits and feature switches; no hard-coded secrets.

Avoid relying on an in-memory `@Async` task as the only durability mechanism. A process restart can lose work.

## 10. Persistence model (initial design)

- `webhook_subscription`: tenant, endpoint URL, subscribed event types, status, secret reference, created/updated timestamps.
- `outbox_event`: event ID, type, schema version, aggregate ID, sequence, payload, occurred time, publication state.
- `webhook_delivery`: delivery ID, event ID, subscription ID, state, attempt count, next attempt, lease expiry, last status and sanitized error.
- `webhook_delivery_attempt`: attempt number, started/completed times, HTTP status, latency and sanitized outcome.

Use unique constraints for event ID and (event ID, subscription ID). Index due deliveries by state and next-attempt time. Retention and payload deletion policies must be explicit.

## 11. Reliability and operational concerns

- Bound worker concurrency and outbound connection pools.
- Apply per-endpoint bulkheads and circuit breakers; one slow subscriber must not starve all subscribers.
- Use bounded retries, exponential backoff, jitter and a maximum delivery age.
- Apply rate limits per tenant and endpoint.
- Support pause/resume, secret rotation, endpoint disablement and audited replay.
- Use a queue/DLQ or durable database scheduler; define redrive controls.
- Treat a timeout as unknown delivery outcome, not proof of non-delivery.
- Reconcile delivery state and allow the receiver to fetch the resource from a protected API.

## 12. Testing sequence

### Unit tests first
- HMAC correctness, malformed signatures, timestamp skew and key rotation.
- Retry classification and backoff calculation.
- Delivery state transitions and attempt limits.
- Event schema validation and payload size rules.
- Duplicate event ID and conflicting payload behaviour.
- SSRF URL validation including IPv4, IPv6, redirects and DNS resolution cases.

### Integration tests second, after unit-test exit criteria pass
- Outbox insert rolls back with the business transaction.
- Concurrent workers cannot permanently claim the same delivery.
- Database lease recovery after simulated worker crash.
- HTTP client behaviour against a local mock receiver.
- Retry scheduling and DLQ persistence.
- Signature verification against the exact transmitted bytes.

### Black-box, API, E2E and non-functional tests
- Receiver accepts valid signature and rejects invalid/replayed signature.
- Duplicate delivery produces one business effect.
- Slow/unavailable endpoint does not block payment processing.
- Load test endpoint fan-out, queue lag, connection pool and database contention.
- Security tests for SSRF, tenant isolation, secret exposure and payload injection.

## 13. Production metrics and alerts

Track:
- webhook_delivery_attempts_total by outcome and event type
- webhook_delivery_success_total and failure_total
- webhook_delivery_latency_seconds (p50/p95/p99)
- webhook_oldest_pending_age_seconds
- webhook_retry_queue_depth and exhausted delivery count
- per-endpoint timeout/rate-limit/error rates
- worker concurrency, connection pool saturation and database claim latency

Alert on oldest pending age, sustained failure ratio, retry backlog growth, DLQ growth and repeated failure of a high-priority subscriber. Do not put tenant secrets or sensitive payloads in metric labels.

## 14. Practical banking lab

Build a simulated merchant webhook for `payment.succeeded`:
1. Create a synthetic payment and commit its state plus outbox event.
2. Dispatch it to a local mock merchant receiver.
3. Sign the request and verify it on the receiver.
4. Make the receiver commit the event ID and business effect atomically.
5. Simulate receiver timeout after it commits.
6. Retry the same event ID and prove the receiver does not apply the effect twice.
7. Simulate 429, 500, endpoint pause, worker restart and DLQ replay.
8. Inspect metrics and delivery audit records.

Acceptance criteria: no lost committed outbox event, duplicate delivery has one business effect, retries are bounded, secrets are never logged, and payment completion does not depend on the merchant endpoint being online.

## 15. Senior interview questions

1. Why is webhook delivery at-least-once rather than exactly-once?
2. What happens if the receiver commits but the HTTP response is lost?
3. Why must signing use the raw request bytes?
4. How do you prevent SSRF when users register callback URLs?
5. How would you preserve ordering for one payment without globally serializing all events?
6. Why should HTTP delivery happen outside the payment database transaction?
7. How do you recover deliveries after a worker crash?
8. How do you rotate signing secrets without dropping in-flight events?
9. How would you isolate a single slow subscriber?
10. When would you choose polling, webhooks, Kafka or a managed event bus?

## 16. References to verify during implementation

- Spring Framework reference: https://docs.spring.io/spring-framework/reference/
- Spring Boot reference: https://docs.spring.io/spring-boot/reference/
- OWASP Server-Side Request Forgery Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html
- HTTP Semantics (RFC 9110): https://www.rfc-editor.org/rfc/rfc9110
- Webhooks are application contracts; there is no single universal webhook protocol. Document the exact signature, retry, ordering and acknowledgement contract used by this platform.


## 17. Implemented Java foundation — HMAC signature contract

The first executable security slice is implemented in `banking-platform/src/main/java/com/enterprisebanking/webhook/security/WebhookSignatureService.java`.

It defines the version-one wire contract:

```text
HMAC-SHA256(ASCII(epoch_seconds) + "." + exact_raw_HTTP_body_bytes)
X-Webhook-Signature: v1=<lowercase hexadecimal digest>
X-Webhook-Timestamp: <canonical epoch seconds>
```

The service uses an injected `Clock` and positive clock-skew window, requires at least 32 secret bytes, rejects non-canonical or stale/future timestamps, rejects malformed/unsupported signature headers, and compares MAC bytes with `MessageDigest.isEqual`. Signing and verification operate on raw bytes so JSON whitespace or serialization changes invalidate the signature.

Unit tests are in `banking-platform/src/test/java/com/enterprisebanking/webhook/security/WebhookSignatureServiceTest.java`. They cover a deterministic HMAC vector, valid verification, raw-body mutation, clock-skew boundaries, malformed headers, wrong secrets and minimum secret length.

**Scope boundary:** this is a tested-by-CI-pending cryptographic utility only. It is not yet connected to Spring MVC, WebClient, subscriptions, key storage/rotation, event-ID replay persistence, SSRF controls, outbox delivery or retry scheduling. Timestamp validation bounds the replay window but does not replace durable receiver idempotency.

Architecture decision: [ADR-0008 — Versioned HMAC contract for outbound webhooks](../../docs/architecture/adr/ADR-0008-webhook-signature-contract.md).

### Suggested answers

1. A sender cannot atomically commit its database change and prove a remote HTTP receiver applied it. Durable retries therefore provide at-least-once delivery; stable event IDs and receiver idempotency make duplicate attempts safe.
2. The receiver may have committed the effect even though the acknowledgement was lost. Retry the same event ID; the receiver should detect the duplicate and acknowledge it without repeating the business effect.
3. Signing the raw bytes ensures both sides authenticate exactly the transmitted body. Parsing and re-serializing JSON can change whitespace, field order or encoding and produce a different signature.
4. Allow only approved schemes/hosts, reject private, loopback, link-local and metadata-service addresses, and validate resolved IPs at connection time. Revalidate redirects or disable them, defend against DNS rebinding, and enforce outbound network policy.
5. Partition or serialize work by payment/aggregate key and include a sequence/version so one payment's events preserve order. Process different keys concurrently; do not globally serialize unrelated payments.
6. Network calls have unbounded latency and can fail while holding database locks. Commit payment state and an outbox record together, then deliver asynchronously with bounded retries.
7. Persist delivery state and claim work with a lease/visibility timeout. After a worker crash, reclaim expired claims and retry the same event idempotently; alert and quarantine exhausted work for controlled recovery.
8. Version keys and include a non-secret key identifier in the signature contract. During rotation, retain the previous verification key for the agreed overlap/in-flight window, switch new signatures to the new key, then retire the old key after delivery and replay windows close.
9. Give each subscriber bounded concurrency, deadlines and retry budgets, and isolate its queue/worker capacity. A slow endpoint should trip its own backoff or circuit breaker without consuming all workers for other subscribers.
10. Polling fits clients that need on-demand state and can tolerate request-driven latency; webhooks push timely updates to external receivers; Kafka suits durable high-throughput ordered streams among cooperating consumers; a managed event bus helps route events across managed integrations. Choose based on ownership, delivery, ordering, scale and operational requirements.
