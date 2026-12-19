# Concept-to-Code Developer Story Workbook

> Learning-only backlog. Use synthetic data and disposable local infrastructure. This is a guided way to turn Academy concepts into small, testable repository changes; it is not a claim that every story below is already implemented.

## 1. Purpose and working model

This workbook translates Academy topics into Jira-style delivery units:

- **Epic:** a capability or learning outcome spanning multiple stories.
- **Feature:** a coherent slice of behaviour within an epic.
- **User story:** a learner/developer outcome expressed from a user or operator perspective.
- **Task:** an implementation, design, testing or documentation activity.
- **Subtask:** a small, reviewable action with one clear output.
- **Acceptance criteria:** observable conditions that must hold before a story is done.

Use the same story to learn the concept, implement a local feature, test it, inspect failures and explain the design in an interview.

### Recommended learning loop

1. Read the linked Academy lesson and write down the business problem in your own words.
2. Identify the invariant: what must always be true? Examples: a transfer is never posted twice; a ledger journal balances per currency; a consumer can safely receive a duplicate.
3. Sketch the simplest design and list at least two alternatives.
4. Create a dedicated branch and implement only the story's owned files.
5. Write unit tests first; add integration tests when a real boundary is involved.
6. Run the narrow test, then the module build, then repository CI.
7. Inject invalid input, duplicate requests, concurrency and dependency failure.
8. Record evidence, limitations and operational signals.
9. Answer the story's follow-up questions without claiming unperformed production experience.

## 2. Local repository workflow

### Prerequisites

- JDK 17 and Maven 3.9+.
- Git and a local clone of this repository.
- Optional: Docker for disposable PostgreSQL, Kafka or Redis exercises.
- Never use real customer information, credentials, payment rails or production endpoints.

### Clone and baseline

```bash
git clone https://github.com/nktmane8/enterprise-banking-platform.git
cd enterprise-banking-platform
git switch main
git pull --ff-only
java -version
mvn -version
mvn -f java-learning-labs/pom.xml clean verify
```

The isolated Java labs are the first choice for Core Java stories. Use the simulated Spring Boot application only for stories that explicitly need application, persistence or messaging boundaries. Check `docs/progress.md` before assuming a capability exists.

### One story, one branch

```bash
git switch -c learning/<topic>-<story-id>
# implement only the story scope
mvn -f java-learning-labs/pom.xml test
git diff --check
git status --short
git add <owned-paths>
git commit -m "learning(<topic>): <story outcome>"
git push -u origin learning/<topic>-<story-id>
```

For a banking-platform story, run its documented Maven profile and disposable infrastructure tests. Do not enable Kafka/outbox or other opt-in workers against real services. Keep a branch focused: one concept/story, one owner, owned files only. If a shared index or progress tracker is needed, update it deliberately and resolve concurrent edits before merging.

### Suggested local structure for a new isolated lab

```text
java-learning-labs/
  src/main/java/.../<topic>/
  src/test/java/.../<topic>/
  README.md
```

Use Java 17 language/API features as the baseline. If a Java 21 alternative is taught (for example virtual threads), label it explicitly and keep the Java 17 path runnable. Do not raise the whole project baseline for one optional example.

## 3. Definition of Ready and Definition of Done

### Definition of Ready

- [ ] Academy lesson and prerequisite are identified.
- [ ] Business scenario and expected learner outcome are clear.
- [ ] Acceptance criteria are observable and testable.
- [ ] Data is synthetic; external dependencies are disposable or mocked.
- [ ] API/data contracts and invariants are stated.
- [ ] Security, concurrency and failure cases have been considered.
- [ ] Story scope is small enough for one focused PR.

### Definition of Done

- [ ] Implementation follows the story contract and Java version baseline.
- [ ] Unit tests cover happy path, invalid input, boundaries and regression.
- [ ] Integration/contract tests cover relevant persistence or network boundaries.
- [ ] Complexity and resource usage are stated where meaningful.
- [ ] Overflow, nullability, race conditions and duplicate behaviour are addressed.
- [ ] Security and privacy controls are reviewed.
- [ ] Logs, metrics, traces and operational failure behaviour are considered.
- [ ] Documentation, indexes and progress status are updated with evidence.
- [ ] Exact PR-head CI passes before merge; main-commit CI passes after merge.
- [ ] Unimplemented or unverified behaviour is labelled honestly.

