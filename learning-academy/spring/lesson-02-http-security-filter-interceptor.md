# Spring MVC HTTP Security — Filters, Interceptors and JWT Resource Servers

> Track: Spring Boot / Security / HTTP Engineering
> Baseline: Java 17 and Spring Boot 3.5

## 1. Learning outcomes

By the end of this lesson, you should be able to:

- Explain the difference between a servlet `Filter` and a Spring MVC `HandlerInterceptor`.
- Configure an OAuth2 JWT resource server with issuer, JWKS and audience validation.
- Require a transfer-write scope for financial transfer endpoints.
- Propagate a bounded correlation ID through MDC and HTTP responses.
- Add safe default response headers and request-size limits.
- Explain why controller identity checks are not a substitute for authentication.
- Test correlation, header, scope and unauthenticated-request behaviour.

## 2. Filter versus interceptor

A servlet `Filter` wraps the servlet request pipeline and is suitable for concerns that apply across MVC and non-MVC resources:

- Correlation-ID generation and validation
- MDC context
- Servlet-level request or response wrapping
- Authentication infrastructure

A `HandlerInterceptor` runs around Spring MVC handler execution and is suitable for MVC-specific concerns:

- Security response headers
- Handler timing
- MVC audit metadata
- Controller-level request accounting

The platform implements both layers:

- `CorrelationIdFilter` accepts a correlation ID only when it matches a bounded safe character set.
- `SecurityHeadersInterceptor` adds `no-store`, frame denial, MIME sniffing protection, CSP, referrer policy and request timing.
- `SecurityConfiguration` configures stateless OAuth2 JWT authorization.

## 3. Authentication and authorization

Authentication proves who is calling. Authorization decides what the authenticated caller may do.

The transfer API uses a JWT resource server:

1. Validate the token signature against the configured JWKS endpoint.
2. Validate issuer and expiry.
3. Validate the configured audience.
4. Require `SCOPE_transfers.write`.
5. Use the validated JWT `subject` as the internal customer identifier.

The application must not accept a customer or account owner supplied in the request body as proof of identity.

| Claim | Example check | Failure |
|---|---|---|
| Signature | Validate against JWKS | 401 |
| `iss` | Match configured issuer | 401 |
| `exp` | Unexpired token | 401 |
| `aud` | Contain configured banking API audience | 401 |
| `scope` | Contain `transfers.write` | 403 |

Issuer and JWKS endpoints must be supplied by deployment configuration. The placeholder issuer is not a production identity provider.

## 4. Correlation IDs

Correlation IDs allow logs across a gateway, API, database and downstream broker to be associated.

Rules:

- Reuse a caller-supplied ID only after validation.
- Generate a UUID when input is missing or unsafe.
- Bound length and character set.
- Never place raw authorization headers or token contents in logs.
- Remove MDC values after the request completes.
- Echo the ID in `X-Correlation-ID` when exposing it to the caller.

Example:

```text
X-Correlation-ID: bank-transfer-123
```

## 5. Security headers

The interceptor applies conservative API headers:

```text
Cache-Control: no-store
Pragma: no-cache
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: no-referrer
Content-Security-Policy: default-src 'none'; frame-ancestors 'none'
Cross-Origin-Opener-Policy: same-origin
```

Browser UI use may require a more nuanced CSP and CORS policy. An API-only default should not be copied to a frontend without mapping the frontend's script, style and origin requirements.

## 6. Request limits

The platform configures header and body limits at the server boundary:

- 16 KB maximum HTTP request header size
- 1 MB maximum multipart file size
- 1 MB maximum multipart request size
- 1 MB maximum form POST size

These are baseline controls, not substitutes for application-specific schema limits or gateway-level rate limiting.

## 7. Banking design example

A transfer request contains:

- Idempotency key
- Source account
- Destination account
- Currencies
- Amount

It must not contain a customer or initiating-actor field. The filter validates the transport context, the resource server validates the token, the scope check authorizes the operation, and the application resolves the customer UUID from the JWT subject.

The source account ownership check remains a separate domain/application authorization control.

## 8. Failure scenarios

| Scenario | Required result |
|---|---|
| Missing bearer token | 401 |
| Invalid signature | 401 |
| Wrong issuer | 401 |
| Missing or wrong audience | 401 |
| Missing `transfers.write` scope | 403 |
| JWT subject is not a UUID | 401 |
| Unsafe correlation ID | Generate a new ID |
| Oversized request | Reject by server controls |
| Duplicate transfer | Same authenticated command and idempotency key replay returns 200 |

## 9. Implementation map

- Resource-server and MVC configuration: `banking-platform/src/main/java/com/enterprisebanking/security/SecurityConfiguration.java`
- Correlation-ID filter: `banking-platform/src/main/java/com/enterprisebanking/security/CorrelationIdFilter.java`
- Security-header and audit interceptor: `banking-platform/src/main/java/com/enterprisebanking/security/SecurityHeadersInterceptor.java`
- JWT-backed customer resolution: `banking-platform/src/main/java/com/enterprisebanking/transfer/api/TransferController.java`
- Configuration: `banking-platform/src/main/resources/application.yml`
- Tests: `banking-platform/src/test/java/com/enterprisebanking/security/HttpSecurityInterceptorFilterTest.java`

## 10. Exercises

1. Add a MockMvc test for missing JWT scope.
2. Add tests for wrong issuer, wrong audience and expired JWT.
3. Verify that MDC is cleared after a failed request.
4. Configure an external test identity provider and validate real JWKS rotation.
5. Add an API Gateway or reverse-proxy rate-limit test.
6. Add tenant isolation and account ownership tests.
7. Add redaction tests for authorization headers and JWT claims.

## 11. Interview follow-ups

- Why do filters run before controllers?
- What is the difference between authentication and authorization?
- Why validate audience as well as signature?
- Why should JWT subject not be accepted blindly from an HTTP body?
- When should correlation IDs be generated at an edge rather than inside an application?
- Which security controls belong in the app, gateway and infrastructure?

## 12. Production boundary

This implementation proves the application integration and unit-test layer. Production deployment still requires:

- A real issuer and JWKS endpoint
- Audience and scope policy from the identity team
- Key rotation and issuer failover
- TLS termination and trust policy
- Token-lifetime and MFA policy
- Rate limiting and abuse controls
- Centralized structured logs and trace propagation
- Security testing and secret scanning
