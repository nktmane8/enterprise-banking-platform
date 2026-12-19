# Platform owner review — 2026-12-19

## Executive decision

**Overall status: foundation is progressing, but the repository does not yet meet the full enterprise banking platform target and is not production deployable.**

The Java 17 build and the exact-head CI for PR #29 pass. That is useful evidence, but it does not establish security readiness, complete message delivery, operational readiness, or completion of the planned product capabilities.

This is a focused owner review of the current mainline architecture and critical money-movement, ledger, outbox/inbox, Kafka and webhook paths, plus the proposed internal-transfer REST API in PR #29. It is not a line-by-line certification of every Java source file or every learning document. The remaining work is explicitly listed below rather than being represented as complete.

## Reviewed areas

- Repository baseline, project tracker, skills inventory and local startup guidance.
- Java 17 / Spring Boot Maven build and GitHub Actions CI.
- Transfer request, amount, idempotency, lifecycle and orchestration boundaries.
- PostgreSQL account locking, balance projections, journal persistence and Liquibase migrations.
- Outbox claim/lease/retry implementation, Kafka publisher/listener and inbox transaction.
- Reconciliation service and webhook HMAC/subscription persistence foundations.
- PR #29 request/response DTOs, controller, exception mapping, tests, ADR, sequence diagram and BFS lesson.
- Status consistency across the legacy project reports and webhook delivery report.

## Findings and disposition

### P1 — Money-domain precision did not match PostgreSQL storage

**Finding:** transfer and ledger amount value objects enforced currency fraction digits but did not cap integral digits. The persistence schema uses `NUMERIC(19,4)`, which supports at most 15 integral digits. An oversized valid Java amount could therefore pass domain validation and fail later with a database numeric overflow.

**Disposition:** fixed on this review branch. `TransferAmount` and `LedgerAmount` now reject values exceeding 15 integral digits. Boundary tests cover the largest supported range and the first overflowing range. The CI run for this branch is still required.

### P1 — Customer-facing transfer API has no authentication implementation

**Finding:** PR #29 correctly obtains the actor from the servlet `Principal` and fails closed when it is missing or not a UUID. However, the application does not yet configure Spring Security/OAuth2 resource-server authentication, token signature/issuer/audience/expiry validation, scope mapping, or a trusted mapping from identity subject to internal `CustomerId`.

**Disposition:** documented, not implemented. This is a **deployment blocker**, not something a controller-only test can solve. Do not expose this endpoint to untrusted clients until the identity integration and security tests are merged.

### P1 — Outbox persistence is present, but a managed dispatcher is not wired

**Finding:** `OutboxDispatchService` has no Spring component annotation and no registration/scheduler/worker reference was found in the current source tree. The outbox row is written atomically with transfer posting, but the current application does not demonstrate a running worker that claims and publishes those rows.

**Disposition:** remains open. Add an explicitly managed worker or scheduled job, bounded batch/lease configuration, shutdown behaviour, metrics, and PostgreSQL integration tests proving multi-worker claim and lease recovery. Until then describe the outbox as persisted, not as end-to-end delivered.

### P2 — Missing-account rollback behaviour lacked orchestration regression tests

**Finding:** the account repository already checks that both requested accounts were found and raises a non-disclosing `TransferAccountNotFoundException`; the reviewed implementation did not have PostgreSQL orchestration tests proving that missing source and destination accounts produce this controlled outcome and roll back the idempotency reservation.

**Disposition:** strengthened on this review branch. The orchestration service now also checks snapshot completeness defensively, and PostgreSQL integration tests cover missing source and missing destination accounts with no idempotency, lifecycle, balance, journal or outbox side effects.

### P2 — Journal reversal accepted a timestamp before the original posting

**Finding:** the journal aggregate prevented reversal-of-reversal and required a posted original, but it did not ensure the compensating journal timestamp was on or after the original journal timestamp.

**Disposition:** fixed on this review branch. `JournalEntry.reverse` now rejects a null or backdated reversal timestamp, with a focused unit test. This is a domain temporal invariant; database-level journal balancing and post-commit immutability remain separate open controls.

### P1 — Ledger balancing is not enforced by PostgreSQL

**Finding:** `JournalEntry.post()` validates debit/credit equality per currency in Java, and the repository persists a validated aggregate atomically. However, the database schema enforces positive line amounts and append-only UPDATE/DELETE behaviour, but it does not enforce a minimum of two lines or debit/credit equality per currency. The runtime role has direct INSERT privileges on both `journal_entry` and `journal_line`; it can therefore insert an unbalanced journal through a path that bypasses the Java aggregate, or append additional lines to an already committed posted journal.