## 4. Jira-style Academy backlog

Each epic below maps to an Academy track. Story IDs are learning backlog identifiers, not existing GitHub issue numbers.

### EPIC JAVA — Java 17 language and JVM foundations

**Academy:** `learning-academy/java/`, `learning-academy/curriculum/java-17-jvm-and-performance/`

**Feature JAVA-01 — Model money safely**

**Story JAVA-101:** As a banking developer, I want a money value object with currency and precision rules so that arithmetic cannot silently introduce floating-point errors.

Tasks and subtasks:
- Design: define currency, scale, rounding and cross-currency rules.
- Implement: immutable Money type; reject null currency/amount and unsupported scale.
- Test: addition/subtraction, negative values, rounding, currency mismatch and overflow policy.
- Explain: BigDecimal construction from String versus double; equals versus compareTo.

Acceptance: no binary floating-point money; operations preserve currency invariants; all invalid cases fail explicitly.

**Feature JAVA-02 — Understand object lifetime**

**Story JAVA-102:** As a developer, I want to observe heap, stack, metaspace and garbage collection behaviour so that I can diagnose memory pressure.

Tasks: create allocation/retention examples; compare strong and weak references; capture a small JFR recording; document heap versus native memory; test that a bounded workload does not retain unbounded objects.

Acceptance: explain allocation, reachability and GC without promising deterministic collection; identify heap, metaspace, direct-buffer and thread-stack contributions.

### EPIC COLLECTIONS — Data structures and collection internals

**Academy:** `learning-academy/java/lesson-09-collections-framework-internals.md`, interview topic 02.

**Story COL-201:** As a developer, I want stable immutable map keys so that lookup remains correct after insertion.

Tasks: implement an immutable key; write equals/hashCode tests; demonstrate a mutable-key failure in a separate test; inspect HashMap collision and resize behaviour; benchmark representative key distributions.

Acceptance: equality/hash contract holds; expected lookup complexity and collision worst cases are documented; no benchmark claims without reproducible input.

### EPIC CONCURRENCY — Thread safety and JVM memory model

**Academy:** Java/JVM curriculum lessons 03–06; interview topic 03.

**Story CON-301:** As a service developer, I want to coordinate concurrent balance reservations so that two requests cannot spend the same available amount.

Tasks: state the invariant; implement a deterministic in-memory teaching example; compare synchronized, Lock, AtomicLong and database optimistic locking; add multi-threaded stress tests; test interruption and shutdown.

Acceptance: no lost updates in tested executions; tests assert invariants rather than thread scheduling; explain happens-before and why volatile alone does not make compound updates atomic.

### EPIC STREAMS — Functional transformations and large data

**Academy:** Java/JVM curriculum lesson 02; interview topic 04.

**Story STR-401:** As a reporting developer, I want deterministic transaction aggregation so that totals are correct and repeatable.

Tasks: implement pure map/filter/reduce or collectors; use BigDecimal for amounts; define ordering and tie rules; test empty/null/duplicate inputs; compare in-memory grouping with SQL aggregation.

Acceptance: no shared mutable side effects; collector assumptions are explicit; memory cost of materialization is documented.

### EPIC SPRING — Dependency injection, APIs and transactions

**Academy:** `learning-academy/curriculum/spring-ecosystem/`, `learning-academy/spring/`; interview topic 05.

**Story SPR-501:** As an API developer, I want validated transfer request handling so that invalid commands are rejected before domain mutation.

Tasks: define request DTO and validation; map DTO to command; implement service boundary; define safe error contract; test validation, authorization and transaction rollback; add API documentation.

Acceptance: controllers do not own business invariants; errors expose no secrets or internal exception details; transaction boundary is tested through Spring context.

**Story SPR-502:** As a developer, I want to understand proxy-based transaction interception so that propagation behaves as designed.

Tasks: create separate-bean and self-invocation examples; test REQUIRED and REQUIRES_NEW; inspect rollback rules; measure connection use under nested transactions.

Acceptance: explain proxy boundary, self-invocation limitation and independent commit semantics.

### EPIC SQL — Relational modelling and persistence

