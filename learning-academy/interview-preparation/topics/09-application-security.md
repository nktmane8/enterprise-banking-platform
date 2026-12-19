# Application and API Security — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## Explain JWT structure and validation.

**Model answer**

A signed JWT commonly contains Base64URL-encoded header, payload and signature. The payload is encoded, not encrypted. Validate signature, allowed algorithm, issuer, audience, expiry and required claims. Use TLS, short access-token lifetimes, key rotation and secure refresh-token handling.

---

## What is the difference between rate limiting and throttling?

**Model answer**

Rate limiting defines an allowed request quota over a window. Throttling slows, delays or rejects traffic when a policy or capacity threshold is reached. Return HTTP 429 for exceeded client quotas and include Retry-After when meaningful.
