# Project Progress Tracker

Last reconciled: 2026-12-19
Source of truth: this file on `main`. Update it in the same PR as meaningful project work.
Rule: a topic is eligible to start only when every dependency is marked **Done**. **Unverified** is not Done.

## Project baseline

| Item | Current value |
|---|---|
| Default branch | `main` |
| Verified main commit at tracker creation | `c533bf9a978abf3355158a02dbee86538c8f9621` |
| Java baseline | Java 17 |
| Backend baseline | Spring Boot / Maven |
| Test baseline | JUnit 5, Mockito; Testcontainers for integration tests |
| Main CI at recorded commit | Java CI — passed |
| Financial safety | Simulated data only; append-only ledger; idempotent critical commands; no secrets or real PII |

## Topic sequence and status

Statuses below are deliberately conservative: the README establishes the technology baseline, but does not prove that each curriculum topic is complete. Verify the topic's owned lesson, implementation and tests before changing **Unverified** to **Done**.

| Order | Topic | Status | Depends on | Done criteria |
|---:|---|---|---|---|
| 1 | Java 17 / JVM / Core Java | Unverified | None | Sequential lessons, Java implementation, unit tests, failure cases and interview notes reviewed |
| 2 | Spring Boot | Unverified | Java 17 / JVM / Core Java | Production-oriented module, configuration/security/validation tests and operational notes |
| 3 | Microservices | Unverified | Spring Boot | Service boundaries, API contracts, resilience, consistency, observability and integration tests |
| 4 | Kafka | In Progress — PR #23 open | Microservices | Durable outbox/inbox, duplicate handling, ordering/retry/DLQ semantics, integration tests and docs |
| 5 | SQL / PostgreSQL | Unverified | Spring Boot | Schema/migrations, transaction and locking examples, query tuning, integration tests |
| 6 | Redis / RabbitMQ | Unverified | Microservices | Cache correctness/TTL/eviction and broker reliability patterns, tests and operational guidance |
| 7 | Docker / Kubernetes / CI-CD | Unverified | Spring Boot | Reproducible container build, deployment manifests, probes, resource limits and pipeline validation |
| 8 | React / TypeScript | Unverified | Backend API contracts | Accessible UI flows, API integration, validation and UI tests |
| 9 | System Design | Unverified | Microservices, Kafka, SQL/PostgreSQL, Redis/RabbitMQ | HLD/LLD, capacity assumptions, trade-offs, failure modes and architecture review |
| 10 | BFS — Banking and Financial Services | Unverified | Java and relevant platform foundations | Domain lessons and simulated banking workflows with ledger, controls, reconciliation and tests |
| 11 | DSA | Unverified | Java 17 / JVM / Core Java | Progressive Java 17 solutions, complexity, edge cases, tests and production use cases |

## Open workstreams — observed at tracker creation

Do not edit another lane's branch or owned files. Reconcile each item only after reviewing its PR and final CI on the exact head SHA.

| PR | Workstream | Branch | Tracker status | Dependency / coordination note |
|---:|---|---|---|---|
| #18 | Webhook HMAC signature foundation | `feature/webhook/hmac-signature-foundation` | Open — validation/reconciliation required | Cryptographic foundation; delivery must use this signer/key-resolution contract |
| #23 | Kafka durable outbox and inbox | `feature/messaging/kafka-outbox-integration` | Open | Keep isolated from other active feature branches |
| #25 | Authenticated internal transfer REST API | `feature/api/internal-transfer-rest-endpoint` | Open | Coordinate against transfer idempotency and ledger contracts |
| #26 | Active workstream reconciliation | `docs/reconcile-active-workstreams-2026-12-19` | Open | Documentation-only reconciliation |
| #27 | Webhook subscription and event persistence | `feature/webhook/subscription-event-persistence` | Open | Separate from HMAC; outbound delivery depends on HMAC and persistence foundations |

## Reconciliation after tracker creation (2026-12-19)

Latest main: `a48a7b6443ab6a933e6d679d87e833ad5a626fc1`. PR #27 is merged; Java CI run [#50467147281](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50467147281) passed on this exact SHA. PR #28 added this canonical tracker at `4413ae3`; its Java CI run [#50466586774](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50466586774) passed.

| Workstream | Branch / head | Current status | Evidence / next gate |
|---|---|---|---|
| PR #18 — Webhook HMAC signature | `feature/webhook/hmac-signature-foundation` / `903c53a` | Open; clean mergeability; CI passed | Exact-head run [#50453416724](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50453416724); still requires review and merge |
| PR #23 — Kafka outbox/inbox adapter | `feature/messaging/kafka-outbox-integration` / `adedf69` | Open; clean mergeability; CI passed | Exact-head run [#50460332589](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50460332589); still requires review and merge |
| PR #25 — Internal transfer REST API | `feature/api/internal-transfer-rest-endpoint` / `304992b` | Open; clean mergeability; CI passed | Exact-head run [#50464326581](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50464326581); still requires review and merge |
| PR #26 — Active workstream reconciliation | `docs/reconcile-active-workstreams-2026-12-19` / `0c42f0f` | Open; clean mergeability; CI passed | Exact-head run [#50464684206](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50464684206); still requires review and merge |
| Java 17 configuration lesson | `main` / `a9121f2` | Merged | Java CI run [#50458725374](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50458725374) passed; Java core sequence remains Unverified overall |
| Interview answer audit | `docs/interview-answer-audit` / `d509682` | Pushed; no PR | 111 answers added across 15 unowned sections; six Lesson 09 answers remain owned by PR #23 |
| Java OOP Topic 1.1 | `lane-a-java-1-1-oop` / `7ab916d` | Pushed; no PR | Documentation checks passed; reconcile its divergent `docs/progress.md` with this canonical tracker before proposing a PR |
| Chart-of-accounts persistence | `feature/ledger/account-chart-persistence-2026-12-19` / `1902740` | Pushed; no PR | 23 focused tests passed on Java 17 after rebasing migration to 007; GitHub CI and PostgreSQL/Testcontainers verification remain pending |

The four open PRs above are mergeable and have passing exact-head checks, but remain open and unmerged. Do not report them as merged or complete until their merges are verified.

## Execution rules

- One topic = one AI agent = one dedicated branch = explicitly owned files.
- Core implementation topics run sequentially in the order above. Documentation, test planning, interview preparation and DSA may run in parallel only when their dependencies are satisfied.
- Maximum four parallel lanes. Never edit another agent's active branch or owned files.
- Before assigning work, verify the current `main`, open PRs, exact-head CI, and this tracker. Read only `README.md`, this file, and files owned by the lane.
- Test-first: add unit tests before implementation; add integration tests for persistence, messaging and external boundaries.
- Banking invariants: append-only ledger, balanced postings per currency, idempotent commands/consumers, concurrency safety, explicit unknown timeout outcomes and compensating entries.
- Use synthetic data only. Never commit secrets, credentials, tokens, card PIN/CVV or customer PII.
- Every lane reports: Done / Files / Tests / Blocked / Next. Update this tracker when work is merged, not merely when a branch is pushed.

## Initial next actions

1. Reconcile PRs #18, #23, #25, #26 and #27 independently; do not modify their branches.
2. Validate each PR's latest head SHA and CI before merge decisions.
3. After those dependencies are resolved, verify Java topic completion from its owned lesson, code and tests; then assign the next eligible core topic.
