# External Identity Provider and JWKS Integration

**Status:** Proposed solution design; external issuer integration is not established.  
**Scope:** Trust an external OpenID Connect/OAuth 2.0 issuer for authentication in this learning application. No production use or real customer identities.

## 1. Problem and risk analysis

The repository has JWT/JWKS validation behaviour and tests, but that does not establish a trust relationship with a real external issuer. A locally generated token or test JWKS proves only that code can parse a test shape. It does not prove issuer discovery, key lifecycle, issuer/audience policy, network failure handling or provider interoperability.

Risks include accepting tokens from an unintended issuer, algorithm confusion, trusting unverified claims, stale or unknown signing keys, token-type confusion, unbounded JWKS refreshes and fail-open behaviour during provider outages.

## 2. Security objectives

- Accept access tokens only from explicitly configured trusted issuers.
- Validate signature, allowed algorithm, issuer, audience, expiry and not-before claims.
- Resolve signing keys from the configured issuer's JWKS endpoint and support rotation.
- Reject unknown key IDs, unsupported algorithms, malformed tokens and wrong issuer/audience.
- Fail closed when a token cannot be validated.
- Bound outbound discovery/JWKS calls with timeouts and cache policy.
- Map validated provider claims into an internal principal; keep provider-specific claims out of domain logic.
- Keep tests deterministic and independent of public network availability.

## 3. Recommended design

### 3.1 Standard resource-server integration

Prefer Spring Security OAuth2 Resource Server JWT support and a standards-compliant JwtDecoder configured with an explicit issuer and audience validator. Avoid writing custom JWT cryptography or key-selection code unless a proven requirement cannot be met by the framework.

Externalize issuer URI, audience, permitted clock skew, connection/read timeouts and cache/refresh policy. Local profiles should use a disposable test issuer or deterministic mock JWKS endpoint. Never accept an issuer or JWKS URL supplied by the token itself.

### 3.2 Validation pipeline

1. Extract the bearer token.
2. Parse only untrusted header metadata needed to select a candidate key; do not authorize from unverified claims.
3. Select a key by key ID from the configured issuer's trusted JWKS set.
4. Verify the signature using an explicitly allowed algorithm and compatible key type.
5. Validate issuer, audience, expiry, not-before and required token-use/client claims.
6. Map validated subject and approved scopes/roles into an internal principal.
7. Apply authorization separately from authentication.

Do not accept the none algorithm, permit algorithm confusion or treat an ID token as an API access token.

### 3.3 Key rotation and cache behaviour

- Use bounded, standards-aware JWKS caching.
- On an unknown key ID, allow a bounded refresh for normal rotation; prevent refresh-on-every-request amplification.
- If refresh fails and no cached key validates the token, reject authentication.
- Test overlapping old/new keys, new-key activation, old-key retirement, unknown key ID, stale cache and issuer outage.
- Never log raw tokens, private keys or complete sensitive claim sets.

### 3.4 Internal boundaries

Keep a clear adapter boundary:
- External authentication: verified identity from framework security.
- Principal mapper: maps provider claims into stable application subject and permissions.
- Authorization policy: evaluates application permissions and resource ownership.
- Domain services: receive an authenticated actor/context, never raw JWT strings.

This keeps provider migration out of banking domain logic.

## 4. Alternatives

| Option | Assessment |
|---|---|
| Spring Security Resource Server + issuer/JWKS validation | Recommended; mature standards-based integration and less custom cryptography. |
| Hand-written JWT/JWKS verifier | Reject; high risk of key-selection, algorithm, cache and claim-validation defects. |
| Static shared API key | Not equivalent to federated user authentication. |
| Trust locally signed development tokens in every environment | Reject; environment confusion can create a trust bypass. |

## 5. Implementation plan

1. Inventory current security filters, token configuration, claim mapping and tests.
2. Add issuer/JWKS integration using supported Spring Security components.
3. Add strict issuer, audience, algorithm and clock-skew policy.
4. Add a local disposable OIDC/JWKS test fixture or mock HTTP server.
5. Add key-rotation and provider-outage tests.
6. Add an opt-in sandbox-provider contract test only if provider terms and credentials permit it.
7. Review logs, error responses and environment separation; document safe configuration.

## 6. Acceptance criteria

- [ ] Valid signed access token from configured issuer and audience is accepted.
- [ ] Wrong issuer, audience, signature, algorithm, expiry and not-before are rejected.
- [ ] Unknown key ID is rejected after bounded refresh behaviour.
- [ ] Key rotation works with overlapping keys and old-key retirement.
- [ ] JWKS timeout, network failure and malformed JWKS fail closed.
- [ ] Refresh behaviour is bounded and resists request amplification.
- [ ] Provider claims are mapped through a tested adapter.
- [ ] Logs and error responses do not expose tokens, keys or sensitive claims.
- [ ] Tests run deterministically without public internet access.
- [ ] Exact-head CI and security review pass; the actual provider/sandbox exercised is documented.

## 7. Operations and residual risk

Monitor issuer/JWKS fetch success, refresh latency, cache age, unknown-key rejection and authentication failure categories without logging credentials. Document emergency issuer disablement and key-rotation procedures.

A sandbox integration is not a production trust assessment. Production use additionally requires provider contract review, tenant configuration governance, threat modelling, incident procedures, privacy review and independent security assessment.