**Academy:** `learning-academy/curriculum/sql-and-database-engineering/`; interview topic 06.

**Story SQL-601:** As a persistence developer, I want to prevent concurrent overdraw so that an account cannot be debited below its allowed balance.

Tasks: define schema constraints; compare @Version, SELECT FOR UPDATE and conditional UPDATE; add indexes; write concurrent integration tests with PostgreSQL; inspect EXPLAIN plans; test rollback and deadlock handling.

Acceptance: database invariant is authoritative; affected-row counts are checked; concurrency test uses the target database rather than relying only on H2.

### EPIC MICROSERVICES — Boundaries, consistency and resilience

**Academy:** `learning-academy/curriculum/microservices-and-distributed-architecture/`; interview topic 07.

**Story MS-701:** As a client, I want transfer submission to be idempotent so that retrying after a timeout does not create a second transfer.

Tasks: define key scope and retention; create unique constraint; persist request identity and outcome in the business transaction; replay the original response for duplicates; add status lookup; test concurrent duplicate submissions and key/payload mismatch.

Acceptance: at most one business effect per scoped key; timeout is treated as unknown outcome; duplicate requests return a stable result; no exactly-once network claim.

### EPIC MESSAGING — Kafka, RabbitMQ, outbox and inbox

**Academy:** `learning-academy/curriculum/messaging-and-communication/`, `learning-academy/messaging/`; interview topic 08.

**Story MSG-801:** As an event consumer, I want durable deduplication so that redelivery does not repeat a business effect.

Tasks: define event identity and partition key; persist inbox row with business update in one DB transaction; commit offset after DB commit; add bounded retries and DLT; test crash windows and replay.

Acceptance: duplicate delivery is harmless; per-key ordering assumptions are documented; DLT replay is controlled and auditable.

### EPIC REDIS — Caching and distributed coordination

**Academy:** `learning-academy/curriculum/redis-and-caching/`

**Story RED-901:** As an API developer, I want a cache-aside read path so that repeated reference-data reads reduce database load without treating cache as the source of truth.

Tasks: choose key and TTL; implement miss/load/populate; define invalidation after commit; test stampede and stale data; add metrics; simulate Redis outage.

Acceptance: cache loss does not corrupt authoritative data; stale-data tolerance is explicit; outage fallback is bounded; no unsafe distributed-lock assumptions.

### EPIC SECURITY — Identity, authorization and threat controls

**Academy:** `learning-academy/curriculum/security-compliance-and-fraud-controls/`, `learning-academy/spring/lesson-02-http-security-filter-interceptor.md`; interview topic 09.

**Story SEC-1001:** As an account holder, I want every account operation to verify resource ownership so that a valid token cannot access another customer's account.

Tasks: validate issuer/audience/signature/time/algorithm; map scopes; implement account-level authorization; test tenant/account ID substitution; redact credentials; document key rotation and CSRF/CORS threat models.

Acceptance: authentication and authorization are separate; access is denied by default; no raw token/PII in logs; security tests cover horizontal privilege escalation.

### EPIC TESTING — Correctness and quality engineering

**Academy:** `learning-academy/curriculum/testing-and-quality-engineering/`

**Story TST-1101:** As a maintainer, I want a test pyramid for transfer behaviour so that fast unit tests and realistic integration tests catch different defects.

Tasks: test domain invariants with JUnit; mock outbound ports; add Testcontainers database test; add API contract test; add concurrency and duplicate-delivery tests; record what each layer proves.

Acceptance: tests are deterministic and isolated; mocks do not replace database semantics where SQL concurrency matters; failures have actionable diagnostics.

### EPIC OBSERVABILITY — Metrics, logs, traces and SLOs

**Academy:** `learning-academy/production-engineering/`, observability/reliability curriculum.

**Story OBS-1201:** As an on-call engineer, I want to trace a transfer across API, database and event processing so that I can locate latency and failure without logging sensitive data.

Tasks: propagate trace/correlation IDs; add RED metrics; add queue age and DB pool metrics; define SLI/SLO; create dashboard/runbook; test missing trace context and high-cardinality labels.

Acceptance: metrics avoid account/customer identifiers; logs are structured and redacted; alerts identify user impact and actionable saturation.

### EPIC PLATFORM — Docker, Kubernetes and CI/CD

