# Application Security — Interview Questions and Model Answers

Security decisions must be enforced at trusted boundaries and at the resource that owns the data. Examples are educational and use synthetic identities.

## Explain JWT structure and validation

A compact signed JWT commonly has three Base64URL-encoded segments: header, payload and signature. Header identifies token type and signing algorithm/key ID; payload contains claims such as issuer, subject, audience, expiry and scopes; signature protects integrity. Base64URL is encoding, not encryption—anyone holding the token can usually read its claims.

A resource server must validate the signature using trusted keys and an allow-listed algorithm, then validate issuer, audience, expiry/not-before, required claims and authorization scopes/roles. Do not trust a token merely because it parses. Use TLS, short-lived access tokens, key rotation and safe clock-skew policy. Never put secrets or unnecessary personal data in a signed-but-unencrypted JWT.

## OAuth 2.0 versus OpenID Connect

OAuth 2.0 is an authorization framework for delegated access to resources. It defines roles such as resource owner, client, authorization server and resource server, and flows/grants such as Authorization Code with PKCE and Client Credentials. OpenID Connect adds an authentication layer on top of OAuth 2.0, including ID tokens and user identity claims.

An access token is intended for API authorization; an ID token is intended for the client to learn about the authenticated user. Do not send an ID token to an API as if it were an access token unless the API contract explicitly defines that. Validate issuer, audience, signature, expiry and nonce/state where applicable. Use Authorization Code + PKCE for user-facing clients and Client Credentials for service-to-service workloads where appropriate; avoid the deprecated implicit/password grants.

## Access token versus refresh token

Access tokens should be short-lived and scoped to the intended API. Refresh tokens are longer-lived credentials used to obtain new access tokens and require stronger protection. Rotate refresh tokens where supported, detect reuse, revoke sessions and store them securely (for browser clients, consider secure HttpOnly SameSite cookies with CSRF protections depending on architecture). On refresh expiry/revocation, require re-authentication.

Do not store bearer tokens in logs, URLs or insecure browser storage. Define logout/revocation semantics; a self-contained JWT is not automatically revocable before expiry unless backed by denylisting, short lifetimes or key/session controls.

## How does Spring Security process a request?

Spring Security's servlet integration uses a FilterChainProxy that selects a SecurityFilterChain. Filters perform context loading, authentication, exception translation and authorization in configured order. Authentication establishes a principal and authorities; authorization decides whether the request or method is allowed.

A JWT resource server typically extracts a bearer token, delegates validation to a JwtDecoder, converts claims/scopes into authorities and places the authenticated principal in the SecurityContext. Use framework-supported resource-server configuration rather than hand-rolling signature parsing. Configure stateless session policy only when the application truly uses bearer-token stateless authentication; CSRF decisions depend on how credentials are transported.

## Authentication versus authorization

Authentication establishes who/what the caller is. Authorization determines whether that principal can perform an action on a resource. A valid JWT is not proof that the caller owns a particular account or may debit it. Enforce resource-level authorization in the service/domain boundary using trusted identity and ownership/entitlement data. Avoid insecure direct object references by checking authorization for every object ID supplied by the client.

## CSRF versus CORS

CSRF exploits browsers automatically attaching ambient credentials (commonly cookies) to a cross-site request. Use CSRF tokens and SameSite cookie policy where cookie-based authentication is used; disabling CSRF can be appropriate for a strictly stateless bearer-token API where credentials are not automatically attached by the browser, but make that threat-model decision explicitly.

CORS is a browser-enforced policy controlling which origins may read responses. It is not authentication or authorization and does not stop non-browser clients. Configure exact allowed origins, methods and headers; do not combine wildcard origins with credentialed requests.

## Rate limiting versus throttling

Rate limiting defines an allowed request quota over a period or token budget. Throttling slows, queues or rejects traffic when policy/capacity is reached. Return HTTP 429 for exceeded client quotas and include Retry-After when meaningful. Use identity/API key/tenant dimensions rather than only IP when NAT or proxy traffic makes IP unreliable.

A distributed limiter can use Redis with an atomic Lua script or a gateway-native implementation. A local in-memory counter is per-instance and resets on restart. Define fail-open versus fail-closed behaviour if the limiter store is unavailable, and monitor rejected requests and limiter latency.

## Service-to-service security and mTLS

TLS protects transport confidentiality/integrity and authenticates the server; mutual TLS also authenticates the client using certificates. mTLS provides workload identity at the transport layer, but application authorization still needs policy: which service may call which operation and on whose behalf. Rotate certificates, automate issuance/renewal, validate trust chains and SAN identities, and avoid long-lived shared static credentials.

In a service mesh, sidecars/proxies may manage mTLS and policy, but application code must still validate business permissions and protect data access.

## Secrets and key management

Keep signing keys, DB credentials and API secrets out of source control, logs, container images and plaintext ConfigMaps. Use a managed secret store/KMS, least-privilege access, rotation, audit trails and separate keys per environment. Restrict who can read production secrets; avoid exposing secret values in diagnostics. For JWT signing, use asymmetric keys where appropriate so resource servers can verify with public keys without possessing signing capability.

## Password storage and sensitive data

Store passwords with a dedicated password hashing/KDF algorithm such as Argon2id, scrypt or bcrypt with unique salts and tuned cost parameters; do not use fast general-purpose hashes such as SHA-256 alone. Apply MFA and breached-password controls where appropriate. Minimize sensitive data retention, mask it in logs, encrypt data at rest and in transit, and protect backups and heap dumps.

## Security headers and API errors

Use appropriate headers such as HSTS (for HTTPS deployments), Content-Security-Policy for browser content, X-Content-Type-Options and framing protections. Configure them according to the actual client surface. Return generic external error messages while retaining diagnostic detail in access-controlled logs. Avoid revealing whether a username exists in authentication flows.

## Senior/Staff/Architect follow-ups

1. Why is a JWT payload not confidential?
2. What is the difference between an OAuth access token and an OIDC ID token?
3. When is disabling CSRF defensible for an API?
4. Why is CORS not an authorization mechanism?
5. How do you revoke or contain a compromised self-contained JWT?
6. How do mTLS workload identity and application-level authorization complement each other?
