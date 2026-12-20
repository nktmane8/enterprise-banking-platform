# Enterprise Banking Platform — Project and Implementation Guide

> **Learning-only reference implementation.** This repository is a simulated banking case study for learning enterprise Java, Spring, PostgreSQL, messaging, security, testing and architecture. It is not a production banking application and must never be connected to real money, real customers, payment networks or production infrastructure.

This guide explains what the repository is, how it is structured, which technologies are actually used, how a transfer moves through the system, why the design decisions were made, how to run the tests, and what remains incomplete.

## 1. Executive overview

The project is built around a simulated digital-banking domain. Its main executable slice is a Java 17 / Spring Boot modular application that demonstrates an internal same-currency transfer with durable idempotency, account locking, balance projections, double-entry ledger posting, transfer lifecycle persistence and a transactional outbox.

The application is deliberately structured as a **modular monolith**: domain areas have clear package boundaries, but they are built and run as one application. This gives learners a practical way to study service boundaries and distributed-systems patterns without introducing unnecessary deployment complexity.

Alongside the application are:
- isolated Core Java 17 exercises in **java-learning-labs/**;
- sequential technical and banking lessons in **learning-academy/**;
- architecture decision records (ADRs), sequence diagrams and operations notes in **docs/**;
- GitHub Actions checks for repeatable Java 17 and Java 21 validation.

### What the project demonstrates

- Java domain modelling, immutable value objects and explicit lifecycle state.
- Spring Boot dependency injection, HTTP APIs, validation, transactions and configuration.
- PostgreSQL schema migrations, JDBC persistence, locking and transaction boundaries.
- Money-safe arithmetic using BigDecimal and explicit currency.
- Durable idempotency and duplicate-request handling.
- Double-entry journal modelling and append-only posting rules.
- Transactional outbox, Kafka publication, inbox deduplication and dead-letter handling.
- OAuth2 resource-server JWT validation, scope-based HTTP authorization and webhook HMAC signatures.
- Reconciliation of account balance projections against posted ledger balances.
- Unit, database integration, broker integration and HTTP security tests.

### What it is not

It is not a complete digital banking product. The broad target list in the README and Academy includes future domains such as loans, cards, rewards, BBPS, fraud, reporting and AI. A curriculum lesson or planned technology does not mean that a runtime feature exists. Check section 12 and the [canonical project progress tracker](progress.md).

## 2. Technology stack

The table distinguishes technologies present in the executable build from technologies that are only part of the wider learning roadmap.

| Technology | Current role | Evidence / status |
|---|---|---|
| Java 17 | Application language and compiler baseline | Implemented; banking-platform/pom.xml |
| Spring Boot 3.5.9 | Application framework and dependency management | Implemented; Maven parent |
| Maven | Build and dependency management | Implemented; root and module POM files |
| Spring MVC / servlet runtime | REST endpoint and HTTP request handling | Implemented |
| Spring JDBC / JdbcTemplate | Explicit SQL and repository persistence | Implemented |
| Spring transactions | Atomic transfer, ledger and inbox/reconciliation boundaries | Implemented |
| Spring Security OAuth2 Resource Server | Stateless JWT authentication and endpoint authorization | Implemented; trusted issuer remains a local configuration requirement |
| Spring Validation | Request validation integration | Dependency and API integration present |
| Spring Actuator | Health and info endpoint support | Implemented; health endpoint is public |
| PostgreSQL | Relational system of record for the banking slice | Implemented; Liquibase migrations and Testcontainers tests |
| Liquibase | Versioned database schema changes | Implemented; db/changelog |
| Apache Kafka / Spring Kafka | Event publication, optional consumption and DLT handling | Implemented as an opt-in local/test adapter; broker-backed tests exist |
| JUnit 5 | Unit and integration test framework | Implemented through Spring Boot Test |
| Mockito | Collaborator isolation and test doubles | Implemented |
| Testcontainers | Disposable PostgreSQL and Kafka integration infrastructure | Implemented in test scope |
| H2 | Lightweight test database for selected context/behaviour tests | Test-only; not a substitute for PostgreSQL semantics |
| GitHub Actions | CI gates, including Java 17 and Java 21 validation | Implemented |
| React + TypeScript | Intended frontend learning track | Roadmap/curriculum; no complete frontend application is established by the current backend build |
| Redis, RabbitMQ, JMS | Additional learning topics / possible future adapters | Not in the current executable dependency set |
| Kubernetes, Terraform, cloud services | Learning curriculum topics | Not a deployed platform; production deployment is prohibited |

Dependency versions other than the Spring Boot parent are managed by Spring Boot dependency management unless explicitly overridden. Consult the POM for the exact dependency set rather than assuming a technology is installed because it appears in a curriculum.

## 3. Repository map

~~~text
.
├── README.md
├── AGENTS.md
├── banking-platform/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/enterprisebanking/
│       │   ├── account/          # Account types, status and money value objects
│       │   ├── customer/         # Customer identity value objects
│       │   ├── inbox/            # Durable consumer deduplication
│       │   ├── ledger/           # Journal and ledger domain + JDBC repositories
│       │   ├── messaging/kafka/  # Kafka event envelope, publisher and listener
│       │   ├── outbox/           # Claim, lease, dispatch, retry and scheduling
│       │   ├── reconciliation/   # Projection-to-ledger comparison
│       │   ├── security/         # JWT filter chain, correlation and security headers
│       │   ├── transfer/         # Transfer API, application, domain and persistence
│       │   └── webhook/          # Webhook contracts, persistence and HMAC
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/changelog/     # Liquibase schema migrations
│       └── test/java/            # Unit, PostgreSQL, Kafka and HTTP security tests
├── java-learning-labs/           # Standalone executable Core Java 17 exercises
├── learning-academy/             # Sequential lessons, curriculum and practical labs
└── docs/
    ├── architecture/             # Principles, ADRs and Mermaid sequence diagrams
    ├── operations/               # Local outbox/Kafka and database guidance
    ├── engineering/              # Workflow and engineering reviews
    ├── interview-preparation/
    └── progress.md               # Canonical current delivery tracker
~~~

### Package conventions

The application generally separates:
- **domain/** — business concepts, identifiers, value objects and state transitions;
- **application/** — use-case orchestration and transaction coordination;
- **persistence/** — JDBC repositories and database mapping;
- **api/** — HTTP request/response contracts and exception translation;
- adapter packages such as **messaging/kafka/** — integration with external protocols.

Not every bounded context has every layer. Read the actual package tree before assuming a layer exists.

## 4. High-level architecture

~~~mermaid
flowchart TB
    Client[HTTP client / test client] --> API[Spring MVC Transfer API]
    API --> Auth[Spring Security JWT + scope checks]
    Auth --> App[Transfer orchestration service]
    subgraph Application["Spring Boot modular monolith"]
      App --> Idem[Idempotency repository]
      App --> Accounts[Account locking and balance projection]
      App --> Lifecycle[Transfer lifecycle repository]
      App --> Ledger[Journal / ledger repository]
      App --> Outbox[(Transactional outbox)]
      Reconcile[Reconciliation service]
      Inbox[Inbox processing service]
      Webhook[Webhook domain, persistence and HMAC]
    end
    Idem --> DB[(PostgreSQL)]
    Accounts --> DB
    Lifecycle --> DB
    Ledger --> DB
    Outbox --> DB
    Reconcile --> DB
    Inbox --> DB
    Outbox --> Dispatch[Outbox dispatcher]
    Dispatch --> Kafka[(Kafka broker)]
    Kafka --> Listener[Optional Kafka listener]
    Listener --> Inbox
~~~

The diagram describes logical boundaries. It does not imply that each box is an independently deployed microservice. PostgreSQL is the durable system of record for the implemented banking slice. Kafka is an optional transport adapter, not the authority for account balances or ledger history.

## 5. Main use case: internal transfer

The most complete application path is an internal, same-currency transfer between two simulated bank accounts.

### 5.1 HTTP entry point

- Method: **POST**
- Path: **/api/v1/transfers**
- Request DTO: **CreateTransferRequest**
- Controller: **TransferController**
- Application service: **TransferOrchestrationService**
- Required authority: **SCOPE_transfers.write**
- Authentication: OAuth2 JWT bearer token, validated against configured issuer/JWKS and required audience.