**Academy:** `learning-academy/curriculum/docker-kubernetes-and-platform-engineering/`, deployment-operations.

**Story PLT-1301:** As a platform developer, I want a reproducible local container build with non-root execution and health probes so that the app behaves predictably in a constrained environment.

Tasks: create multi-stage image; pin base image; run as non-root; set resource limits; define startup/readiness/liveness; test graceful shutdown; scan image and dependencies.

Acceptance: image is reproducible within stated constraints; probes reflect distinct semantics; no secrets baked into image; resource assumptions are documented.

### EPIC CLOUD — AWS and infrastructure concepts

**Academy:** `learning-academy/aws/`, cloud/on-prem curriculum.

**Story CLD-1401:** As a backend developer, I want to model an asynchronous file-processing workflow so that I understand event-driven serverless execution and failure recovery.

Tasks: sketch API Gateway → S3 → EventBridge/SQS → Lambda; define IAM least privilege; implement local adapter/mock; add retry/DLQ and idempotency; estimate cost and concurrency; document local-versus-cloud validation boundary.

Acceptance: no live cloud resources are created by the learning story; IAM and event semantics are explicit; timeout, retry and duplicate delivery are covered.

### EPIC SYSTEM DESIGN — HLD, LLD and capacity reasoning

**Academy:** `learning-academy/curriculum/hld-lld-and-system-design/`; interview topic 11.

**Story SD-1501:** As a solution designer, I want to design a transfer platform from requirements to deployment view so that architectural choices can be reviewed before coding.

Tasks: state functional/non-functional requirements; estimate TPS/storage; define APIs and data model; draw context/container/component/deployment diagrams; identify consistency and failure boundaries; record ADRs and capacity assumptions.

Acceptance: design includes security, observability, recovery, SLOs and trade-offs; every estimate states assumptions and units.

### EPIC BFS — Banking and financial services domain

**Academy:** `learning-academy/banking-financial-services/`

**Story BFS-1601:** As a banking developer, I want to post a balanced double-entry journal so that every simulated transfer preserves accounting invariants.

Tasks: model chart of accounts; validate debit/credit equality per currency; make posted journal immutable; implement reversal as a compensating entry; test duplicate posting and reconciliation; explain pending/posted/failed/unknown payment states.

Acceptance: posted entries are append-only; corrections are compensating entries; transaction and ledger invariants are tested; synthetic data only.

### EPIC DSA — Algorithms and complexity

**Academy:** `learning-academy/dsa/`, `learning-academy/curriculum/data-structures-and-algorithms-java-17/`; interview topic 12.

**Story DSA-1701:** As a developer, I want to implement top-K frequency with deterministic output so that I can select an efficient algorithm and explain its limits.

Tasks: define tie ordering; count in HashMap; select with size-k heap; test k <= 0, k > unique count and empty input; compare sort-all and heap; document expected O(n + u log k) time and O(u + k) space.

Acceptance: output is deterministic; arithmetic and comparator behaviour are safe; complexity assumptions are stated.

### EPIC FRONTEND — React and TypeScript

**Academy:** `learning-academy/curriculum/react-and-frontend-engineering/`

**Story UI-1801:** As a user of the simulated banking UI, I want an accessible transfer form with validation and clear pending/error states so that I can understand command outcomes.

Tasks: define typed API client; implement controlled form; validate amount and beneficiary; handle loading/success/unknown/error states; test keyboard and screen-reader labels; add component and Playwright tests.

Acceptance: no secrets in browser storage; server remains authoritative for validation; unknown outcome offers status lookup rather than blind resubmission.

### EPIC AI — Retrieval and agentic engineering

**Academy:** `learning-academy/curriculum/ai-engineering-and-agentic-systems/`

**Story AI-1901:** As a knowledge-base user, I want source-grounded retrieval answers so that generated explanations can be checked against retrieved documents.

Tasks: chunk synthetic docs; compare BM25 and vector retrieval; implement hybrid ranking; cite retrieved chunks; test prompt injection and unsupported questions; measure recall/precision and latency.

Acceptance: retrieved content is treated as untrusted data; answer cites evidence; no secret or personal data is ingested; unsupported answers are declined or qualified.

## 5. Fully worked story example — Transfer idempotency