**Disposition:** remains open and is a financial-integrity hardening priority. Add a database-enforced posting boundary (for example, a carefully designed deferred constraint trigger or restricted posting procedure), plus PostgreSQL tests that attempt unbalanced inserts and post-commit line additions under the runtime role. Coordinate the next Liquibase migration with the active chart-of-accounts branch; do not collide with its migration-number ownership.

### P1 — Inbox silently accepted an event-ID collision with a different payload

**Finding:** the inbox repository previously used `ON CONFLICT DO NOTHING` and returned `false` for every duplicate key without checking whether the stored JSON payload matched the redelivery. A producer bug or malformed/replayed message could reuse the same consumer/event ID with different business content and be silently treated as a harmless duplicate.

**Disposition:** fixed on this review branch. On conflict, the repository now compares the stored JSONB payload with the incoming payload and throws a non-retryable `InboxMessageConflictException` when they differ. A PostgreSQL integration test verifies the conflicting handler does not execute and the original inbox/effect remain unchanged. The Kafka error handler classifies this exception through its existing non-retryable `IllegalArgumentException` path; exact-head CI is pending.

### P1 — Kafka poison-message and recovery policy is incomplete

**Finding:** an explicit `DefaultErrorHandler` is configured with bounded fixed backoff and a `DeadLetterPublishingRecoverer`; malformed `IllegalArgumentException` messages are classified as non-retryable and routed to a `.DLT` topic. However, the reviewed repository does not provision that DLT topic, demonstrate a tested DLT publish/replay workflow, or provide operational alerting and retention controls.

**Disposition:** partially implemented. Add broker-backed tests for retry exhaustion and DLT routing, provision/configure the DLT topic and replication/retention policy, document controlled replay, and expose DLT/consumer lag/error metrics. Keep consumer idempotency, but do not equate inbox deduplication with complete consumer operations.

### P1 — Transfer API error responses exposed internal exception messages

**Finding:** the first API implementation returned raw exception messages for authorization, account availability, not-found, idempotency and insufficient-funds outcomes. Some messages included whether a destination account or linked ledger account existed or was closed. The advice was also global, so its generic `IllegalArgumentException` mapping could unintentionally affect future controllers.