The API validates the incoming request and obtains the authenticated customer identity from the security context. The application service must not trust a caller-supplied customer identity as proof of ownership.

Example shape (synthetic identifiers only):

~~~json
{
  "idempotencyKey": "demo-transfer-0001",
  "sourceAccountId": "00000000-0000-0000-0000-000000000101",
  "destinationAccountId": "00000000-0000-0000-0000-000000000102",
  "sourceCurrency": "INR",
  "destinationCurrency": "INR",
  "amount": "125.00"
}
~~~

Use only synthetic IDs and balances in tests and local exercises.

### 5.2 Transfer transaction sequence

~~~mermaid
sequenceDiagram
    autonumber
    participant C as HTTP Client
    participant S as Spring Security
    participant API as TransferController
    participant APP as TransferOrchestrationService
    participant DB as PostgreSQL
    participant LED as Journal Repository
    participant OB as Outbox Repository
    C->>S: POST /api/v1/transfers + JWT
    S->>S: Validate signature, issuer, audience, expiry and scope
    S->>API: Authenticated request
    API->>APP: Execute validated transfer command
    APP->>DB: Begin transaction
    APP->>DB: Reserve customer-scoped idempotency key
    alt Existing key, same payload
        APP->>DB: Load original transfer lifecycle
        APP-->>C: Return original transfer result (replay)
    else New key
        APP->>DB: Lock source and destination accounts in stable order
        APP->>DB: Validate ownership, status, currency and funds
        APP->>DB: Persist transfer lifecycle
        APP->>DB: Update account balance projections
        APP->>LED: Persist balanced posted journal
        APP->>OB: Insert event in same transaction
        APP->>DB: Commit
        APP-->>C: Return transfer result
    else Same key, different payload
        APP-->>C: Conflict; no second transfer
    end
