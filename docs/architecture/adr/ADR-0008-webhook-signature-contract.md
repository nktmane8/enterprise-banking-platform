# ADR-0008: Versioned HMAC contract for outbound webhooks

- **Status:** Accepted for the initial webhook signing foundation
- **Date:** 2026-12-19
- **Scope:** Deterministic signing and timestamp-window verification of outbound webhook request bytes

## Context

Webhook receivers need to authenticate that a request was produced by a party holding the shared subscription secret and that the signed body was not modified in transit. JSON parsing and re-serialization can change whitespace, property order or escaping, so signing a reconstructed object is not a stable wire-level contract.

A captured valid request must not remain acceptable indefinitely. The receiver therefore needs a timestamp freshness check in addition to an HMAC comparison. Event-ID persistence is a separate control required for durable duplicate suppression.

## Decision

The initial contract uses HMAC-SHA-256 over:

```text
ASCII(epoch_seconds) + "." + exact_raw_HTTP_body_bytes
```

The signature header is:

```text
X-Webhook-Signature: v1=<64 lowercase hexadecimal characters>
X-Webhook-Timestamp: <canonical epoch seconds>
```

Rules:
- Use at least 32 bytes of cryptographically random secret material.
- Sign the exact bytes transmitted; do not parse and re-serialize JSON before verification.
- Require canonical non-negative decimal epoch seconds (no leading zeroes).
- Verify timestamps within a configured positive clock-skew window.
- Compare decoded MAC bytes using a constant-time comparison primitive.
- Reject unsupported versions, malformed hex, malformed timestamps, stale timestamps and future timestamps outside the configured window.
- Treat invalid local secret configuration as an application configuration error; treat malformed or invalid remote headers as verification failure.

## Implementation boundary

The Java 17 implementation is `WebhookSignatureService` under `com.enterprisebanking.webhook.security`. It accepts a `Clock` and clock-skew duration so time-dependent behaviour is deterministic in unit tests.

The service does not:
- store, generate, rotate or retrieve secrets;
- implement key identifiers or overlapping key rotation;
- enforce event-ID replay/deduplication in a database;
- parse HTTP requests or register endpoints;
- enforce HTTPS, SSRF/DNS rebinding, tenant isolation, body-size limits or outbound egress policy;
- deliver events, retry requests or persist delivery attempts.

Those controls belong to subsequent application, infrastructure and operational slices. Timestamp freshness limits replay duration but does not replace durable event-ID idempotency.

## Verification

Unit tests cover a deterministic HMAC vector, valid verification, exact-body-byte sensitivity, past/future clock-skew rejection, malformed headers, wrong-secret rejection and minimum secret length. Java 17 CI evidence will be recorded after the pull request workflow completes.

## Consequences

The signing algorithm and wire contract are explicit and testable without coupling cryptographic correctness to Spring MVC or an HTTP client. The version prefix allows a future protocol version to be introduced deliberately. The service remains a library-level foundation and is not yet wired into an outbound delivery worker or inbound controller.
