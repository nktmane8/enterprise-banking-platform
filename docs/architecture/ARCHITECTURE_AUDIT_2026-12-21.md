# Architecture Audit — 2026-12-21

- Status: **Done / Released** — scoped static review merged in PR #109; exact-head CI and post-merge main CI passed. This closes the audit deliverable, not the implementation of its P1/P2 recommendations.
- Repository baseline inspected: `main` at `a93208871d49b8f0c28d1f03cf2b2b48839f53dc`; report merged to `main` at `d5a0147a2cd6a5537b0cb39558c85da33414613b`.
- Scope: Java 17 / Spring Boot modular-monolith boundaries, transfer command path, account and ledger domain, JDBC persistence, transactional boundaries, outbox/inbox, reconciliation, security configuration, Liquibase invariants, tests and existing ADR/diagram navigation.
- Exclusions: no production-readiness certification, no exhaustive line-by-line audit of every package, no runtime refactor, no real funds/customer data, no external integration.

## 1. Current architecture

The repository is one Maven Spring Boot application, not independently deployable microservices. Feature packages include account, customer, transfer, ledger, reconciliation, outbox, inbox, messaging/Kafka and security. The main path is:

`TransferController` → `TransferOrchestrationService` → JDBC repositories / PostgreSQL → append-only journal and transactional outbox → opt-in Kafka dispatcher/consumer.

The application transaction coordinates idempotency reservation, account row locks, lifecycle changes, balance projections, journal posting and outbox insertion. The ledger aggregate checks debit/credit equality per currency; PostgreSQL migrations add deferred posting checks, same-ledger membership, reversal integrity and append-only protections.

## 2. Positive design evidence

| Area | Evidence | Assessment |
|---|---|---|
| Modular monolith | `banking-platform/pom.xml`, feature-oriented package tree | Appropriate learning baseline; avoid premature service extraction. |
| Domain invariants | `TransferRequest`, `TransferAmount`, `LedgerAmount`, `JournalEntry`, `BankAccount` | Explicit value objects and lifecycle transitions. |
| Transfer concurrency | `JdbcTransferAccountRepository.lockForTransfer` | Locks account and linked ledger rows in stable account order; updates use version/status/balance predicates. |
| Ledger correctness | `JournalEntry.post`; migrations 003 and 008 | Per-currency balancing, one-ledger-per-entry rule, exact reversal checks and database-enforced immutable posting. |
| Atomic workflow | `TransferOrchestrationService.execute`; ADR-0010 | Shared transactional workflow; PostgreSQL tests cover replay, rollback and concurrency. |
| Messaging | `OutboxEventPublisher`, `OutboxDispatchService`, `InboxProcessingService`, Kafka adapter | Transport port exists; at-least-once semantics and durable inbox deduplication are explicit. |
| Reconciliation | `ReconciliationService`; ADR-0011 | Repeatable-read comparison records drift without silently rewriting balances or journals. |
| Security boundary | `SecurityConfiguration`; limitation documents | JWT issuer/audience validation is present; trusted external issuer/JWKS operations remain explicitly unverified. |

## 3. Findings and recommendations

### ARCH-F01 — Transfer application service depends directly on JDBC infrastructure

- **Priority:** P1 — architecture / testability.
- **Evidence:** `TransferOrchestrationService` imports and injects `JdbcTransferAccountRepository`, `JdbcTransferLifecycleRepository`, `JdbcJournalEntryRepository` and `JdbcTemplate`. Its private outbox method constructs SQL and inserts the JSONB row directly.
- **Impact:** The application use case knows persistence implementation details. Unit tests need more infrastructure knowledge, and changing persistence or isolating application behavior becomes harder.
- **Recommendation:** Introduce only the application-owned ports justified by the use case (account locking/projection update, lifecycle persistence, journal posting and outbox recording). Keep JDBC adapters in persistence packages. Preserve one explicit transaction manager/data source for the atomic transfer boundary; do not split the posting transaction across independent resources.
- **Acceptance:** application package no longer imports JDBC implementation classes; unit tests can exercise orchestration with port fakes; PostgreSQL integration tests still prove one-transaction rollback and commit semantics.

### ARCH-F02 — Layer boundaries are not enforced at build time

- **Priority:** P2 — maintainability.
- **Evidence:** The backend is one Maven artifact and the source tree relies on package conventions. The current POM has no architecture-test dependency.
- **Impact:** Future changes can introduce domain → Spring/JDBC/Kafka dependencies without a compile-time failure.
- **Recommendation:** After ARCH-F01 is addressed, add a small ArchUnit suite enforcing domain independence, adapter direction and no application-to-persistence implementation imports. Avoid broad rules that prohibit legitimate cross-domain value types.
- **Acceptance:** architecture rules pass on Java 17/21 and fail on a deliberately introduced forbidden dependency in a test fixture.

### ARCH-F03 — Transfer event serialization is embedded in orchestration

- **Priority:** P2 — contract evolution.
- **Evidence:** `TransferOrchestrationService.insertOutboxEvent` concatenates a JSON string and executes the outbox insert directly.
- **Impact:** Event schema changes and serialization concerns are coupled to transfer execution. The current fields are constrained identifiers, amount and currency, so this review does not claim an exploitable injection defect.
- **Recommendation:** Create a typed immutable `TransferSucceeded` event payload and serialize it through the configured Jackson mapper at the outbox adapter boundary. Version the event contract before adding externally consumed fields.
- **Acceptance:** deterministic serialization tests, schema/version compatibility notes and unchanged atomic outbox persistence.

