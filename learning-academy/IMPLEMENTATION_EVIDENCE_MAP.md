# Application Implementation Evidence Map

**Inspected baseline:** `main` at `d5a0147a2cd6a5537b0cb39558c85da33414613b`. This is a source/test path map, not a claim that every related matrix topic is fully implemented.

## Verified implementation-backed slices

| Capability | Inspected production paths | Inspected tests / named scenarios | Persistence / architecture references | Boundary |
|---|---|---|---|---|
| Transfer HTTP/API | `banking-platform/src/main/java/com/enterprisebanking/transfer/api/TransferController.java`; `.../TransferApiExceptionHandler.java`; `.../CreateTransferRequest.java`; `.../TransferResponse.java` | `banking-platform/src/test/java/com/enterprisebanking/transfer/api/TransferControllerTest.java`; `PostgresTransferHttpUncertainCommitTest` — `lostResponseAfterCommitReplaysOriginalResultWithoutDuplicatePosting` | Liquibase 001, 002, 003, 004, 008; ADR-0013 | Simulated internal transfer API; no live payment rail. |
| Transfer orchestration/idempotency/concurrency | `banking-platform/src/main/java/com/enterprisebanking/transfer/application/TransferOrchestrationService.java`; `.../TransferIdempotencyService.java`; `.../transfer/persistence/JdbcTransferAccountRepository.java`; `.../JdbcTransferIdempotencyRepository.java`; `.../JdbcTransferLifecycleRepository.java` | `PostgresTransferOrchestrationTest` — replay, same-key/different-payload conflict, concurrent overspend, opposite-direction lock ordering, deadlock-victim recovery and journal-insert rollback; `TransferIdempotencyServiceTest` | Liquibase 001–004, 007–008; ADR-0002, ADR-0003, ADR-0006, ADR-0007, ADR-0010 | Same-ledger internal transfer only; cross-ledger guard is an identified P1 follow-up. |
| Double-entry ledger | `banking-platform/src/main/java/com/enterprisebanking/ledger/domain/JournalEntry.java`; `.../JournalLine.java`; `.../LedgerAccount.java`; `.../ledger/persistence/JdbcJournalEntryRepository.java` | `JournalEntryTest`; `LedgerAccountTest`; `PostgresJournalEntryRepositoryTest` — posted journal/lines, immutable posted entries, role permissions and database posting invariants | Liquibase 003, 007, 008; ADR-0004, ADR-0009, ADR-0009-transactional-ledger-posting, ADR-0014-ledger-account-scope-and-persistence | Learning ledger, not a certified general ledger. Duplicate ADR identifiers are documented architecture findings. |
| Outbox/inbox/Kafka | `banking-platform/src/main/java/com/enterprisebanking/outbox/JdbcOutboxRepository.java`; `OutboxDispatchService.java`; `inbox/InboxProcessingService.java`; `messaging/kafka/KafkaOutboxEventPublisher.java`; `KafkaMessagingConfiguration.java` | `PostgresOutboxRepositoryLeaseTest` — stale-attempt fencing; `PostgresMessagingReconciliationTest` — outbox retry, lease reclaim, concurrent disjoint claims, inbox deduplication/rollback, lost broker acknowledgement; `KafkaDeadLetterPublishingIntegrationTest`; `KafkaMessagingConfigurationTest` | Liquibase 004–006; ADR-0011, ADR-0012 | Kafka publishing is opt-in. Delivery is at-least-once; no automatic DLT replay. |
| Reconciliation | `banking-platform/src/main/java/com/enterprisebanking/reconciliation/ReconciliationService.java`; `ReconciliationResult.java` | `ReconciliationServiceTest`; `PostgresMessagingReconciliationTest` — repeatable-read snapshot, discrepancy recording, no silent balance correction, currency and normal-balance handling | Liquibase 005; ADR-0011 | Records discrepancies; it does not auto-correct account or ledger balances. |
| JWT/API security | `banking-platform/src/main/java/com/enterprisebanking/security/SecurityConfiguration.java`; `CorrelationIdFilter.java`; `SecurityHeadersInterceptor.java` | `JwtDecoderValidationTest` — issuer/audience/expiry/signature/JWKS rotation; `TransferSecurityFilterChainTest` — unauthenticated, missing scope, valid transfer scope | ADR-0013 and security configuration in source | Local issuer/JWKS fixtures only; trusted external identity-provider operations remain unverified. |
| Webhook signatures | `banking-platform/src/main/java/com/enterprisebanking/webhook/security/WebhookSignatureService.java`; `.../webhook/domain/WebhookEvent.java`; `.../WebhookSubscription.java` | `WebhookSignatureServiceTest` — raw-body HMAC, timestamp window, malformed headers, secret length, body tampering | Liquibase 006; ADR-0008, ADR-0014-webhook-subscription-and-event-persistence | Signature utility and persistence foundation; durable delivery/retry/replay controls remain incomplete. |
| Architecture audit | `docs/architecture/ARCHITECTURE_AUDIT_2026-12-21.md`; `docs/architecture/PRINCIPLES.md` | Static review only; PR #109 changed documentation, not application code | ADR index under `docs/architecture/adr/` | Audit findings are recommendations, not remediations. |

## Explicitly not implemented / not operationally validated

- Redis/cache: no Redis application adapter, client dependency or Redis integration test was found in the inspected application module.
- React/TypeScript UI: no frontend package or UI/E2E test suite was found in the inspected repository tree.
- AWS/Azure: no cloud SDK integration, cloud account deployment or infrastructure state was verified.
- RabbitMQ/JMS/gRPC/SOAP: curriculum topics only; no corresponding application integration was verified.
- Production observability: Actuator dependency and health smoke tests do not prove Prometheus scraping, Grafana dashboards, OpenTelemetry tracing, alerting or SLO operations.
- Production identity: local JWT fixtures do not prove trusted issuer onboarding, key rotation operations or production authorization governance.

## Evidence rules

- A source file proves code exists, not that the behavior is correct.
- A test file proves a scenario is specified; a successful exact-head CI run is required to claim that it executed and passed.
- A migration proves schema intent; integration tests must verify it against the stated database version.
- An ADR proves a decision record exists; check its status and implementation links before calling the decision implemented.
- A placeholder or matrix row never proves implementation.
