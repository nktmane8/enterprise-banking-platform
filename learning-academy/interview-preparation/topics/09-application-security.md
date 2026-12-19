# Application and API Security — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## CIMPACT answer standard

> **Answer standard:** Apply [CIMPACT](../../../../docs/TECHNICAL_ANSWER_FRAMEWORK.md) to substantial answers. Cover all six dimensions where relevant; tailor complexity, correctness, alternatives and operational depth to this topic. Include a Developer and Lead perspective plus senior follow-ups for important questions.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## Explain JWT structure and validation.

**Model answer**

A signed JWT commonly contains Base64URL-encoded header, payload and signature. The payload is encoded, not encrypted. Validate signature, allowed algorithm, issuer, audience, expiry and required claims. Use TLS, short access-token lifetimes, key rotation and secure refresh-token handling.

---

## What is the difference between rate limiting and throttling?

**Model answer**

Rate limiting defines an allowed request quota over a window. Throttling slows, delays or rejects traffic when a policy or capacity threshold is reached. Return HTTP 429 for exceeded client quotas and include Retry-After when meaningful.
