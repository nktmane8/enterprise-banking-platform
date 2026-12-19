# Lesson 10 — Exposing Internal Transfers Through a Secure REST API

## Business context

A bank needs a customer-facing command endpoint to initiate an internal transfer. The API must not become a second implementation of money movement: the existing application service owns idempotency, authorization, account locking, balance projection updates, double-entry journal posting and the transactional outbox write.

This lesson adds a thin HTTP adapter around that application service. Examples use synthetic customer and account identifiers only.

## Command contract

`POST /api/v1/transfers`

Example request:

```json
{
  "idempotencyKey": "mobile-app-transfer-000045",
  "sourceAccountId": "00000000-0000-0000-0000-000000000201",
  "destinationAccountId": "00000000-0000-0000-0000-000000000202",
  "sourceCurrency": "INR",
  "destinationCurrency": "INR",
  "amount": "250.00"
}
```

The request deliberately has no `customerId` or `initiatedBy` field. The initiating customer is resolved from the authenticated servlet `Principal`. Trusting a customer ID supplied in JSON would permit an insecure direct-object authorization pattern.

## Response semantics

| Situation | HTTP status | Stable error/result |
|---|---:|---|
| New transfer committed | 201 Created | Transfer ID and SUCCEEDED status |
| Same idempotency key and same command | 200 OK | Original transfer ID, replayed=true |
| Same key with a different command | 409 Conflict | IDEMPOTENCY_CONFLICT |
| Missing/invalid authenticated principal | 401 Unauthorized | UNAUTHENTICATED |
| Authenticated customer does not own source account | 403 Forbidden | TRANSFER_FORBIDDEN |
| Account does not exist | 404 Not Found | ACCOUNT_NOT_FOUND |
| Account unavailable or request conflicts with current state | 409 Conflict | ACCOUNT_UNAVAILABLE |
| Insufficient available balance | 422 Unprocessable Entity | INSUFFICIENT_FUNDS |
| Invalid identifiers, currency or amount | 400 Bad Request | INVALID_REQUEST |

The API returns a transfer resource identity; it does not expose persistence entities or raw SQL errors.

## Internal request flow

1. The servlet container supplies a trusted authenticated principal.
2. The controller parses its stable customer UUID and creates the application command.
3. The application service reserves the idempotency key and detects replay or payload conflict.
4. For a new command, it locks source and destination account rows in deterministic order.
5. It checks source ownership, account and ledger status, currency and available balance.
6. It updates both balance projections, posts the balanced journal, advances transfer/idempotency state and inserts the outbox event in one PostgreSQL transaction.
7. The controller maps the result to 201 or 200. It does not retry the command itself.

## Production controls and boundaries

- **Authentication:** this API requires a trusted `Principal`. The controller fails closed when it is missing or does not contain the expected customer UUID.
- **Important deployment boundary:** the HTTP adapter does not itself implement OAuth2/OIDC, JWT signature and issuer/audience validation, MFA, session management or an identity provider. Do not expose the application publicly until an approved Spring Security/resource-server integration populates the principal and is tested.
- **Authorization:** source-account ownership is checked again inside the transactional application service. Hiding account IDs in the UI is not authorization.
- **Idempotency:** the durable database reservation is authoritative. A client retry after a lost response must reuse the same key and exact command.
- **Atomicity:** the HTTP layer has no transaction. The application service owns the single transaction spanning idempotency, account projections, journal and outbox.
- **Timeout:** a client timeout does not prove failure. The client should query transfer status or retry with the same idempotency key; it must not generate a new key blindly.
- **Validation:** Jakarta Bean Validation bounds the idempotency key, UUID and currency formats, and amount string length/integral digits before command creation. The domain remains authoritative for positivity, currency-specific fraction precision and the PostgreSQL NUMERIC(19,4) maximum. Amounts use decimal strings, never binary floating point. Cross-currency requests are rejected until an explicit FX workflow exists.
- **Error hygiene:** the transfer advice is scoped to this controller and returns stable generic messages. Never return exception text, SQL, stack traces, account identifiers, ledger state, credentials or internal account details. Avoid account-enumeration signals by keeping missing/unavailable account messages non-specific.
- **Abuse controls:** rate limiting, request-size limits, audit correlation, API gateway policies and per-customer velocity controls remain required deployment capabilities.

## Failure scenarios to reason about

1. **Response lost after commit:** client retries with the same key; the service returns the original transfer and does not post again.
2. **Same key, changed amount:** return 409; never reinterpret an existing key as a new transfer.
3. **Principal missing:** return 401 before calling the application service.
4. **Principal spoofing attempt in JSON:** ignored because the command actor comes only from the trusted principal.
5. **Concurrent debits:** row locks and the balance check in the service serialize competing transfers; PostgreSQL integration tests exercise overspending prevention.
6. **Journal or outbox insert fails:** the application transaction rolls back the reservation, lifecycle, account projections and all journal/outbox writes.
7. **API gateway timeout:** do not convert an unknown outcome into FAILED; recover through idempotent replay/status inquiry.

## Implementation map

- HTTP request/response DTOs: `banking-platform/src/main/java/com/enterprisebanking/transfer/api/`
- Controller and error mapping: `TransferController`, `TransferApiExceptionHandler`
- Transactional use case: `TransferOrchestrationService`
- PostgreSQL integration coverage: `PostgresTransferOrchestrationTest`
- API contract tests: `TransferControllerTest`
- Architecture decision: `docs/architecture/adr/ADR-0013-internal-transfer-http-api.md`

## Exercises

1. Add a GET transfer-status endpoint without leaking another customer's transfer.
2. Add a versioned OpenAPI contract and backward-compatibility checks.
3. Integrate OAuth2 resource-server JWT validation; test invalid signature, issuer, audience, expiry and missing scope.
4. Add per-customer rate limiting and audit correlation IDs.
5. Add black-box tests for malformed JSON, oversized body, unknown currency and duplicate requests.
6. Explain why the controller must not write balances or journals directly.

## Senior interview defence

**Why is the controller thin?** HTTP transport concerns should not duplicate financial invariants. The application service is the single command boundary for authorization, idempotency, locking and ledger consistency.

**Why is 200 returned for a replay instead of 201?** The replay did not create a new resource or a second financial movement. It returns the existing command result.

**Does an authenticated principal eliminate authorization checks?** No. Authentication establishes identity; the application service still verifies ownership of the debit account under the same transaction that performs the transfer.

**Does a 201 response mean the whole payment ecosystem settled?** No. This slice is an internal same-currency book transfer. External rails, settlement and provider uncertainty are separate workflows.

## Official references

- [Spring Framework — MVC Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)
- [Spring Framework — Exception Handling](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html)
- [OWASP API Security Top 10](https://owasp.org/API-Security/)
- [RFC 9110 — HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110)