~~~

The important property is the transaction boundary: idempotency reservation, account validation/locking, balance projection changes, lifecycle update, journal posting and outbox insertion are intended to commit or roll back together. A failed journal write must not leave a debit, lifecycle or outbox event committed by itself.

### 5.3 Why each step exists

1. **Idempotency reservation** prevents a retried command from creating a second transfer. The key is scoped to the initiating customer and paired with a request fingerprint. Same key + same fingerprint replays the original result; same key + different fingerprint is a conflict.
2. **Account row locks** serialize conflicting transfers and prevent two concurrent debits from both spending the same available funds. Lock ordering is stable to reduce deadlock risk.
3. **Authorization and business validation** verify that the initiating customer may use the source account and that both accounts are active and compatible with the requested currency and transfer rules.
4. **Lifecycle persistence** records the transfer's state and identity independently of the HTTP response.
5. **Balance projections** provide an account-level balance view, but are reconciled against the posted ledger.
6. **Double-entry journal** records equal debit and credit totals for each currency. Posted journals are not edited; corrections use compensating entries.
7. **Transactional outbox** stores the event in the same database transaction as the financial state. A later worker publishes it to Kafka.

For detailed decisions, see [atomic transfer orchestration ADR](architecture/adr/ADR-0010-atomic-transfer-orchestration.md), [double-entry ledger ADR](architecture/adr/ADR-001-double-entry-ledger.md), [durable transfer lifecycle ADR](architecture/adr/ADR-0007-durable-transfer-lifecycle.md) and the [transfer sequence diagram](architecture/diagrams/transfer-atomic-posting-sequence.mmd).

## 6. Financial data and ledger model

### Money

Money is represented with decimal arithmetic (BigDecimal) and explicit currency. Binary floating-point (float / double) must not be used for financial amounts. Amount validation enforces positivity and currency/scale rules at domain boundaries.

### Bank account versus ledger account

- A **bank account** is the customer-facing account with ownership, type, status, currency and available-balance projection.
- A **ledger account** is an accounting book used by journal lines and normal-balance rules.
- A **journal entry** groups at least two debit/credit lines and must balance independently for each currency.
- A **journal line** identifies a ledger account, side, amount and currency.

The ledger is the source of truth for posted movements. Account balances are operational projections and must be compared with ledger-derived balances.

### Posting invariants

- A journal must balance: total debits equal total credits for each currency.
- Only validated posted journals are persisted as posted.
- Journal lines reference valid active ledger accounts.
- Posted history is append-only; use reversal/compensating entries rather than editing a posted journal.
- Database constraints, repository logic and transaction boundaries complement domain validation.