**Epic:** Microservices and BFS  
**Feature:** Duplicate-safe transfer command  
**Story:** As a client, I want to retry a transfer request with the same idempotency key after a timeout without creating a second transfer.

### Business rule and invariants

- The key is scoped to an authenticated caller and operation.
- The same key plus same canonical request returns the original outcome.
- The same key plus a different request is rejected as a conflict.
- The transfer and idempotency outcome commit atomically.
- A timeout after commit is an unknown client outcome, not proof of rollback.

### Tasks and subtasks

1. **Contract**
   - Define header format, length and allowed characters.
   - Define retention period and behaviour after expiry.
   - Define response for first request, replay and payload mismatch.
2. **Persistence**
   - Add a unique constraint on caller, operation and idempotency key.
   - Store canonical request hash, transfer ID, status and response reference.
   - Keep the record and transfer mutation in one transaction.
3. **Service implementation**
   - Validate authorization before returning a stored response.
   - Handle concurrent insert conflict by reading the winning record.
   - Avoid a check-then-insert race without a database constraint.
4. **Tests**
   - Same key/same payload sequential replay.
   - Same key/different payload conflict.
   - Two concurrent requests with the same key.
   - Failure before commit and failure after commit but before response.
   - Expired key and retention policy.
5. **Operations**
   - Count replay, conflict and in-progress outcomes.
   - Do not log raw key if it can be sensitive; use a safe hash/correlation.
   - Provide a status lookup and reconciliation path.

### Acceptance criteria

- At most one transfer record and one ledger effect exist for concurrent identical requests; a valid successful command produces one effect.
- The duplicate receives the original stable result.
- Payload mismatch is rejected.
- A failed transaction leaves neither transfer effect nor committed idempotency outcome.
- Integration tests run against PostgreSQL; a mock-only test is insufficient for uniqueness/concurrency proof.

### Interview follow-ups with model answers

**Why not use an in-memory ConcurrentHashMap?**  
It coordinates only one JVM and is lost on restart. Multiple pods can accept the same key independently. A durable database uniqueness constraint or shared atomic coordination is required.

**Does idempotency guarantee exactly-once delivery?**  
No. Networks and brokers can redeliver. Idempotency makes repeated commands or events produce one business effect within a defined key scope and retention window.

**What happens if the same key is reused after expiry?**  
The contract must define it. If the original transfer can still be referenced or replayed, reuse may be unsafe. Retention must exceed the maximum retry/reconciliation window or a durable business reference must prevent duplication.

## 6. Story template for new Academy topics

Copy this template into a GitHub issue or project board:

```markdown
## Epic / Feature
## Story
As a <role>, I want <capability>, so that <outcome>.

### Business context
### Concept / Academy lesson
### Invariants and assumptions
### API / data / event contract
### Tasks
- [ ] Design
  - [ ] ...
- [ ] Implementation
  - [ ] ...
- [ ] Unit tests
  - [ ] ...
- [ ] Integration / contract tests
  - [ ] ...
- [ ] Security / concurrency / failure tests
  - [ ] ...
- [ ] Documentation / observability
  - [ ] ...

### Acceptance criteria
- [ ] ...
### Complexity / resource impact
### Trade-offs and alternatives
### Interview follow-up questions and answers
### Evidence
- Branch / PR:
- Exact PR-head SHA:
- CI run:
- Main merge SHA and post-merge CI:
### Status
Planned | Ready | In progress | In review | Merged | Verified | Blocked
```

## 7. Progress and evidence rules

- A story is **Planned** until its prerequisites and acceptance criteria are clear.
- **Implemented** means code or lesson content is committed, not necessarily tested.
- **Tested** requires the relevant tests to pass with evidence.
- **Merged** requires a merged PR and merge commit SHA.
- **Verified** requires exact PR-head CI before merge and main-commit CI after merge.
- **Operationally validated** is reserved for explicit runtime, security, observability and recovery evidence in the stated local/disposable environment.
- A curriculum placeholder is not a completed lesson. A design diagram is not an implementation. A mock test is not proof of database concurrency behaviour.

Use `docs/progress.md` as the delivery source of truth and `docs/TECHNICAL_SKILLS_MATRIX.md` for the broader skills inventory. Keep this workbook as the story-planning and hands-on execution guide.