### ARCH-F04 — Reconciliation service combines orchestration and SQL query mechanics

- **Priority:** P2 — separation of concerns.
- **Evidence:** `ReconciliationService` owns the repeatable-read transaction, run lifecycle writes, SQL aggregation and discrepancy persistence through `JdbcTemplate`.
- **Impact:** Query changes and business reconciliation policy are difficult to test independently.
- **Recommendation:** Keep the repeatable-read transaction boundary explicit, but separate a read/query adapter from pure discrepancy calculation and run-result persistence. Do not move the snapshot outside the transaction.
- **Acceptance:** pure unit tests for signed normal-balance calculation; PostgreSQL integration tests for snapshot consistency, currency isolation and no-auto-correction.

### ARCH-F05 — ADR identifiers are duplicated

- **Priority:** P2 — documentation integrity.
- **Evidence:** Two files use ADR-0009 and two use ADR-0014 in `docs/architecture/adr/`.
- **Impact:** References can be ambiguous and future ADR numbering may collide.
- **Recommendation:** Create a canonical ADR index, assign unique stable IDs, update inbound links and retain descriptive filenames. Do this as a documentation-only change with link validation.
- **Acceptance:** unique ADR IDs, no broken internal links and a single index.

### BANK-001-FIN-001 — Cross-ledger transfer scope is not rejected before posting

- **Priority:** P1 — financial correctness boundary; selected next implementation slice.
- **Evidence:** `TransferAccountSnapshot` contains `ledgerAccountId` but not the parent `ledger_id`. `JdbcTransferAccountRepository` joins the ledger account but does not select its ledger scope. `TransferOrchestrationService.authorizeAndValidateAccounts` validates ownership, statuses, currency and available funds, but not common ledger scope. Liquibase migration 008 requires all journal lines in one journal entry to belong to one ledger.
- **Impact:** A transfer between accounts attached to different ledgers reaches deferred database validation and fails at commit. The transaction should roll back, but the caller receives a persistence-level failure instead of a stable business outcome.
- **Recommendation:** Include `ledger_id` in the locked account snapshot and reject differing source/destination ledger IDs before changing projections or creating the journal. Map the rejection to a stable conflict response. Do not implement inter-ledger settlement/clearing in this slice.
- **Acceptance:** unit test proves cross-ledger requests are rejected before posting; PostgreSQL test proves no idempotency/lifecycle/balance/journal/outbox side effects remain; same-ledger transfer behavior remains unchanged.

## 4. Recommended implementation order

1. **BANK-001-FIN-001:** explicit same-ledger transfer boundary (selected next).
2. ARCH-F01: isolate transfer persistence behind narrow ports without changing transaction semantics.
3. ARCH-F02: enforce dependency direction with architecture tests.
4. ARCH-F03: typed/versioned outbox event serialization.
5. ARCH-F04: isolate reconciliation query and pure accounting calculation.
6. ARCH-F05: unique ADR identifiers and link index.

## 5. Verification status

- Static source, POM, Liquibase, test tree, ADR and diagram inspection: completed for the scoped slice.
- Application unit tests during this documentation audit: not run; no application code changed.\n- PR #109 exact-head CI: run #50824162527 passed all four Java 17/21 unit and full-verification jobs.\n- Post-merge main CI: run #50828073655 passed all four Java 17/21 unit and full-verification jobs.
- PostgreSQL/Kafka integration tests during this audit: not run.
- Existing GitHub Actions baseline at inspected main: Java 17/21 unit gates and full verification passed in run [#50754627841](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50754627841). This is historical baseline evidence, not a test of this audit branch.
- Production readiness: not assessed and not claimed.

## 6. Source links

- [Transfer orchestration](../../banking-platform/src/main/java/com/enterprisebanking/transfer/application/TransferOrchestrationService.java)
- [Transfer account snapshot](../../banking-platform/src/main/java/com/enterprisebanking/transfer/persistence/TransferAccountSnapshot.java)
- [Transfer account JDBC repository](../../banking-platform/src/main/java/com/enterprisebanking/transfer/persistence/JdbcTransferAccountRepository.java)
- [Journal aggregate](../../banking-platform/src/main/java/com/enterprisebanking/ledger/domain/JournalEntry.java)
- [Journal JDBC repository](../../banking-platform/src/main/java/com/enterprisebanking/ledger/persistence/JdbcJournalEntryRepository.java)
- [Reconciliation service](../../banking-platform/src/main/java/com/enterprisebanking/reconciliation/ReconciliationService.java)
- [Migration 008 — deferred journal invariants](../../banking-platform/src/main/resources/db/changelog/008-deferred-journal-posting-invariants.yaml)
- [Atomic transfer ADR](adr/ADR-0010-atomic-transfer-orchestration.md)
- [Outbox/inbox/reconciliation ADR](adr/ADR-0011-outbox-inbox-and-reconciliation.md)
- [Architecture principles](PRINCIPLES.md)