**Disposition:** fixed in [PR #31](https://github.com/nktmane8/enterprise-banking-platform/pull/31), merged at `2e8b7fb65020f866a55c89d2142a063e1ac4d401` after exact-head Java CI run [#50470991552](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50470991552) passed. The advice is scoped to `TransferController`, returns stable generic messages and has tests proving account/ledger details are not leaked.

### P1 — Transfer HTTP boundary needs explicit request constraints and abuse controls

**Finding:** the updated PR #29 now adds Jakarta Bean Validation for idempotency-key length, UUID/currency formats and bounded decimal amount strings, with a stable 400 response and a precision-overflow controller test. Request-body size limits, per-customer rate limits, API gateway policy and HTTP-level security filter-chain tests are still absent.

**Disposition:** Bean Validation and bounded amount/key/identifier formats were added to PR #29, whose updated exact-head CI passed and which has merged. Payload-size and abuse controls, authenticated HTTP integration tests and rate/velocity controls remain open before public exposure. The current API tests use standalone MockMvc and do not validate a real security chain.

### P2 — Local runtime instructions were incomplete

**Finding:** the README's direct `spring-boot:run` command did not state that PostgreSQL must already be provisioned and configured. The default application configuration contains no local database URL or credentials, and there is no committed local PostgreSQL Compose environment.

**Disposition:** README now states the PostgreSQL 16 prerequisite and the Spring datasource environment variables. A reproducible local Compose setup remains open; credentials must remain local and must never be committed.

### P2 — Delivery documentation had conflicting sources of truth

**Finding:** legacy `docs/PROJECT_PROGRESS.md` and `docs/PROJECT_TRACKER.md` contain old PR states and milestones. The webhook delivery status also said PR #26 was still open even though it had been closed.

**Disposition:** `docs/progress.md` remains the sole delivery-status source. The two legacy reports now carry historical/superseded banners, the webhook report is reconciled to merged PRs #18 and #27, and the skills matrix points to the canonical tracker.

### P2 — CI is a build/test gate, not a full engineering quality gate

**Finding:** current GitHub Actions runs Maven `clean verify`. It does not yet enforce static analysis, formatting, dependency/SCA scanning, secret scanning, coverage thresholds, mutation testing, container scanning or deployment validation.

**Disposition:** remains open. Add quality/security gates incrementally with explicit thresholds and documented false-positive handling.

## PR #29 review

**PR:** [#29 — integrate salvaged authenticated internal transfer REST API](https://github.com/nktmane8/enterprise-banking-platform/pull/29)

Positive observations:
- Actor identity is not accepted from the JSON body.
- The controller delegates to the existing transactional orchestration service.
- Replay semantics are distinguished from a new command.
- Error codes are stable and the DTOs do not expose persistence entities.
- The PR includes focused controller tests, an ADR, sequence diagram and BFS lesson.
- The PR's exact-head Java CI run [#50469555618](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50469555618) passed.

Review conditions:
1. Keep the public-deployment block for missing authentication integration visible in the PR and release notes.
2. Add bounded HTTP request validation, maximum amount/field sizes and HTTP integration tests before treating the API as externally consumable.
3. Verify all response/error mappings and test malformed identifiers, unsupported currencies, missing fields and request-size rejection.
4. Do not claim that a passing standalone controller test validates the authentication filter chain.

**Review outcome:** PR #29 merged after exact-head CI run #50470384224 passed and an owner review comment was recorded. It is accepted as a controlled learning/integration slice only; the deployment block remains in force until authentication and abuse controls are implemented.

## Target coverage assessment

| Target capability | Current evidence | Owner assessment |
|---|---|---|
| Java 17 / Spring Boot foundation | Maven module, domain code and CI | Partial |
| Transfer idempotency and lifecycle | PostgreSQL persistence and integration tests | Implemented slice; needs further recovery/operational validation |
| Atomic internal transfer and ledger posting | PostgreSQL orchestration, account locks, journal and outbox transaction | Implemented slice; needs broader limits/reconciliation and operational evidence |
| REST transfer API | PR #29, CI passed | Learning/integration slice; not externally deployable |
| Kafka outbox/inbox | Publisher/listener/inbox foundations; payload-collision check added in review branch | Partial; dispatcher worker, DLT provisioning/replay and operational recovery remain open |
| Webhook HMAC and persistence | PRs #18 and #27 merged | Foundation only; delivery, SSRF and key lifecycle missing |
| PostgreSQL | Liquibase and Testcontainers coverage | Partial; provisioning, runtime roles and broader data-access patterns remain |
| Redis / RabbitMQ / JMS | No production implementation found in current source tree | Planned / unverified |
| React + TypeScript | No frontend implementation found in current source tree | Planned / unverified |
| Docker / Kubernetes / deployment | No complete deployment artefacts found in current source tree | Planned / unverified |
| Security / identity | No resource-server integration found | Release blocker for customer-facing APIs |
| Observability / SLO operations | Actuator baseline and learning material | Partial; metrics, tracing, dashboards and alert/runbook evidence remain |
| BFS curriculum | Lessons and BFS index exist | Partial; broad banking domains/workflows remain |
| DSA curriculum | BFS and DFS lessons exist | Partial; remaining DSA progression is not complete |
| Rewards, catalogue, orders, BBPS, loans, cards, fraud | Primarily target-scope statements and learning roadmap | Not implemented / unverified |

## Prioritized owner backlog

1. **Security foundation:** Spring Security OAuth2 resource server, stable principal-to-customer mapping, method/API authorization, validation tests and audit correlation.
2. **Transfer API contract:** Bean Validation, input/body bounds, OpenAPI, authenticated HTTP integration tests, idempotency header/body decision and abuse controls.
3. **Outbox worker:** managed dispatch lifecycle, lease/retry configuration, multi-worker tests, metrics and safe shutdown.
4. **Kafka recovery:** error handler, retry/backoff, DLQ, replay controls, schema/version validation and poison-message tests.
5. **Ledger integrity:** enforce debit/credit balance per currency and prevent post-commit journal-line insertion at the database boundary; coordinate migration ownership.
6. **Money boundaries:** maximum account-balance projection constraints and predictable business errors for destination credit overflow.
7. **Runtime reproducibility:** PostgreSQL Compose profile, documented schema/runtime roles, health/readiness and startup tests.
8. **Quality gates:** formatting, static analysis, dependency/SCA, secret scanning, coverage and security tests.
9. **Feature delivery:** proceed through the canonical dependency sequence; do not mark Redis, RabbitMQ, UI, Kubernetes, rewards, orders or other target capabilities complete without code and evidence.

## Review branch changes

- Align transfer and ledger amount domain limits with `NUMERIC(19,4)`.
- Add regression tests for accepted and rejected precision boundaries.
- Reject backdated journal reversals and add a domain regression test.
- Reject inbox event-ID reuse with a different JSON payload and add PostgreSQL integration coverage.
- Correct README startup prerequisites and canonical progress link.
- Reconcile current progress, webhook delivery status and legacy-document banners.