Relevant migrations include 003-create-append-only-ledger, 007-scope-ledger-accounts and 008-deferred-journal-posting-invariants. See [architecture principles](architecture/PRINCIPLES.md) and the ledger ADRs for detailed reasoning.

## 7. Reliable messaging: outbox, Kafka, inbox and DLT

### 7.1 Outbox publishing

The transfer transaction inserts an outbox record. The dispatcher later:
1. claims due rows using a short database transaction and PostgreSQL FOR UPDATE SKIP LOCKED;
2. marks the row as processing and records a lease owner/expiry and attempt number;
3. publishes outside the database transaction;
4. acknowledges publication only when the current lease owner and attempt still match;
5. schedules retry with backoff after failure, or marks the row terminal after the configured attempt limit.

Lease fencing prevents a stale worker from acknowledging a row that a newer worker has reclaimed. A crash can leave a processing lease that is later reclaimed after expiry.

### 7.2 Delivery semantics

A broker can accept a message even when the publisher does not receive or persist the acknowledgement. Retrying may therefore publish the same event again. This is **at-least-once delivery**, not universal exactly-once delivery.

The event ID is stable across retries. Consumers must deduplicate by consumer identity + event ID and make local side effects transactional.

### 7.3 Inbox consumption

InboxProcessingService registers a message key and runs the local handler in one transaction. If the key already exists, the duplicate is not processed again. If the handler fails, the inbox registration and local database effects roll back together. Network calls and broker calls do not belong inside the local inbox transaction.

### 7.4 Kafka listener and dead-letter handling

The Kafka adapter validates the event envelope, including event ID, event type, aggregate identity and timestamp. The record key must match the aggregate ID. Invalid/non-retryable messages are handled by the configured dead-letter path. DLT publication failures must not be silently treated as successful handling.

Replay should remain an explicit, operator-controlled learning exercise. Do not enable automatic replay or imply that moving a message to a DLT repairs the underlying business failure.

See [outbox dispatch operations](operations/outbox-dispatch.md), [Kafka dead-letter and replay](operations/kafka-dead-letter-and-replay.md), [Kafka sequence diagram](architecture/diagrams/kafka-outbox-inbox-sequence.mmd) and [outbox/inbox/reconciliation diagram](architecture/diagrams/outbox-inbox-reconciliation-sequence.mmd).

## 8. Reconciliation

ReconciliationService compares bank-account balance projections with balances derived from posted journal lines. It runs at PostgreSQL REPEATABLE READ isolation so the comparison uses a consistent database snapshot.

For each discrepancy it records a reconciliation exception containing the projection, ledger balance and difference. Reconciliation does **not** silently alter account balances or rewrite posted ledger history. The exception is evidence for investigation and a separately governed correction.

Detecting an inconsistency is not the same as authorizing an automatic financial correction.

## 9. Security and webhook integrity

### HTTP security

The application uses a stateless Spring Security filter chain and OAuth2 resource-server JWT decoding. The configured decoder validates:
- cryptographic signature using the configured JWKS endpoint;
- issuer;
- token time claims using the standard validators;
- required audience.

Authorization is scope-based for the transfer write endpoint. POST /api/v1/transfers requires SCOPE_transfers.write; the health endpoint is public; other actuator routes require authentication. Correlation IDs and security headers are handled by the web/security support classes.

The configured issuer and JWKS defaults are placeholders. A local learning run must use a disposable test issuer/JWKS fixture or a deliberately configured local identity simulator. Never put real tokens, signing keys or production identity-provider credentials in this repository.

### Webhook HMAC

WebhookSignatureService signs the exact raw HTTP body bytes with HMAC-SHA256 and a timestamp. Verification checks the versioned signature format, timestamp window and MAC using constant-time comparison. The secret must be at least 32 bytes. Request-size limits and secret storage are responsibilities of the HTTP/configuration boundary.

Webhook signing is not the same as OAuth2 user authentication. It authenticates the integrity and origin of a webhook payload under a shared-secret contract.

## 10. Database and schema evolution

Liquibase master changelog: banking-platform/src/main/resources/db/changelog/db.changelog-master.yaml.

The ordered migrations create and evolve the transfer idempotency, transfer lifecycle, ledger, outbox, inbox/reconciliation and webhook persistence structures. Treat migrations as versioned application code:
- prefer additive, reviewable changes;
- preserve existing data semantics;
- include constraints and indexes that enforce invariants;
- test PostgreSQL-specific behaviour on PostgreSQL, not only H2;
- avoid destructive migrations in this learning repository unless a lesson explicitly demonstrates them against disposable data.

PostgreSQL is the authority for relational uniqueness, locking and transaction behaviour. H2 is useful for fast tests but cannot prove PostgreSQL-specific lock, isolation, constraint or SQL semantics.

## 11. Build, run and test

### Prerequisites

- JDK 17 (the application language baseline);
- Maven 3.9+;
- Docker-compatible runtime for Testcontainers integration suites;
- disposable local PostgreSQL/Kafka only when running the relevant integration suite or opt-in runtime.

### Run isolated Java labs

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

These labs are intentionally isolated from banking infrastructure.

### Build the banking application

From the repository root:

~~~bash
mvn -f banking-platform/pom.xml clean verify
~~~

The full test suite may start disposable containers. Ensure Docker is available before running container-backed tests. Do not point tests at a shared or production database.

### Local runtime configuration

Kafka and outbox scheduling are disabled by default. For a disposable local run, both flags must be enabled to start the dispatcher:

~~~bash
export BANKING_KAFKA_ENABLED=true
export BANKING_OUTBOX_ENABLED=true
export BANKING_KAFKA_TOPIC=banking.events
~~~

Configure a disposable PostgreSQL datasource and Kafka bootstrap server through supported Spring Boot properties/environment. Keep the Kafka consumer disabled unless a deliberate local BankingEventHandler is supplied. Do not copy real secrets or credentials into shell history, committed files or issue comments.

Relevant configuration lives in banking-platform/src/main/resources/application.yml and [outbox dispatch operations](operations/outbox-dispatch.md).

### Test layers

| Layer | Typical examples | What it proves |
|---|---|---|
| Domain unit tests | Money, account lifecycle, journal balancing, transfer state | Local business rules and edge cases |
| Application tests | Idempotency and orchestration collaborators | Use-case coordination and error paths |
| PostgreSQL Testcontainers | Transfer, ledger, lifecycle, outbox leases, inbox/reconciliation | Real PostgreSQL constraints, SQL and transaction semantics |
| Kafka Testcontainers | Publisher and DLT integration | Broker interaction, headers, retries and failure behaviour |
| HTTP security tests | MockMvc and JWT test support | Endpoint authentication and authorization behaviour |
| CI matrix | Java 17 and Java 21 | Reproducible build/test compatibility across supported JDKs |

A green unit gate is not the same as full integration verification. Record exact commit SHA, workflow run, JDK, suite and outcome in [progress.md](progress.md).

## 12. Implementation status and boundaries

Use these categories consistently:
- **Implemented**: code exists in the repository.
- **Tested**: automated test evidence exists for the stated behaviour.
- **Merged**: code is on main.
- **In progress**: code is in an open PR/branch or tests are still running.
- **Planned**: curriculum or target scope only.
- **Not implemented**: no executable feature has been established.

### Current capability areas

| Capability | Current understanding | Important boundary |
|---|---|---|
| Core account and transfer domain | Implemented | Simulated internal transfer use case, not real payments |
| Transfer REST API | Implemented | JWT issuer/JWKS must be a trusted local learning configuration |
| Durable idempotency | Implemented | Same key/payload replay; different payload conflict |
| Atomic transfer orchestration | Implemented on main | Exact commit and test evidence belong in progress.md |
| Transfer lifecycle persistence | Implemented | Not a full payment-provider workflow |
| Double-entry ledger | Implemented | Posted journal invariants; not a complete general ledger product |
| Transactional outbox | Implemented | At-least-once delivery; duplicates are possible |
| Kafka publisher / DLT | Implemented | Opt-in local/test adapter; not a production broker setup |
| Inbox deduplication | Implemented | Handler must keep effects local and transactional |
| Reconciliation | Implemented | Detects and records discrepancies; does not auto-correct |
| Webhook HMAC and persistence | Implemented | No external partner integration is implied |
| HTTP JWT validation / authorization | Implemented | Requires trusted issuer/JWKS configuration for any real deployment, which is prohibited |
| Redis, RabbitMQ, JMS | Planned learning topics | Not current executable adapters |
| React frontend | Planned learning track | No complete frontend application established in current build |
| Loans, cards, BBPS, rewards, fraud and AI banking | Product/learning roadmap | Not complete runtime modules |
| Cloud/Kubernetes deployment | Learning topics only | Production deployment is prohibited |

### P0 verification work

Additional recovery tests and exact-head CI evidence may be under review in PR #93. Do not label those tests as merged or passed until the PR head has green Java 17/21 gates and full banking verification. The canonical progress tracker records the latest exact run and remaining gaps.

## 13. Architecture decisions and further reading

| Topic | Read next |
|---|---|
| Core principles | [Architecture principles](architecture/PRINCIPLES.md) |
| Idempotency | [Idempotency reservation](architecture/IDEMPOTENCY_RESERVATION.md), [ADR-0006](architecture/adr/ADR-0006-postgresql-idempotency-conflict-handling.md) |
| Transfer lifecycle | [ADR-0003](architecture/adr/ADR-0003-transfer-lifecycle-state-machine.md), [ADR-0007](architecture/adr/ADR-0007-durable-transfer-lifecycle.md) |
| Atomic posting | [ADR-0010](architecture/adr/ADR-0010-atomic-transfer-orchestration.md), [transfer sequence](architecture/diagrams/transfer-atomic-posting-sequence.mmd) |
| Ledger | [ADR-001](architecture/adr/ADR-001-double-entry-ledger.md), [ledger state diagram](architecture/diagrams/ledger-journal-state.mmd) |
| Outbox / inbox / reconciliation | [ADR-0011](architecture/adr/ADR-0011-outbox-inbox-and-reconciliation.md), [ADR-0012](architecture/adr/ADR-0012-kafka-outbox-inbox-transport.md) |
| HTTP API | [ADR-0013](architecture/adr/ADR-0013-internal-transfer-http-api.md), [HTTP sequence](architecture/diagrams/internal-transfer-http-sequence.mmd) |
| Webhooks | [ADR-0008](architecture/adr/ADR-0008-webhook-signature-contract.md), [webhook persistence ADR](architecture/adr/ADR-0014-webhook-subscription-and-event-persistence.md) |
| Runtime operations | [Outbox dispatch](operations/outbox-dispatch.md), [Kafka DLT and replay](operations/kafka-dead-letter-and-replay.md) |
| Learning curriculum | [Learning Academy](../learning-academy/README.md), [study workflow](../learning-academy/STUDY_WORKFLOW.md) |
| Current delivery state | [Canonical progress tracker](progress.md) |

## 14. Suggested reading path for a new developer

1. Read this guide and the [learning-only policy](LEARNING_ONLY_POLICY.md).
2. Read [architecture principles](architecture/PRINCIPLES.md) before changing financial code.
3. Run java-learning-labs to confirm the Java/Maven toolchain.
4. Read the account, money and transfer domain classes and their unit tests.
5. Trace TransferController → TransferOrchestrationService → JDBC repositories.
6. Read the transfer sequence diagram and ADRs for the transaction boundary.
7. Inspect Liquibase migrations before changing persistence.
8. Follow outbox → Kafka publisher → inbox → reconciliation and read the operations notes.
9. Run PostgreSQL/Kafka Testcontainers tests and the HTTP security tests.
10. Update docs/progress.md with exact evidence; never promote a planned or unverified capability to Done.

## 15. Contribution and documentation standards

Every meaningful feature should be accompanied by:
- a clearly stated business problem and non-goals;
- domain invariants and transaction boundary;
- API/event/schema contract changes;
- an ADR when the design introduces a durable architectural choice;
- unit tests plus integration tests for database/broker semantics;
- failure and retry behaviour, including duplicate/unknown outcomes;
- security and synthetic-data considerations;
- updated diagrams and operations notes where relevant;
- exact commit/PR/CI evidence in the canonical progress tracker.

Do not claim exactly-once delivery, production readiness, complete module coverage or security certification without evidence. Keep documentation explicit about whether a feature is implemented, tested, merged or only planned.

---

**Safety reminder:** this is an educational simulation. Never deploy it, connect it to production systems, use real customer data, or process real funds.
