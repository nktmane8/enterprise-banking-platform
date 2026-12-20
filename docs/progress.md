# Project Progress Tracker

Last reconciled: 2026-12-20 (main at `8a3564cc0a7d7395abda1a0ba9c9a048e5e0c253`; PR #85 documentation reconciliation merged; exact-head Java 17/21 CI [#50636641997](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636641997) and post-merge main CI [#50646030374](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646030374) passed)
Source of truth: this file on `main`. Legacy `docs/PROJECT_PROGRESS.md` and `docs/PROJECT_TRACKER.md` are historical snapshots; do not use them to infer current PR status. Update it in the same PR as meaningful project work.
Rule: a topic is eligible to start only when every dependency is marked **Done**. **Unverified** is not Done.

## Project baseline

| Item | Current value |
|---|---|
| Default branch | `main` |
| Verified main commit at latest reconciliation | `8a3564cc0a7d7395abda1a0ba9c9a048e5e0c253` |
| Java baseline | Java 17 |
| Backend baseline | Spring Boot / Maven |
| Test baseline | JUnit 5, Mockito; Testcontainers for integration tests |
| Main CI at recorded commit | Java CI run [#50646030374](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646030374) for `8a3564cc` completed successfully on Java 17 and Java 21 |
| Project purpose | Learning platform only; no production deployment, real integrations or live financial activity |
| Financial safety | Synthetic data only; disposable local/test infrastructure; no secrets or real PII |

## Topic sequence and status

Statuses below are deliberately conservative: the README establishes the technology baseline, but does not prove that each curriculum topic is complete. Verify the topic's owned lesson, implementation and tests before changing **Unverified** to **Done**.

| Order | Topic | Status | Depends on | Done criteria |
|---:|---|---|---|---|
| 1 | Java 17 / JVM / Core Java | In progress | None | Sequential lessons, isolated Java 17 labs, JUnit tests, failure cases and interview notes reviewed |
| 2 | Spring Boot | Unverified | Java 17 / JVM / Core Java | Learning-only Spring Boot module, configuration/security/validation exercises and simulated operational notes |
| 3 | Microservices | Unverified | Spring Boot | Service boundaries, API contracts, resilience, consistency, observability and integration tests |
| 4 | Kafka | Merged — PR #23 | Microservices | Kafka adapter merged; exact-head Java CI passed before merge. Verify broker-backed integration profile before claiming runtime readiness |
| 5 | SQL / PostgreSQL | Unverified | Spring Boot | Schema/migrations, transaction and locking examples, query tuning, integration tests |
| 6 | Redis / RabbitMQ | Unverified | Microservices | Cache correctness/TTL/eviction and broker reliability patterns, tests and operational guidance |
| 7 | Docker / Kubernetes / CI-CD | Unverified | Spring Boot | Local container exercises, disposable test infrastructure, probes and resource-limit simulations; no deployment |
| 8 | React / TypeScript | Unverified | Backend API contracts | Accessible UI flows, API integration, validation and UI tests |
| 9 | System Design | Unverified | Microservices, Kafka, SQL/PostgreSQL, Redis/RabbitMQ | HLD/LLD, capacity assumptions, trade-offs, failure modes and architecture review |
| 10 | BFS — Banking and Financial Services | Unverified | Java and relevant platform foundations | Domain lessons and simulated banking workflows with ledger, controls, reconciliation and tests |
| 11 | DSA | Learning — partial | Java 17 / JVM / Core Java | BFS/DFS lessons and coding-pattern/formula reference exist; progressive executable Java 17 solutions, tests and production use cases remain pending |

## Open workstreams — latest verified state (2026-12-19)

| PR | Workstream | Branch | Tracker status | Dependency / coordination note |
|---:|---|---|---|---|
| #18 | Webhook HMAC signature foundation | `feature/webhook/hmac-signature-foundation` | Merged | Merged to main; verify merged commit and CI evidence in PR history. |
| #23 | Kafka durable outbox and inbox | `feature/messaging/kafka-outbox-integration` | Merged | Merged to main; broker-backed integration profile remains a separate runtime-readiness check. |
| #25 | Authenticated internal transfer REST API | `feature/api/internal-transfer-rest-endpoint` | Closed — superseded by PR #29 | Usable API implementation salvaged into `integration/salvaged-internal-transfer-api`; stale tracker edits excluded. |
| #26 | Workstream reconciliation | `docs/reconcile-active-workstreams-2026-12-19` | Closed — stale documentation superseded | No executable application code; its dated status snapshot was not copied. Canonical `docs/progress.md` remains authoritative. |
| #27 | Webhook subscription and event persistence | `feature/webhook/subscription-event-persistence` | Merged | Merged to main; delivery/security integration remains subject to its own validation. |
| #29 | Authenticated internal transfer REST API | `integration/salvaged-internal-transfer-api` | Merged | Exact-head Java CI run #50470384224 passed; request validation, ADR, sequence diagram and BFS lesson merged. Public deployment remains blocked pending trusted authentication integration. |
| #30 | Owner review: money precision, inbox identity integrity and documentation reconciliation | `review/platform-quality-hardening-2026-12-19` | Merged | Exact-head Java CI run #50471442417 passed; merge commit `775e156b46e81bfba5f0b6078953adcbf45cfe0e`. |
| #31 | Safe, scoped transfer API error contract | `fix/transfer-api-safe-error-contract` | Merged | Exact-head Java CI run #50470991552 passed; advice is scoped to TransferController and returns generic non-sensitive messages. |
| #32 | Learning-only policy and isolated Java 17 labs | `learning/java-foundations-sandbox-policy` | Merged | Exact-head CI #50472002585 passed; merge-triggered main CI #50477571777 passed. |
| #33 | Java 17 OOP fundamentals integration and composition lab | `learning/java-oop-topic-1-1-integration` | Merged | Merged at `d2d38da500304bf48aa6e53906b9eb2d8b06ef9c`; exact-head CI #50477755251 and main CI #50478626330 passed. |
| #34 | Java 17 Strings, String Pool and Unicode lab | `learning/java-strings-unicode` | Merged | Merged at `df0c2b350a12f109f60365b73bf16e5cc58c4f42`; exact PR head `8ba2c73cb4766ad5aee20f7d6f77a1bf033b9e6c`; Java CI run [#50478997956](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50478997956) passed. |
| #35 | Java 17 exceptions and error design lab | `learning/java-exceptions-error-design` | Closed — superseded by PR #40 | Initial head `553c12d42f90a131f58e2a671712ab9f62e55262` failed run #50479788108 due to shared non-web security context; replaced by rebased PR #40. |
| #37 | Scope HTTP security configuration to servlet contexts | `fix/security-config-nonweb-test-context-2026-12-19` | Superseded | Rebased as PR #39 and merged at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI [#50483019593](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50483019593) passed. |
| #38 | Engineering leadership lesson: confidence, ownership, focus and stress management | `learning/leadership-confidence-focus-stress-lesson-2026-12-19` | Merged | Merged at `fd2e1219a1bf14cf0c741888f54503c42977cf3f`; includes scenarios, daily practice, evaluation rubric, interview answer and completion checklist. |
| #39 | Rebased servlet-only security configuration fix | `fix/security-nonweb-context-rebased-2026-12-19` | Merged | Merged to main at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI #50483019593 passed. |
| #40 | Rebased Java 17 exceptions and error design lab | `learning/java-exceptions-error-design-test-first-2026-12-19` | Closed — superseded by PR #41 | Exact-head CI #50483513594 passed, but main advanced two commits; content is rebased again in PR #41 with a fresh exact-head CI run. |
| #41 | Final rebase: Java 17 exceptions and error design lab | `learning/java-exceptions-error-design-final-rebase-2026-12-19` | Merged | Merged at `9595cf82c50491bfdb9e2af6dc28d9d8b3ec8719`; exact-head Java CI #50486209246 and merge-triggered main CI #50486496897 passed. |

| #42 | Recovered interview answer audit (first rebase) | `docs/interview-answer-audit-rebased-2026-12-19` | Closed — superseded by PR #43 | Recovered model-answer material; replaced by a final rebase after main advanced. |
| #43 | Final rebase: substantive Developer/Lead interview answers across Academy | `docs/interview-answer-audit-final-rebase-2026-12-19` | Merged | Merged at `aaa28f15160ddf079c4f203688ae40c92ec98961`; exact-head Java CI #50486812405 passed. |
| #44 | Leadership Lesson 03 — Speech Clarity and Structured Technical Communication | `learning/leadership-speech-clarity-final-rebase-2026-12-19` | Merged | Merged at `2f9dc06820e5b9a7a25723d446a3ab18c6c547e9`; exact-head Java CI #50487011667 passed. |
| #45 | Scoped chart-of-accounts persistence | `feature/ledger-account-scope-persistence-clean-2026-12-19` | Merged | Merged at `b1db6b7a082e817267bc17bc5c6e1d372cfa5880`; exact-head CI #50488210094 and main CI #50488332052 passed. |
| #46 | First opt-in outbox worker attempt | `feature/outbox-opt-in-worker-2026-12-19` | Closed — superseded by PR #47 | Exact-head CI #50488495451 failed in OutboxWorkerConfigurationTest due to Duration conversion in ApplicationContextRunner. |
| #47 | Outbox dispatcher runtime and scheduled worker (first recovery) | `feature/outbox-dispatch-runtime-final-rebase-2026-12-19` | Closed — superseded by PR #51 | Earlier exact-head run #50488590647 failed. An intermediate revised head passed #50488856871, but final branch advanced without exact-head CI and became behind main. Clean rebase PR #51 passed exact-head CI. |
| #48 | Leadership Lesson 04 — Voice Impact, Executive Presence and Presentations | `learning/leadership-voice-impact-lesson-04-2026-12-19` | Merged | Merged at `c28e856906ca965b22bd4e47352aa5c445b83d4e`; exact-head Java CI #50488617162 and main CI #50488988367 passed. |
| #49 | Transactional, append-only journal posting invariants (first recovery) | `feature/ledger-deferred-posting-invariants-final-2026-12-19` | Closed — superseded by PR #52 | Exact-head runs #50489222344, #50489546180 failed on translated exceptions and runtime-role privileges; changes were corrected and rebased on current main in PR #52. |
| #50 | Outbox dispatcher with fenced lease acknowledgements (duplicate recovery) | `feature/outbox-dispatch-runtime-ci-reopened-2026-12-19` | Closed — superseded by PR #51 | Duplicate recovery branch; its functionality is merged through PR #51. |
| #51 | Opt-in outbox dispatcher, scheduled worker and fenced lease acknowledgements | `feature/outbox-dispatch-runtime-clean-rebase-2026-12-19` | Merged | Merged at `f952958ccf9ecb730839420148ed2b14649996b8`; exact-head CI #50489423447 and merge-triggered main CI #50489601203 passed. |
| #52 | Final rebase: transactional, append-only journal posting invariants | `feature/ledger-deferred-posting-clean-rebase-2026-12-19` | Merged | Merged at `30127b98c7ed233d1edf9d04d04e9aa573313aef`; exact-head Java CI #50490106538 and main CI #50490418637 passed. |
| #53 | Kafka DLT reliability, bounded retries and controlled replay | `feature/kafka-dlt-reliability-clean-rebase-2026-12-19` | Merged | Merged at `62f1985c6a0cf597affd8ff96fa965ef4924b0d4`; exact-head Java CI #50490666206 and merge-triggered main CI #50490940464 passed. |
| #54 | Repository guide, contributor instructions and deployment configuration lesson | `docs/repository-guide-agent-instructions-deployment-operations-2026-12-19` | Merged | Merged at `b315787d94bfc4ab272e4e64075bb3b9a24ffd24`; exact-head Java CI #50491179658 passed. Merge-triggered main CI #50491332729 passed. |
| #55 | Java 17 Collections Framework internals and concurrent reference index lab | `learning/java-collections-clean-rebase-2026-12-19` | Merged | Merged at `1d9b9be7d04068265e0ae2059b664c2b26b4aef0`; exact-head Java CI #50491440772 passed. Merge-triggered main CI #50491611432 passed. |
| #56 | Leadership Lesson 05 — Stakeholder communication and influence (first rebase) | `learning/leadership-stakeholder-influence-clean-rebase-2026-12-19` | Closed — superseded by PR #59 | Exact-head CI #50491491499 passed, but branch became one commit behind main after PR #55 merged. Content rebased into PR #59. |
| #57 | Consolidated interview transcript master and senior model answers | `docs/interview-transcripts-master-final-rebase-2026-12-19` | Merged | Merged at `f952958ccf9ecb730839420148ed2b14649996b8`; exact-head Java CI #50491761646 passed. Merge-triggered main CI #50491945266 passed. |
| #58 | Leadership Lesson 05 — Stakeholder communication and influence (interview-master rebase) | `learning/leadership-stakeholder-influence-final-rebase-2026-12-19` | Closed — superseded by PR #59 | Rebased after PR #57 merged; final current-main version and tracker reconciliation are in PR #59. |
| #59 | Leadership Lesson 05 — Stakeholder communication and influence (final rebase) | `learning/leadership-stakeholder-influence-after-interview-rebase-2026-12-19` | Merged | Merged at `3a1fe470d9eb263a2c533c41de08488f0bd6271a`; exact-head Java CI #50492175647 passed. Merge-triggered main CI #50492365054 is queued. |
| #60 | BFS Lesson 09 — Outbox, Inbox and Reconciliation Developer/Lead answers | `docs/bfs-outbox-inbox-interview-answers-2026-12-19` | Merged | Merged at `55e4647b2e2fc247926cacab052703234a80a89f`; exact-head Java CI #50492473734 passed. Merge-triggered main CI #50492616963 is pending. |
| #61 | Leadership Lesson 06 — Conflict resolution and production incident leadership | `learning/leadership-conflict-incident-final-rebase-2026-12-19` | Merged | Merge commit `0d51cb26bb6b7d921c8e3e04cf996cf0dbd0f01a`; exact-head CI #50492688526 and merge-triggered main CI #50493089947 passed at that time. |

PR #29 — [salvaged authenticated internal transfer REST API](https://github.com/nktmane8/enterprise-banking-platform/pull/29) — merged at `907f30691b9e0e39484520d66525e5afb750230f`; exact-head Java CI run [#50470384224](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50470384224) passed. JWT resource-server controls have since been added; public deployment remains blocked pending a real trusted issuer/JWKS, production policy and abuse-control validation.

Additional branches reported on 2026-12-19:
- Java OOP Topic 1.1: `lane-a-java-1-1-oop` — source branch preserved; lesson integrated via PR #33 without importing its duplicate tracker.
- Interview answer audit: `docs/interview-answer-audit` — pushed, no PR; 111 Q&A pairs reported; review exact branch diff before integration.
- Ledger chart-of-accounts persistence: `feature/ledger/account-chart-persistence-2026-12-19` — pushed, no PR; 23 focused tests passed, PostgreSQL/Testcontainers pending; migration numbering must be reconciled with merged webhook migrations.
- Java 17 configuration lesson: reported present on main; no outstanding branch change to merge.

## Interview transcript master — 2026-12-19

- The earlier session-based transcript archive was superseded by PR #67 and replaced with a general-purpose, topic-wise interview reference.
- General/behavioural questions provide answer structures (for example, Present → Past → Strengths → Evidence → Future for “Tell me about yourself”).
- Project questions provide preparation checklists and probing prompts, not candidate-specific project narratives.
- Technical questions retain complete model answers grouped by topic.
- The current reference excludes candidate biographies, employer/client names and chronological interview-session transcripts.


## Execution rules

- One topic = one AI agent = one dedicated branch = explicitly owned files.
- Core implementation topics run sequentially in the order above. Documentation, test planning, interview preparation and DSA may run in parallel only when their dependencies are satisfied.
- Maximum four parallel lanes. Never edit another agent's active branch or owned files.
- Before assigning work, verify the current `main`, open PRs, exact-head CI, and this tracker. Read only `README.md`, this file, and files owned by the lane.
- Test-first: add unit tests before implementation; add integration tests for persistence, messaging and external boundaries.
- Banking invariants: append-only ledger, balanced postings per currency, idempotent commands/consumers, concurrency safety, explicit unknown timeout outcomes and compensating entries.
- Use synthetic data only. Never commit secrets, credentials, tokens, card PIN/CVV or customer PII.
- Every lane reports: Done / Files / Tests / Blocked / Next. Update this tracker when work is merged, not merely when a branch is pushed.

## Current learning priorities

1. Java Core lessons through Stream API and Collectors (order 8) are merged through PRs #41, #55, #69, #82 and #84. Learner practice remains; Optional/null-safety is next.
2. Interview preparation is now a reusable topic-wise guide through PR #67: general/behavioural frameworks, project-discussion guidance, and technical model answers. The old session-based archive was replaced.
3. Leadership Lessons 02–06 are merged through PRs #38, #44, #48, #59 and #61; learner practice remains.
4. Outbox dispatch and Kafka DLT reliability are merged through PRs #51 and #53. Consumer activation remains disabled until a concrete BankingEventHandler is supplied; automatic DLT replay is not implemented.
5. Transactional ledger posting is merged through PR #52. Reconciliation service unit coverage is added in PR #86; both Java 17/21 unit gates passed in run [#50646275953](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646275953). Container-backed verification is pending. End-to-end transfer overspending protection, balance projections and reconciliation correctness remain separate work.
6. Repository guide, contributor instructions and deployment-configuration learning are merged through PR #54. BFS Lesson 09 interview answers are complete through PR #60.
7. Keep the learning-only boundary: synthetic data, local/disposable test infrastructure, no production deployments or live financial integrations.

## Learning-only scope update — 2026-12-19

- Repository purpose is explicitly educational. Do not deploy this project or connect it to production banking systems.
- The only workflow currently present under .github/workflows is Java CI; no deployment workflow is configured in the repository.
- PR #32 merged the learning-only policy, separate Java 17 lab Maven module and equality/hashCode/immutability exercise. Exact-head CI #50472002585 and main CI #50477571777 passed.
- PR #33 merged the OOP Topic 1.1 lesson and executable composition/polymorphism lab. Exact-head CI #50477755251 and main CI #50478626330 passed.
- PR #34 merged Strings/String Pool/Unicode and its test-first Java lab; main CI #50478997956 passed.
- PR #35 was closed after its CI failure; rebased PR #40 passed exact-head CI but became stale when main advanced; replacement PR #41 is now based on current main and awaits its own exact-head CI.
- PR #39 merged the servlet-only security context fix; exact-head CI #50483019593 and main CI #50483281603 passed.
- Java OOP source branch `lane-a-java-1-1-oop` remains untouched; its lesson was copied through a dedicated integration branch.

## Additional work reported on 2026-12-19

| Workstream | Branch | Status | Evidence / next action |
|---|---|---|---|
| Java 17 configuration fundamentals | `docs/java-configuration-fundamentals` | Present on main | Lesson verified on main; reported uncommitted ledger changes in original worktree are not part of this branch. |
| Java OOP Topic 1.1 | `lane-a-java-1-1-oop` | Integrated via PR #33 | Source branch and duplicate tracker remain untouched. |
| Interview answer audit | `docs/interview-answer-audit` | Pushed; no PR | 111 Q&A pairs across 15 sections; PR #23 is merged, while six Lesson 09 answers still need follow-up integration and review. |
| Ledger chart-of-accounts persistence | `feature/ledger/account-chart-persistence-2026-12-19` | Pushed; no PR | 23 focused Java 17 tests passed; migration numbering conflicts with webhook migration 006; rename to 007 and run PostgreSQL/Testcontainers before PR. |


## Java learning review — 2026-12-19

- PR #32: learning-only policy and isolated Java 17 labs merged; exact-head CI #50472002585 and main CI #50477571777 passed.
- PR #33: OOP fundamentals and executable composition lab merged at `d2d38da500304bf48aa6e53906b9eb2d8b06ef9c`; exact-head CI #50477755251 and main CI #50478626330 passed.
- PR #34: Java Strings/String Pool/Unicode lesson and tests-first implementation merged as `df0c2b350a12f109f60365b73bf16e5cc58c4f42`; main CI #50478997956 passed.
- PR #35: initial exceptions/error-design branch was closed after CI #50479788108 failed; the rebased replacement PR #40 is open and exact-head CI #50483513594 passed.
- PR #39: servlet-only security context fix merged at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI #50483019593 passed.

## Owner review — 2026-12-19

- PR #29 merged at `907f30691b9e0e39484520d66525e5afb750230f` after updated exact-head CI run #50470384224 passed and owner review was recorded. It is a controlled integration slice, not public-deployment approval.
- PR #31 merged at `2e8b7fb65020f866a55c89d2142a063e1ac4d401` after exact-head CI run #50470991552 passed; transfer API error responses are now scoped and non-sensitive.
- PR #30 merged at `775e156b46e81bfba5f0b6078953adcbf45cfe0e` after exact-head CI run #50471442417 passed; money precision, inbox event identity, missing-account tests, reversal timestamp validation and documentation reconciliation are included.
- Review found monetary domain values could exceed PostgreSQL `NUMERIC(19,4)`; merged PR #30 adds a 15-integer-digit guard to transfer and ledger amounts with boundary tests.
- Public API deployment remains blocked pending configuration and validation of a real trusted issuer/JWKS, production audience/scope policy and deployment abuse controls. JWT resource-server code, issuer/audience checks and transfer scope enforcement are present on main.
- Outbox dispatch is not yet a verified running worker; the dispatch service has no discovered Spring bean/scheduler registration. Kafka malformed-message retry/DLQ policy also needs explicit implementation and tests.
- README startup instructions now state the PostgreSQL prerequisite. The application has no committed local PostgreSQL Compose environment yet.
- Redis, RabbitMQ, React, Kubernetes deployment, full identity-provider integration, performance testing and operational validation remain unverified/planned; do not describe the whole platform as production-ready.

## Engineering leadership and communication track — 2026-12-19

- Added a formal learning track to develop from technical credibility toward engineering leadership: Technical Skills → Personal Effectiveness → Communication → Leadership.
- Mandatory capabilities: confidence and ownership; speech clarity and structured explanations; voice impact and presentation presence; focus, prioritisation and stress management.
- Extended topics: active listening, concise executive updates, storytelling with evidence, stakeholder alignment, influencing without authority, mentoring, conflict resolution, delegation, decision-making and production incident leadership.
- The track uses practical engineering scenarios (architecture reviews, design disagreements, delivery risks, production incidents and stakeholder updates), one exercise at a time, with feedback and a stronger example response.
- Communication frameworks include PREP for concise opinions, BLUF for executive updates, SBAR for incident communication and STAR for behavioural evidence.
- Learning status: Learning — partial. Lessons 02–06 (confidence/focus, speech clarity, voice impact, stakeholder influence, and conflict/incident leadership) are authored and indexed; learner practice and Lesson 01 (code reviews, mentoring and delivery planning) remain pending. No application code or runtime capability is implied.


## Recovery audit — unfinished agent branches (2026-12-19)

| Workstream | Existing branch | Recovery status | Next action / blocker |
|---|---|---|---|
| Java Exceptions lesson | `learning/java-exceptions-error-design` and rebased PR branches | Merged through PR #41 | Complete; exact-head CI #50486209246 and main CI passed. |
| Interview model answers | `docs/interview-answer-audit`, `docs/bfs-banking-foundations-model-answers` | Merged through PR #43 | 17 Academy files updated; six Lesson 09 answers referenced by an older tracker remain unlocated. |
| Leadership communication | `docs/engineering-leadership-communication-2026-12-19` | Lesson 03 merged through PR #44 | Lessons 04–06 remain placeholders; continue sequentially. |
| Chart-of-accounts persistence | `feature/ledger/account-chart-persistence-2026-12-19` | Recovered in PR #45 | Original branch migration attempted to recreate an existing table. PR #45 evolves the current schema and adds PostgreSQL Testcontainers coverage; wait for exact-head CI. |
| Transactional ledger posting | `feature/ledger/transactional-posting` | Superseded / merged | Core append-only posting merged via PR #20; atomic orchestration via PR #21; deferred posting invariants and least-privilege runtime locks via PR #52. The old branch's migration 003 is obsolete against current schema. |
| Outbox dispatch runtime | `OutboxDispatchService`, `JdbcOutboxRepository` and opt-in scheduler | Merged — PR #51 | Dispatcher configuration, scheduled worker, fenced lease acknowledgements and tests merged. Broker delivery remains at-least-once; continue broker-backed runtime validation and operational monitoring separately. |
| Kafka DLQ handling | `KafkaMessagingConfiguration` and replay runbook | Merged — PR #53 | Bounded retry/DLT publishing and controlled replay guidance merged. Broker-backed end-to-end validation remains a separate runtime-readiness check. |
| Repository guide and agent instructions | `AGENTS.md`, `docs/REPOSITORY_LEARNING_GUIDE.md` | Merged — PR #54 | Canonical contributor guidance and repository learning guide are on main; older branches are superseded variants. |
| Deployment configuration guide | `learning-academy/deployment-operations/01-configuration-and-secrets.md` | Merged — PR #54 | Lesson and index are on main; the older branch content was verified byte-identical to main. |


## Earlier automation reconciliation — 2026-12-19 (historical snapshot before PRs #64–#70)

- At that historical checkpoint, `main` was `0d51cb26bb6b7d921c8e3e04cf996cf0dbd0f01a`; this is not the current main head.
- Verified PR [#61 — Leadership Lesson 06](https://github.com/nktmane8/enterprise-banking-platform/pull/61) is merged. Its merge is present in the latest main history.
- Verified PR #60 is merged; the prior status snapshot that labelled it in progress was stale.
- Historical main Java CI [run #50493089947](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50493089947) completed successfully for that checkpoint.
- GitHub open-PR search returned no open pull requests. Numerous pushed branches remain; branch presence alone is not evidence of active work or merge readiness. They must be inspected for unique, unmerged value before being selected.
- Current high-priority engineering work remains financial correctness: end-to-end atomic transfer/ledger orchestration and concurrent overspending protection. Existing transfer request/idempotency, lifecycle persistence, transactional ledger posting and outbox/inbox components are foundations, not proof that the complete transfer workflow is correct.
- BFS means Banking and Financial Services. The BFS foundations and customer onboarding lessons contain official reference links and caution that regulatory requirements require current-version and applicability verification. DSA remains separate.


## Interview preparation knowledge base — 2026-12-19

- Added the consolidated interview question bank and usage index in PR #64: `docs/interview-preparation/interview-master.md` and `docs/interview-preparation/README.md`.
- Content is documentation-only and separates transcript-derived questions, JD-based expected questions and general senior/lead/architect preparation additions.
- Seven interview transcripts from 26-Nov to 9-Dec-2026 remain unavailable; their questions are not fabricated.
- PR #64 merged at `90b689187ae6dad3f734943d3415f6c2661fa589`; its interview content was subsequently reorganized and sanitized by PR #67.


## Repository branch reconciliation — 2026-12-19

- Full branch inventory and per-branch dispositions: [BRANCH_AUDIT_2026-12-19.md](engineering/BRANCH_AUDIT_2026-12-19.md).
- Compared all 68 non-main remote branches against `main` at `f10892c5623571ac6b67f33fb68cf8de0456ab4d`; reviewed changed-file families and PR histories.
- Inventory at audit time: 69 remote branches total, 68 non-main; 55 merged PRs, 14 closed unmerged PRs, 0 open PRs.
- Recovered and merged unique work: PR #67 (topic-wise interview preparation; merge `490fd067c9d687a6ef833eb2af4d29b943de7b0c`), PR #68 (transfer concurrency tests and ADR-0010; merge `44e0beac8c173cd9e76f50b870b89c2575113cb6`), PR #69 (Java 17 Generics lab; merge `f10892c5623571ac6b67f33fb68cf8de0456ab4d`).
- PR #63 was closed as superseded by PR #68; the detached debit-policy classes were not merged. Its useful concurrency tests and ADR updates were rebased and merged. Original branch remains intact.
- Exact-head CI: PR #67 run [#50512391442](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512391442) passed; PR #68 run [#50512729752](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512729752) passed; PR #69 final head run [#50513045240](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513045240) passed. Main CI after PR #68 [#50512942847](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512942847) passed. Main CI after PR #69 [#50513215016](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513215016) was pending at this reconciliation.
- No remote branch deletions were performed. The connected GitHub integration has no branch/ref DELETE operation; `update_ref` only moves a ref and is not deletion. Do not report main-only until branch deletion is performed and the remote inventory is rechecked.
- The audit snapshot contains 69 branches (68 non-main) before PR #70's audit branch was created. After creating `docs/branch-inventory-reconciliation-2026-12-19`, the remote inventory has 70 branches (69 non-main); the PR #70 branch is itself a cleanup candidate after merge.
- Safe cleanup candidates are merged PR heads and branches explicitly marked superseded/duplicate in the audit. Do not delete branches with unresolved unique work until it is reviewed and preserved.


## Post-audit verification — 2026-12-19

- PR [#70 — full branch inventory and tracker reconciliation](https://github.com/nktmane8/enterprise-banking-platform/pull/70) merged at `72b6149a63d9d43598a5ad2a09f84b5426fe107f`. Exact-head Java CI [#50513409065](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513409065) passed.
- Main CI after PR #70: [#50513563428](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513563428); status was pending when this tracker update was prepared.
- Current remote inventory after creating the audit PR branch: 70 branches total (69 non-main), 56 merged PRs, 14 closed unmerged PRs and zero open PRs.
- The branch audit file is a point-in-time inventory of the 69 branches that existed before the audit branch was created. The additional branch `docs/branch-inventory-reconciliation-2026-12-19` at head `26c93a933105b898550d4e4ff48be2ede4b08af7` was merged by PR #70 and is also a cleanup candidate.
- No branches were deleted. The connected GitHub integration has no branch/ref DELETE operation. The original PR #63 branch remains preserved because its detached debit-policy classes were not accepted into main; the useful concurrency tests and ADR changes were preserved through PR #68.
- The target of `main` as the only permanent remote branch is therefore **not yet achieved**. Delete safe branches only after branch-delete capability is available; preserve the PR #63 branch until its remaining unique classes are either integrated or explicitly rejected for disposal.


## Technical interview answer quality — 2026-12-19

- Established [Technical Answer Quality Standard](TECHNICAL_ANSWER_FRAMEWORK.md) as internal author/reviewer guidance covering precise concepts, internal mechanisms, practical examples, correctness and performance, alternatives, and relevant production operations.
- Updated contributor instructions, study workflow, interview knowledge-base indexes and all 12 topic-wise interview guides.
- Interview answers must read naturally and address the needs of the question. Do not name, recite or expose the editorial standard or a fixed answer formula in user-facing answers.
- The guidance applies across Java, JVM, Spring, persistence, distributed systems, messaging, caching, security, DevOps/cloud, system design, coding and DSA.
- Expanded all 12 Academy technical topic guides in branch `docs/interview-java-core-answer-expansion-2026-12-19`: Java Core/OOP; Collections; Concurrency/JMM; Streams; Spring; JPA/Hibernate/SQL; Microservices/Distributed Systems; Kafka/Messaging; Security; DevOps/Cloud; System Design; Coding/DSA.
- The guides now contain detailed mechanisms, Java examples or design flows, correctness constraints, edge cases, complexity where relevant, alternatives/trade-offs, production operations and senior-level follow-ups.
- Updated the Academy index to describe topic coverage and keep author/reviewer guidance internal. Technical answers should read naturally; do not expose a fixed formula.
- Added `docs/interview-preparation/transcript-derived-model-answers.md`, a topic-organized answer companion covering every numbered transcript-derived question 1–101. It references the expanded Academy guides for deeper technical explanations and avoids inventing missing transcript questions or candidate-specific experience.
- The consolidated master contains 50 Senior/Lead/Architect appendix answers (Questions 102–151) and 36 coding tasks (Tasks 1–36). Their systematic audit is recorded in docs/interview-preparation/master-bank-audit-2026-12-20.md.

## Interview frequency and scenario coverage — 2026-12-20

- Added interview-preparation/interview-frequency-and-scenarios.md with qualitative Very frequently asked / Frequently asked / Role-depth dependent priorities across all 12 technical topics.
- Added two production-style scenario prompts with model-answer guidance for every main topic: Java Core/OOP, Collections, Concurrency/JVM, Streams, Spring, JPA/SQL, Microservices, Kafka/Messaging, Security, DevOps/Cloud, System Design, and Coding/DSA.
- Added individual qualitative preparation-priority labels to all 50 senior-level gap-analysis questions (102–151); they are expected interview prompts, not verbatim transcript questions.
- Frequency labels are qualitative preparation guidance, not statistical probabilities. Transcript-backed references are distinguished from general industry patterns; unavailable historical transcripts are not used to infer frequency.
- PR #74 merged transcript-derived model answers for Questions 1–101 at merge commit 191c50edafbcda3b61ca8ed5bca97af3adbb3886; exact-head PR CI run #50523687848 passed.
- PR #75 merged the frequency-priority and scenario guide at merge commit 38eceea0ba047dd2a72a30b17864920270c4f3cb; exact-head PR CI run #50524208695 passed and main push CI run #50524398220 passed.
- Completed the systematic audit of all 50 master appendix answers (Questions 102–151) and all 36 coding tasks (Tasks 1–36). Corrections, topic-guide reconciliation, limitations and validation evidence are recorded in docs/interview-preparation/master-bank-audit-2026-12-20.md.
- The frequency/scenario guide is cross-linked from both the consolidated master index and the Academy interview-preparation index.


## Master interview bank audit — 2026-12-20

- Audited all 50 Senior/Lead/Architect model answers (Questions 102–151) against the 12 Academy technical topic guides.
- Reviewed all 36 coding tasks (Tasks 1–36) for correctness, overflow, null handling, complexity, edge cases and production suitability.
- Corrected weighted-selection and token-bucket validation, transaction-aware cache invalidation, deadlock lock-order guidance, outbox row validation, event-version gap handling, Unicode code-point processing, integer overflow, LRU capacity validation, monetary precision, and deterministic top-K tie behavior.
- Added docs/interview-preparation/master-bank-audit-2026-12-20.md with question-range coverage, task-by-task audit summary, cross-guide alignment and validation limitations.
- Linked the frequency/scenario guide from the Academy index and the master question index; reconciled the Academy Coding/DSA guide's Unicode reversal and top-K tie-order examples with the master bank.
- Added the master-bank audit report to the interview-preparation index.
- A standalone Java 17 harness compiled with javac --release 17 and passed targeted tests for the corrected algorithm examples. Framework-dependent snippets remain illustrative and are not represented as a single independently compiled application.
- Audit branch: `docs/audit-senior-answers-coding-2026-12-20`; PR #76 merged at `476db4fb11032f009684f64d61bfe155a9ed2efb`. Exact-head CI #50525191817 and post-merge main CI #50526164547 both passed.


## Concept-to-code workbook and scenario follow-ups — 2026-12-20

- Added [Developer Story Workbook](../learning-academy/DEVELOPER_STORY_WORKBOOK.md), a Jira-style learning backlog spanning Java/JVM, Collections, Concurrency, Streams, Spring, SQL, Microservices, Messaging, Redis, Security, Testing, Observability, Platform, Cloud, System Design, BFS, DSA, Frontend and AI.
- Each epic includes feature/story scope, implementation tasks and subtasks, acceptance criteria and links to the corresponding Academy track. The workbook defines local clone/build/branch/test workflow, Definition of Ready/Done, progress evidence rules and a fully worked transfer-idempotency story.
- Added [Production Scenario Model Answers and Follow-ups](interview-preparation/production-scenario-model-answers-and-follow-ups.md): 24 scenario model answers and 48 answered follow-up questions across the 12 interview topics.
- Added docs/engineering/academy-repository-audit-2026-12-20.md to record inspected repository baseline, Academy coverage, Java 17/CI contract, gaps and validation boundaries.
- Updated repository, Academy, skills-matrix and interview-preparation indexes to expose the workbook, audit and model-answer resources.
- Current branch: `docs/concept-to-code-story-workbook-2026-12-20`. Documentation changes are authored; exact PR-head CI and post-merge main CI remain pending. No implementation or runtime validation is claimed for the planned stories in the workbook.


## Repository audit and DSA pattern/formula reference — 2026-12-20

- PR #77 merged at `48cb46bec95747bb17f111ca57a9cc6b02d47026`. Exact PR-head CI [#50527100558](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50527100558) passed on `be34054d09145746e493da94c2e47ac975866ce3`; both Java learning labs and simulated banking application checks succeeded.
- Post-merge main CI [#50585421623](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50585421623) completed successfully for merge commit `48cb46bec95747bb17f111ca57a9cc6b02d47026`.
- Recursive tree inventory at the PR #77 merge commit: 377 tracked files, 222 Markdown, 131 Java, 40 Java test-like files, 181 Academy Markdown files, 49 docs, 18 Java-learning-lab files and 125 banking-platform files.
- Added `learning-academy/dsa/README.md` and `coding-patterns-and-formula-reference.md`: pattern cues, prefix/difference-sum formulae, sliding windows, two pointers, binary search, stack/heap, intervals, BFS/DFS, topological sort, DSU, backtracking, DP, greedy, trie, bit manipulation and safe numeric formulae.
- Mapped coding tasks 1–36 to the underlying DSA pattern, algorithmic invariant, formula or application concept. Added expected/general model answers with What/How/Used/Correctness & Complexity/Trade-offs/Production sections.
- Kept expected questions separate from transcript-derived questions. Qualitative priority labels are revision guidance, not measured probabilities.
- Cross-linked the DSA reference from the root README, Academy index, coding topic guide and interview index. Updated the skills matrix to keep DSA at Learning — partial; no executable DSA lab or test status was inferred from documentation.
- Repository audit report: `docs/engineering/academy-repository-audit-2026-12-20.md`. It records inventory, navigation/traceability checks, Java 17/21 compatibility boundaries and explicit unverified work.
- PR #78 merged at `0ac4b6ff34068e3d4a16d1869fc80f672ebdf988`; exact-head Java 17/21 CI [#50586038111](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586038111) and post-merge main CI [#50586177659](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586177659) passed.
- **Completed:** PR #77 exact-head CI; PR #77 merge; repository inventory; DSA reference authoring and index cross-links.
- **Completed:** PR #78 exact-head CI on both Java 17 and 21; PR #78 merge.
- **Completed:** PR #78 post-merge main CI.
- **Completed:** [PR #79](https://github.com/nktmane8/enterprise-banking-platform/pull/79) merged at `96d5f13c8dd61f6eb1592f85d89b83d923adc0ab`; exact-head CI [#50586463481](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586463481) and post-merge main CI [#50586605562](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586605562) passed on Java 17 and Java 21.
- **Unverified:** line-by-line review of all 131 Java files and 40 test files; external broker/database/cache/cloud runtime integration; complete security assurance.
- **Failed:** no new failure recorded in this workstream. Missing evidence is not a pass.


## Senior interview answer framework update — 2026-12-20

- Replaced the flexible six-dimension editorial guidance with a mandatory seven-section structure for substantial technical interview answers: Concept and Production Context; Internal Working and Execution Flow; Production-Grade Java Implementation; Failure Scenarios, Correctness, Complexity and Edge Cases; Trade-offs, Alternatives and Best Practices; Production Operations, Monitoring, Security and Scalability; Senior-Level Interview Follow-up Questions with Detailed Answers.
- Added a reusable answer template at `docs/interview-preparation/SENIOR_INTERVIEW_ANSWER_TEMPLATE.md`.
- Updated `AGENTS.md`, the Academy study workflow, both interview-preparation indexes, the coding/DSA guide and expected high-yield answer guidance to enforce the same standard.
- Updated expected/general model-answer dimension labels to remove the simplified What/How/Used framing. Transcript-derived questions remain a separate evidence category.
- Coding/DSA answers additionally require problem-solving intuition, DSA pattern, formula/mathematical reasoning, algorithm invariant, dry run, optimized Java 17 solution, complexity, edge/overflow handling and alternatives.
- The repository remains Java 17 source/release compatible; Java 21-only APIs must be labelled separately.
- Merged through [PR #81](https://github.com/nktmane8/enterprise-banking-platform/pull/81) at `983263bb0cf2fbe330a7fc8641a23f8e1d369645`. Exact-head Java 17/21 CI [#50603173908](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50603173908) and post-merge main CI [#50612933348](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50612933348) passed. Legacy answer expansion and answer-level source verification remain tracked follow-ups; the merged standard does not imply every legacy answer has been individually audited.


## General-public question bank and natural answer style — 2026-12-20

- Added `docs/interview-preparation/PUBLIC_RESEARCH_SOURCES.md` with public primary-source links, source hierarchy, question curation workflow, evidence labels and privacy rules.
- General-public questions and model answers must not be generated, selected, ranked, rewritten or validated using the repository owner's resume, employment history, personal profile, private interview transcripts, private project details or prior conversations.
- Kept user-supplied Interview Master and transcript-derived answer archive isolated from the general-public question bank. The archive must not be used as question-generation evidence and must be reviewed/sanitized before any public release.
- Changed the answer standard and authoring aid so the seven dimensions are internal quality controls only. Finished model answers must be coherent natural prose, without seven visible headings, numbered sections or a printed framework.
- Converted the 24 expected/general model-answer bodies from labelled dimension bullets into connected prose. Priority labels are qualitative learning priorities, not measured interview frequencies.
- Updated public interview indexes, Academy instructions, root README and scenario-priority guidance.
- Public-source baseline includes Oracle Java SE 17 specifications/API, Spring Framework and Boot documentation, Apache Kafka documentation, PostgreSQL documentation, Redis, OWASP Cheat Sheets, OpenTelemetry, AWS Well-Architected and Kubernetes documentation. Individual answer-level source verification remains a follow-up quality gate; the source register does not claim every legacy answer is already fully audited.
- Merged with PR #81. Exact-head and post-merge Java 17/21 CI passed; the archive remains separate from the public question bank and must be sanitized before any public release.

## Java 17 lambdas and functional interfaces — 2026-12-20

- Added [Lesson 11 — Lambdas and Functional Interfaces](../learning-academy/java/lesson-11-lambdas-functional-interfaces.md) as the next sequential Core Java topic after generics.
- The lesson explains the motivation for passing behaviour as a value, functional-interface contracts, target typing, standard `java.util.function` interfaces, lambda syntax, method-reference forms, composition, effectively-final capture, checked-exception boundaries, side effects and the Java 17 `invokedynamic` implementation model.
- Added an isolated synthetic transfer-policy lab: `TransferCommand`, `TransferDecision` and `TransferBatchProcessor`, with JUnit 5 tests for order preservation, predicate composition, immutable results, null/invalid input, mapper contract violations and exception propagation.
- Updated the Java track sequence and Academy lesson index. No Spring Boot application or banking-platform runtime code was changed.
- Merged through [PR #82](https://github.com/nktmane8/enterprise-banking-platform/pull/82) at `25eeb95a7499ff2586b4cc356db17864a94c32c4`. Exact-head Java 17/21 CI [#50613147633](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50613147633) and post-merge main CI [#50614845429](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50614845429) passed. Learner practice and exercise completion remain pending.
- Scope boundary: the lab is an in-memory learning example, not payment authorization, persistence, balance reservation or a production transfer workflow.


## Current unfinished-work reconciliation — 2026-12-20

- Full inventory and prioritized unfinished-work register: [Unfinished Work and Branch Reconciliation](engineering/UNFINISHED_WORK_RECONCILIATION_2026-12-20.md).
- Verified main: `25eeb95a7499ff2586b4cc356db17864a94c32c4`. PR #82 post-merge CI run [#50614845429](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50614845429) passed both Java 17 and Java 21 jobs.
- Baseline inventory before creating this reconciliation branch: 82 branches total (81 non-main), 82 closed pull requests (68 merged, 14 closed without merge), zero open pull requests and zero open issues. The 509-entry recursive Git tree is not a line-by-line quality audit. The reconciliation branch was merged as PR #83; its branch ref remains present because branch deletion is unavailable.
- The 14 closed/unmerged PRs are superseded or intentionally rejected variants: #25→#29; #26 stale tracker snapshot; #35/#40→#41; #37→#39; #42→#43; #46/#47/#50→#51; #49→#52; #56/#58→#59; #63→#68 for concurrency tests/ADR only (detached debit-policy classes intentionally not merged); #65→#66/#68. No closed PR is still open work merely because its branch remains.
- At baseline, the 40 non-main branches without a merged PR were legacy/no-PR or superseded branches already dispositioned in [the branch audit](engineering/BRANCH_AUDIT_2026-12-19.md). The 13 later branches associated with PRs #70–#82 all have merged PRs. No unique unreviewed implementation was identified in the recorded branch dispositions.
- Remote branch deletion was not performed: the available GitHub integration does not expose a branch/ref DELETE operation. Branches remain preserved; do not claim a main-only remote.
- Java Core: Generics (track order 6) is merged through PR #69; Lambdas (order 7) is merged through PR #82. Their authored lessons/labs are present and Java 17/21 CI has passed. Learner practice is separate from repository implementation. Stream API and Collectors (order 8) is the next Core Java lesson; it is not started by this reconciliation.
- Engineering Leadership: lessons 02–06 are authored; learner practice and advanced Lesson 01 remain pending.
- DSA remains Learning — partial: pattern/formula reference and BFS/DFS lessons exist, but progressive executable Java 17 solutions and tests are pending.
- High-priority application gaps remain: verify end-to-end transfer/ledger financial invariants and balance projection/reconciliation; run disposable PostgreSQL and broker-backed Kafka integration suites; validate trusted issuer/JWKS and authorization policy; perform threat modelling and security testing. Outbox dispatcher and Kafka DLT code are merged, but broker-backed runtime behaviour is not proven by Java-only CI.
- Redis, RabbitMQ, React UI, Kubernetes deployment simulations, performance/load testing and broader cloud/on-prem operational validation remain planned or unverified. The 106 intentionally unstarted curriculum placeholders remain planned; they are not half-completed work.
- Repository-wide line-by-line review of all 131 application Java files and 40 test-like Java files remains unverified. CI success is not a substitute for that review.
- Interview quality follow-ups: verify legacy answers against primary sources individually; keep transcript-derived content separate and sanitize the private transcript archive before any public release. Seven historical interview transcripts were previously reported unavailable and must not be fabricated.


## Java 17 Stream API and Collectors — 2026-12-20

- Started Core Java curriculum order 8 from verified main `6dbc44540b5653e1071621fa6d4e4a5a1f097f47`, after Generics (PR #69) and Lambdas (PR #82) were confirmed merged and tested.
- Added [Lesson 12 — Stream API and Collectors](../learning-academy/java/lesson-12-stream-api-collectors.md) with step-by-step learning, pipeline/laziness, intermediate and terminal operations, map/flatMap, reduce versus collect, downstream collectors, custom Collector contract, parallel-stream trade-offs, complexity, correctness, exercises and senior interview follow-ups.
- Added an isolated synthetic transaction analytics lab with immutable transaction records, exact BigDecimal aggregation, grouping/partitioning, deterministic top-N and a custom non-concurrent collector.
- Added JUnit 5 coverage for aggregation correctness, empty/null/invalid input, immutability, deterministic ordering and sequential-versus-parallel collector equivalence.
- Merged through [PR #84](https://github.com/nktmane8/enterprise-banking-platform/pull/84) at `89ac56aac73b605d028bd616323eb829147ff172`. Exact-head Java 17/21 CI [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464) passed both jobs. Post-merge main CI [#50636559093](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636559093) was queued at this reconciliation and remains pending.
- Scope boundary: in-memory analytics only; no financial authorization, persistence, external I/O or production workload claims.


## Post-merge reconciliation — Java Stream API and Collectors

- PR #84 is merged at `89ac56aac73b605d028bd616323eb829147ff172`.
- Exact PR-head run [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464) completed successfully. Both `Compile and run unit tests (Java 17)` and `(Java 21)` jobs, including the isolated Java learning labs and simulated banking application checks, passed.
- Post-merge main run [#50636559093](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636559093) was queued when this entry was written; do not mark post-merge validation complete until it finishes successfully.
- Java lesson order 8 is implemented and exact-head tested. Learner practice is still separate from repository completion. Optional/null-safety is the next sequential Core Java topic.


## Reconciliation service unit coverage — 2026-12-20

- Selected after inspecting the current main branch, reconciliation SQL/service, schema migrations and existing PostgreSQL tests. Existing integration coverage verifies a matching projection and a recorded projection drift without silently changing the bank-account balance; no isolated `ReconciliationService` unit test existed.
- Added `ReconciliationServiceTest` with four cases: matching projection completes with zero exceptions; positive and negative discrepancies persist exact `BigDecimal` differences; a failed RUNNING-to-COMPLETED update is rejected; and a difference-query failure does not complete the run.
- PR [#86 — reconciliation unit coverage and gated execution](https://github.com/nktmane8/enterprise-banking-platform/pull/86), branch `test/reconciliation-unit-coverage-2026-12-20`.
- CI [run #50646275953](https://github.com/actions/runs/50646275953): the Java 17 and Java 21 unit-test gates both passed. Each banking unit suite reported 166 tests with zero failures/errors; the new `ReconciliationServiceTest` reported 4 passing tests. The unit-test jobs exclude container-backed `Postgres*Test` and `*IntegrationTest` suites.
- CI now separates unit and full-verification jobs. The full banking verification matrix has `needs: unit-tests`, so PostgreSQL/Kafka container integration suites are scheduled only after both Java-version unit-test jobs succeed.
- The full banking verification stage in run [#50646275953](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646275953) subsequently completed successfully on Java 17 and Java 21, including the PostgreSQL/Kafka container-backed suites.
- Scope remains intentionally narrow: no reconciliation SQL, ledger posting, account balance or database schema behaviour was changed. This PR improves service contract coverage and test-stage ordering; it does not establish complete financial reconciliation or production readiness.


## P0 closeout and module recovery sequence — 2026-12-21

### PR and CI reconciliation

- PR #90 was closed as a duplicate after comparing its only changed file with PR #91. Both change `JwtDecoderValidationTest.java`; PR #91 is the accepted merged implementation and adds the equivalent configured-audience rejection test. PR #90 was not merged.
- PR #91 is merged. Its exact-head CI run [#50671610230](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50671610230) passed Java 17 and Java 21 unit gates and full banking verification.
- PR #92 is merged. Its exact-head CI run [#50671709471](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50671709471) passed Java 17 and Java 21 unit gates and full banking verification.
- Documentation PR #94 was merged separately at `96acb18c40ffff51caf669dcd5c36cfc82a2d0d9`; it adds `docs/PROJECT_IMPLEMENTATION_GUIDE.md` and README navigation.
- PR #93 full banking verification run [#50672527819](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50672527819) failed on both Java versions: the Kafka JSON assertion compared insignificant JSON whitespace, and the reconciliation test used an invalid single-`# Project Progress Tracker

Last reconciled: 2026-12-20 (main at `8a3564cc0a7d7395abda1a0ba9c9a048e5e0c253`; PR #85 documentation reconciliation merged; exact-head Java 17/21 CI [#50636641997](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636641997) and post-merge main CI [#50646030374](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646030374) passed)
Source of truth: this file on `main`. Legacy `docs/PROJECT_PROGRESS.md` and `docs/PROJECT_TRACKER.md` are historical snapshots; do not use them to infer current PR status. Update it in the same PR as meaningful project work.
Rule: a topic is eligible to start only when every dependency is marked **Done**. **Unverified** is not Done.

## Project baseline

| Item | Current value |
|---|---|
| Default branch | `main` |
| Verified main commit at latest reconciliation | `8a3564cc0a7d7395abda1a0ba9c9a048e5e0c253` |
| Java baseline | Java 17 |
| Backend baseline | Spring Boot / Maven |
| Test baseline | JUnit 5, Mockito; Testcontainers for integration tests |
| Main CI at recorded commit | Java CI run [#50646030374](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646030374) for `8a3564cc` completed successfully on Java 17 and Java 21 |
| Project purpose | Learning platform only; no production deployment, real integrations or live financial activity |
| Financial safety | Synthetic data only; disposable local/test infrastructure; no secrets or real PII |

## Topic sequence and status

Statuses below are deliberately conservative: the README establishes the technology baseline, but does not prove that each curriculum topic is complete. Verify the topic's owned lesson, implementation and tests before changing **Unverified** to **Done**.

| Order | Topic | Status | Depends on | Done criteria |
|---:|---|---|---|---|
| 1 | Java 17 / JVM / Core Java | In progress | None | Sequential lessons, isolated Java 17 labs, JUnit tests, failure cases and interview notes reviewed |
| 2 | Spring Boot | Unverified | Java 17 / JVM / Core Java | Learning-only Spring Boot module, configuration/security/validation exercises and simulated operational notes |
| 3 | Microservices | Unverified | Spring Boot | Service boundaries, API contracts, resilience, consistency, observability and integration tests |
| 4 | Kafka | Merged — PR #23 | Microservices | Kafka adapter merged; exact-head Java CI passed before merge. Verify broker-backed integration profile before claiming runtime readiness |
| 5 | SQL / PostgreSQL | Unverified | Spring Boot | Schema/migrations, transaction and locking examples, query tuning, integration tests |
| 6 | Redis / RabbitMQ | Unverified | Microservices | Cache correctness/TTL/eviction and broker reliability patterns, tests and operational guidance |
| 7 | Docker / Kubernetes / CI-CD | Unverified | Spring Boot | Local container exercises, disposable test infrastructure, probes and resource-limit simulations; no deployment |
| 8 | React / TypeScript | Unverified | Backend API contracts | Accessible UI flows, API integration, validation and UI tests |
| 9 | System Design | Unverified | Microservices, Kafka, SQL/PostgreSQL, Redis/RabbitMQ | HLD/LLD, capacity assumptions, trade-offs, failure modes and architecture review |
| 10 | BFS — Banking and Financial Services | Unverified | Java and relevant platform foundations | Domain lessons and simulated banking workflows with ledger, controls, reconciliation and tests |
| 11 | DSA | Learning — partial | Java 17 / JVM / Core Java | BFS/DFS lessons and coding-pattern/formula reference exist; progressive executable Java 17 solutions, tests and production use cases remain pending |

## Open workstreams — latest verified state (2026-12-19)

| PR | Workstream | Branch | Tracker status | Dependency / coordination note |
|---:|---|---|---|---|
| #18 | Webhook HMAC signature foundation | `feature/webhook/hmac-signature-foundation` | Merged | Merged to main; verify merged commit and CI evidence in PR history. |
| #23 | Kafka durable outbox and inbox | `feature/messaging/kafka-outbox-integration` | Merged | Merged to main; broker-backed integration profile remains a separate runtime-readiness check. |
| #25 | Authenticated internal transfer REST API | `feature/api/internal-transfer-rest-endpoint` | Closed — superseded by PR #29 | Usable API implementation salvaged into `integration/salvaged-internal-transfer-api`; stale tracker edits excluded. |
| #26 | Workstream reconciliation | `docs/reconcile-active-workstreams-2026-12-19` | Closed — stale documentation superseded | No executable application code; its dated status snapshot was not copied. Canonical `docs/progress.md` remains authoritative. |
| #27 | Webhook subscription and event persistence | `feature/webhook/subscription-event-persistence` | Merged | Merged to main; delivery/security integration remains subject to its own validation. |
| #29 | Authenticated internal transfer REST API | `integration/salvaged-internal-transfer-api` | Merged | Exact-head Java CI run #50470384224 passed; request validation, ADR, sequence diagram and BFS lesson merged. Public deployment remains blocked pending trusted authentication integration. |
| #30 | Owner review: money precision, inbox identity integrity and documentation reconciliation | `review/platform-quality-hardening-2026-12-19` | Merged | Exact-head Java CI run #50471442417 passed; merge commit `775e156b46e81bfba5f0b6078953adcbf45cfe0e`. |
| #31 | Safe, scoped transfer API error contract | `fix/transfer-api-safe-error-contract` | Merged | Exact-head Java CI run #50470991552 passed; advice is scoped to TransferController and returns generic non-sensitive messages. |
| #32 | Learning-only policy and isolated Java 17 labs | `learning/java-foundations-sandbox-policy` | Merged | Exact-head CI #50472002585 passed; merge-triggered main CI #50477571777 passed. |
| #33 | Java 17 OOP fundamentals integration and composition lab | `learning/java-oop-topic-1-1-integration` | Merged | Merged at `d2d38da500304bf48aa6e53906b9eb2d8b06ef9c`; exact-head CI #50477755251 and main CI #50478626330 passed. |
| #34 | Java 17 Strings, String Pool and Unicode lab | `learning/java-strings-unicode` | Merged | Merged at `df0c2b350a12f109f60365b73bf16e5cc58c4f42`; exact PR head `8ba2c73cb4766ad5aee20f7d6f77a1bf033b9e6c`; Java CI run [#50478997956](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50478997956) passed. |
| #35 | Java 17 exceptions and error design lab | `learning/java-exceptions-error-design` | Closed — superseded by PR #40 | Initial head `553c12d42f90a131f58e2a671712ab9f62e55262` failed run #50479788108 due to shared non-web security context; replaced by rebased PR #40. |
| #37 | Scope HTTP security configuration to servlet contexts | `fix/security-config-nonweb-test-context-2026-12-19` | Superseded | Rebased as PR #39 and merged at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI [#50483019593](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50483019593) passed. |
| #38 | Engineering leadership lesson: confidence, ownership, focus and stress management | `learning/leadership-confidence-focus-stress-lesson-2026-12-19` | Merged | Merged at `fd2e1219a1bf14cf0c741888f54503c42977cf3f`; includes scenarios, daily practice, evaluation rubric, interview answer and completion checklist. |
| #39 | Rebased servlet-only security configuration fix | `fix/security-nonweb-context-rebased-2026-12-19` | Merged | Merged to main at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI #50483019593 passed. |
| #40 | Rebased Java 17 exceptions and error design lab | `learning/java-exceptions-error-design-test-first-2026-12-19` | Closed — superseded by PR #41 | Exact-head CI #50483513594 passed, but main advanced two commits; content is rebased again in PR #41 with a fresh exact-head CI run. |
| #41 | Final rebase: Java 17 exceptions and error design lab | `learning/java-exceptions-error-design-final-rebase-2026-12-19` | Merged | Merged at `9595cf82c50491bfdb9e2af6dc28d9d8b3ec8719`; exact-head Java CI #50486209246 and merge-triggered main CI #50486496897 passed. |

| #42 | Recovered interview answer audit (first rebase) | `docs/interview-answer-audit-rebased-2026-12-19` | Closed — superseded by PR #43 | Recovered model-answer material; replaced by a final rebase after main advanced. |
| #43 | Final rebase: substantive Developer/Lead interview answers across Academy | `docs/interview-answer-audit-final-rebase-2026-12-19` | Merged | Merged at `aaa28f15160ddf079c4f203688ae40c92ec98961`; exact-head Java CI #50486812405 passed. |
| #44 | Leadership Lesson 03 — Speech Clarity and Structured Technical Communication | `learning/leadership-speech-clarity-final-rebase-2026-12-19` | Merged | Merged at `2f9dc06820e5b9a7a25723d446a3ab18c6c547e9`; exact-head Java CI #50487011667 passed. |
| #45 | Scoped chart-of-accounts persistence | `feature/ledger-account-scope-persistence-clean-2026-12-19` | Merged | Merged at `b1db6b7a082e817267bc17bc5c6e1d372cfa5880`; exact-head CI #50488210094 and main CI #50488332052 passed. |
| #46 | First opt-in outbox worker attempt | `feature/outbox-opt-in-worker-2026-12-19` | Closed — superseded by PR #47 | Exact-head CI #50488495451 failed in OutboxWorkerConfigurationTest due to Duration conversion in ApplicationContextRunner. |
| #47 | Outbox dispatcher runtime and scheduled worker (first recovery) | `feature/outbox-dispatch-runtime-final-rebase-2026-12-19` | Closed — superseded by PR #51 | Earlier exact-head run #50488590647 failed. An intermediate revised head passed #50488856871, but final branch advanced without exact-head CI and became behind main. Clean rebase PR #51 passed exact-head CI. |
| #48 | Leadership Lesson 04 — Voice Impact, Executive Presence and Presentations | `learning/leadership-voice-impact-lesson-04-2026-12-19` | Merged | Merged at `c28e856906ca965b22bd4e47352aa5c445b83d4e`; exact-head Java CI #50488617162 and main CI #50488988367 passed. |
| #49 | Transactional, append-only journal posting invariants (first recovery) | `feature/ledger-deferred-posting-invariants-final-2026-12-19` | Closed — superseded by PR #52 | Exact-head runs #50489222344, #50489546180 failed on translated exceptions and runtime-role privileges; changes were corrected and rebased on current main in PR #52. |
| #50 | Outbox dispatcher with fenced lease acknowledgements (duplicate recovery) | `feature/outbox-dispatch-runtime-ci-reopened-2026-12-19` | Closed — superseded by PR #51 | Duplicate recovery branch; its functionality is merged through PR #51. |
| #51 | Opt-in outbox dispatcher, scheduled worker and fenced lease acknowledgements | `feature/outbox-dispatch-runtime-clean-rebase-2026-12-19` | Merged | Merged at `f952958ccf9ecb730839420148ed2b14649996b8`; exact-head CI #50489423447 and merge-triggered main CI #50489601203 passed. |
| #52 | Final rebase: transactional, append-only journal posting invariants | `feature/ledger-deferred-posting-clean-rebase-2026-12-19` | Merged | Merged at `30127b98c7ed233d1edf9d04d04e9aa573313aef`; exact-head Java CI #50490106538 and main CI #50490418637 passed. |
| #53 | Kafka DLT reliability, bounded retries and controlled replay | `feature/kafka-dlt-reliability-clean-rebase-2026-12-19` | Merged | Merged at `62f1985c6a0cf597affd8ff96fa965ef4924b0d4`; exact-head Java CI #50490666206 and merge-triggered main CI #50490940464 passed. |
| #54 | Repository guide, contributor instructions and deployment configuration lesson | `docs/repository-guide-agent-instructions-deployment-operations-2026-12-19` | Merged | Merged at `b315787d94bfc4ab272e4e64075bb3b9a24ffd24`; exact-head Java CI #50491179658 passed. Merge-triggered main CI #50491332729 passed. |
| #55 | Java 17 Collections Framework internals and concurrent reference index lab | `learning/java-collections-clean-rebase-2026-12-19` | Merged | Merged at `1d9b9be7d04068265e0ae2059b664c2b26b4aef0`; exact-head Java CI #50491440772 passed. Merge-triggered main CI #50491611432 passed. |
| #56 | Leadership Lesson 05 — Stakeholder communication and influence (first rebase) | `learning/leadership-stakeholder-influence-clean-rebase-2026-12-19` | Closed — superseded by PR #59 | Exact-head CI #50491491499 passed, but branch became one commit behind main after PR #55 merged. Content rebased into PR #59. |
| #57 | Consolidated interview transcript master and senior model answers | `docs/interview-transcripts-master-final-rebase-2026-12-19` | Merged | Merged at `f952958ccf9ecb730839420148ed2b14649996b8`; exact-head Java CI #50491761646 passed. Merge-triggered main CI #50491945266 passed. |
| #58 | Leadership Lesson 05 — Stakeholder communication and influence (interview-master rebase) | `learning/leadership-stakeholder-influence-final-rebase-2026-12-19` | Closed — superseded by PR #59 | Rebased after PR #57 merged; final current-main version and tracker reconciliation are in PR #59. |
| #59 | Leadership Lesson 05 — Stakeholder communication and influence (final rebase) | `learning/leadership-stakeholder-influence-after-interview-rebase-2026-12-19` | Merged | Merged at `3a1fe470d9eb263a2c533c41de08488f0bd6271a`; exact-head Java CI #50492175647 passed. Merge-triggered main CI #50492365054 is queued. |
| #60 | BFS Lesson 09 — Outbox, Inbox and Reconciliation Developer/Lead answers | `docs/bfs-outbox-inbox-interview-answers-2026-12-19` | Merged | Merged at `55e4647b2e2fc247926cacab052703234a80a89f`; exact-head Java CI #50492473734 passed. Merge-triggered main CI #50492616963 is pending. |
| #61 | Leadership Lesson 06 — Conflict resolution and production incident leadership | `learning/leadership-conflict-incident-final-rebase-2026-12-19` | Merged | Merge commit `0d51cb26bb6b7d921c8e3e04cf996cf0dbd0f01a`; exact-head CI #50492688526 and merge-triggered main CI #50493089947 passed at that time. |

PR #29 — [salvaged authenticated internal transfer REST API](https://github.com/nktmane8/enterprise-banking-platform/pull/29) — merged at `907f30691b9e0e39484520d66525e5afb750230f`; exact-head Java CI run [#50470384224](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50470384224) passed. JWT resource-server controls have since been added; public deployment remains blocked pending a real trusted issuer/JWKS, production policy and abuse-control validation.

Additional branches reported on 2026-12-19:
- Java OOP Topic 1.1: `lane-a-java-1-1-oop` — source branch preserved; lesson integrated via PR #33 without importing its duplicate tracker.
- Interview answer audit: `docs/interview-answer-audit` — pushed, no PR; 111 Q&A pairs reported; review exact branch diff before integration.
- Ledger chart-of-accounts persistence: `feature/ledger/account-chart-persistence-2026-12-19` — pushed, no PR; 23 focused tests passed, PostgreSQL/Testcontainers pending; migration numbering must be reconciled with merged webhook migrations.
- Java 17 configuration lesson: reported present on main; no outstanding branch change to merge.

## Interview transcript master — 2026-12-19

- The earlier session-based transcript archive was superseded by PR #67 and replaced with a general-purpose, topic-wise interview reference.
- General/behavioural questions provide answer structures (for example, Present → Past → Strengths → Evidence → Future for “Tell me about yourself”).
- Project questions provide preparation checklists and probing prompts, not candidate-specific project narratives.
- Technical questions retain complete model answers grouped by topic.
- The current reference excludes candidate biographies, employer/client names and chronological interview-session transcripts.


## Execution rules

- One topic = one AI agent = one dedicated branch = explicitly owned files.
- Core implementation topics run sequentially in the order above. Documentation, test planning, interview preparation and DSA may run in parallel only when their dependencies are satisfied.
- Maximum four parallel lanes. Never edit another agent's active branch or owned files.
- Before assigning work, verify the current `main`, open PRs, exact-head CI, and this tracker. Read only `README.md`, this file, and files owned by the lane.
- Test-first: add unit tests before implementation; add integration tests for persistence, messaging and external boundaries.
- Banking invariants: append-only ledger, balanced postings per currency, idempotent commands/consumers, concurrency safety, explicit unknown timeout outcomes and compensating entries.
- Use synthetic data only. Never commit secrets, credentials, tokens, card PIN/CVV or customer PII.
- Every lane reports: Done / Files / Tests / Blocked / Next. Update this tracker when work is merged, not merely when a branch is pushed.

## Current learning priorities

1. Java Core lessons through Stream API and Collectors (order 8) are merged through PRs #41, #55, #69, #82 and #84. Learner practice remains; Optional/null-safety is next.
2. Interview preparation is now a reusable topic-wise guide through PR #67: general/behavioural frameworks, project-discussion guidance, and technical model answers. The old session-based archive was replaced.
3. Leadership Lessons 02–06 are merged through PRs #38, #44, #48, #59 and #61; learner practice remains.
4. Outbox dispatch and Kafka DLT reliability are merged through PRs #51 and #53. Consumer activation remains disabled until a concrete BankingEventHandler is supplied; automatic DLT replay is not implemented.
5. Transactional ledger posting is merged through PR #52. Reconciliation service unit coverage is added in PR #86; both Java 17/21 unit gates passed in run [#50646275953](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646275953). Container-backed verification is pending. End-to-end transfer overspending protection, balance projections and reconciliation correctness remain separate work.
6. Repository guide, contributor instructions and deployment-configuration learning are merged through PR #54. BFS Lesson 09 interview answers are complete through PR #60.
7. Keep the learning-only boundary: synthetic data, local/disposable test infrastructure, no production deployments or live financial integrations.

## Learning-only scope update — 2026-12-19

- Repository purpose is explicitly educational. Do not deploy this project or connect it to production banking systems.
- The only workflow currently present under .github/workflows is Java CI; no deployment workflow is configured in the repository.
- PR #32 merged the learning-only policy, separate Java 17 lab Maven module and equality/hashCode/immutability exercise. Exact-head CI #50472002585 and main CI #50477571777 passed.
- PR #33 merged the OOP Topic 1.1 lesson and executable composition/polymorphism lab. Exact-head CI #50477755251 and main CI #50478626330 passed.
- PR #34 merged Strings/String Pool/Unicode and its test-first Java lab; main CI #50478997956 passed.
- PR #35 was closed after its CI failure; rebased PR #40 passed exact-head CI but became stale when main advanced; replacement PR #41 is now based on current main and awaits its own exact-head CI.
- PR #39 merged the servlet-only security context fix; exact-head CI #50483019593 and main CI #50483281603 passed.
- Java OOP source branch `lane-a-java-1-1-oop` remains untouched; its lesson was copied through a dedicated integration branch.

## Additional work reported on 2026-12-19

| Workstream | Branch | Status | Evidence / next action |
|---|---|---|---|
| Java 17 configuration fundamentals | `docs/java-configuration-fundamentals` | Present on main | Lesson verified on main; reported uncommitted ledger changes in original worktree are not part of this branch. |
| Java OOP Topic 1.1 | `lane-a-java-1-1-oop` | Integrated via PR #33 | Source branch and duplicate tracker remain untouched. |
| Interview answer audit | `docs/interview-answer-audit` | Pushed; no PR | 111 Q&A pairs across 15 sections; PR #23 is merged, while six Lesson 09 answers still need follow-up integration and review. |
| Ledger chart-of-accounts persistence | `feature/ledger/account-chart-persistence-2026-12-19` | Pushed; no PR | 23 focused Java 17 tests passed; migration numbering conflicts with webhook migration 006; rename to 007 and run PostgreSQL/Testcontainers before PR. |


## Java learning review — 2026-12-19

- PR #32: learning-only policy and isolated Java 17 labs merged; exact-head CI #50472002585 and main CI #50477571777 passed.
- PR #33: OOP fundamentals and executable composition lab merged at `d2d38da500304bf48aa6e53906b9eb2d8b06ef9c`; exact-head CI #50477755251 and main CI #50478626330 passed.
- PR #34: Java Strings/String Pool/Unicode lesson and tests-first implementation merged as `df0c2b350a12f109f60365b73bf16e5cc58c4f42`; main CI #50478997956 passed.
- PR #35: initial exceptions/error-design branch was closed after CI #50479788108 failed; the rebased replacement PR #40 is open and exact-head CI #50483513594 passed.
- PR #39: servlet-only security context fix merged at `585de0e3c1766c6a7b4d9f30ad7e89e151e0d6ac`; exact-head CI #50483019593 passed.

## Owner review — 2026-12-19

- PR #29 merged at `907f30691b9e0e39484520d66525e5afb750230f` after updated exact-head CI run #50470384224 passed and owner review was recorded. It is a controlled integration slice, not public-deployment approval.
- PR #31 merged at `2e8b7fb65020f866a55c89d2142a063e1ac4d401` after exact-head CI run #50470991552 passed; transfer API error responses are now scoped and non-sensitive.
- PR #30 merged at `775e156b46e81bfba5f0b6078953adcbf45cfe0e` after exact-head CI run #50471442417 passed; money precision, inbox event identity, missing-account tests, reversal timestamp validation and documentation reconciliation are included.
- Review found monetary domain values could exceed PostgreSQL `NUMERIC(19,4)`; merged PR #30 adds a 15-integer-digit guard to transfer and ledger amounts with boundary tests.
- Public API deployment remains blocked pending configuration and validation of a real trusted issuer/JWKS, production audience/scope policy and deployment abuse controls. JWT resource-server code, issuer/audience checks and transfer scope enforcement are present on main.
- Outbox dispatch is not yet a verified running worker; the dispatch service has no discovered Spring bean/scheduler registration. Kafka malformed-message retry/DLQ policy also needs explicit implementation and tests.
- README startup instructions now state the PostgreSQL prerequisite. The application has no committed local PostgreSQL Compose environment yet.
- Redis, RabbitMQ, React, Kubernetes deployment, full identity-provider integration, performance testing and operational validation remain unverified/planned; do not describe the whole platform as production-ready.

## Engineering leadership and communication track — 2026-12-19

- Added a formal learning track to develop from technical credibility toward engineering leadership: Technical Skills → Personal Effectiveness → Communication → Leadership.
- Mandatory capabilities: confidence and ownership; speech clarity and structured explanations; voice impact and presentation presence; focus, prioritisation and stress management.
- Extended topics: active listening, concise executive updates, storytelling with evidence, stakeholder alignment, influencing without authority, mentoring, conflict resolution, delegation, decision-making and production incident leadership.
- The track uses practical engineering scenarios (architecture reviews, design disagreements, delivery risks, production incidents and stakeholder updates), one exercise at a time, with feedback and a stronger example response.
- Communication frameworks include PREP for concise opinions, BLUF for executive updates, SBAR for incident communication and STAR for behavioural evidence.
- Learning status: Learning — partial. Lessons 02–06 (confidence/focus, speech clarity, voice impact, stakeholder influence, and conflict/incident leadership) are authored and indexed; learner practice and Lesson 01 (code reviews, mentoring and delivery planning) remain pending. No application code or runtime capability is implied.


## Recovery audit — unfinished agent branches (2026-12-19)

| Workstream | Existing branch | Recovery status | Next action / blocker |
|---|---|---|---|
| Java Exceptions lesson | `learning/java-exceptions-error-design` and rebased PR branches | Merged through PR #41 | Complete; exact-head CI #50486209246 and main CI passed. |
| Interview model answers | `docs/interview-answer-audit`, `docs/bfs-banking-foundations-model-answers` | Merged through PR #43 | 17 Academy files updated; six Lesson 09 answers referenced by an older tracker remain unlocated. |
| Leadership communication | `docs/engineering-leadership-communication-2026-12-19` | Lesson 03 merged through PR #44 | Lessons 04–06 remain placeholders; continue sequentially. |
| Chart-of-accounts persistence | `feature/ledger/account-chart-persistence-2026-12-19` | Recovered in PR #45 | Original branch migration attempted to recreate an existing table. PR #45 evolves the current schema and adds PostgreSQL Testcontainers coverage; wait for exact-head CI. |
| Transactional ledger posting | `feature/ledger/transactional-posting` | Superseded / merged | Core append-only posting merged via PR #20; atomic orchestration via PR #21; deferred posting invariants and least-privilege runtime locks via PR #52. The old branch's migration 003 is obsolete against current schema. |
| Outbox dispatch runtime | `OutboxDispatchService`, `JdbcOutboxRepository` and opt-in scheduler | Merged — PR #51 | Dispatcher configuration, scheduled worker, fenced lease acknowledgements and tests merged. Broker delivery remains at-least-once; continue broker-backed runtime validation and operational monitoring separately. |
| Kafka DLQ handling | `KafkaMessagingConfiguration` and replay runbook | Merged — PR #53 | Bounded retry/DLT publishing and controlled replay guidance merged. Broker-backed end-to-end validation remains a separate runtime-readiness check. |
| Repository guide and agent instructions | `AGENTS.md`, `docs/REPOSITORY_LEARNING_GUIDE.md` | Merged — PR #54 | Canonical contributor guidance and repository learning guide are on main; older branches are superseded variants. |
| Deployment configuration guide | `learning-academy/deployment-operations/01-configuration-and-secrets.md` | Merged — PR #54 | Lesson and index are on main; the older branch content was verified byte-identical to main. |


## Earlier automation reconciliation — 2026-12-19 (historical snapshot before PRs #64–#70)

- At that historical checkpoint, `main` was `0d51cb26bb6b7d921c8e3e04cf996cf0dbd0f01a`; this is not the current main head.
- Verified PR [#61 — Leadership Lesson 06](https://github.com/nktmane8/enterprise-banking-platform/pull/61) is merged. Its merge is present in the latest main history.
- Verified PR #60 is merged; the prior status snapshot that labelled it in progress was stale.
- Historical main Java CI [run #50493089947](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50493089947) completed successfully for that checkpoint.
- GitHub open-PR search returned no open pull requests. Numerous pushed branches remain; branch presence alone is not evidence of active work or merge readiness. They must be inspected for unique, unmerged value before being selected.
- Current high-priority engineering work remains financial correctness: end-to-end atomic transfer/ledger orchestration and concurrent overspending protection. Existing transfer request/idempotency, lifecycle persistence, transactional ledger posting and outbox/inbox components are foundations, not proof that the complete transfer workflow is correct.
- BFS means Banking and Financial Services. The BFS foundations and customer onboarding lessons contain official reference links and caution that regulatory requirements require current-version and applicability verification. DSA remains separate.


## Interview preparation knowledge base — 2026-12-19

- Added the consolidated interview question bank and usage index in PR #64: `docs/interview-preparation/interview-master.md` and `docs/interview-preparation/README.md`.
- Content is documentation-only and separates transcript-derived questions, JD-based expected questions and general senior/lead/architect preparation additions.
- Seven interview transcripts from 26-Nov to 9-Dec-2026 remain unavailable; their questions are not fabricated.
- PR #64 merged at `90b689187ae6dad3f734943d3415f6c2661fa589`; its interview content was subsequently reorganized and sanitized by PR #67.


## Repository branch reconciliation — 2026-12-19

- Full branch inventory and per-branch dispositions: [BRANCH_AUDIT_2026-12-19.md](engineering/BRANCH_AUDIT_2026-12-19.md).
- Compared all 68 non-main remote branches against `main` at `f10892c5623571ac6b67f33fb68cf8de0456ab4d`; reviewed changed-file families and PR histories.
- Inventory at audit time: 69 remote branches total, 68 non-main; 55 merged PRs, 14 closed unmerged PRs, 0 open PRs.
- Recovered and merged unique work: PR #67 (topic-wise interview preparation; merge `490fd067c9d687a6ef833eb2af4d29b943de7b0c`), PR #68 (transfer concurrency tests and ADR-0010; merge `44e0beac8c173cd9e76f50b870b89c2575113cb6`), PR #69 (Java 17 Generics lab; merge `f10892c5623571ac6b67f33fb68cf8de0456ab4d`).
- PR #63 was closed as superseded by PR #68; the detached debit-policy classes were not merged. Its useful concurrency tests and ADR updates were rebased and merged. Original branch remains intact.
- Exact-head CI: PR #67 run [#50512391442](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512391442) passed; PR #68 run [#50512729752](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512729752) passed; PR #69 final head run [#50513045240](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513045240) passed. Main CI after PR #68 [#50512942847](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50512942847) passed. Main CI after PR #69 [#50513215016](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513215016) was pending at this reconciliation.
- No remote branch deletions were performed. The connected GitHub integration has no branch/ref DELETE operation; `update_ref` only moves a ref and is not deletion. Do not report main-only until branch deletion is performed and the remote inventory is rechecked.
- The audit snapshot contains 69 branches (68 non-main) before PR #70's audit branch was created. After creating `docs/branch-inventory-reconciliation-2026-12-19`, the remote inventory has 70 branches (69 non-main); the PR #70 branch is itself a cleanup candidate after merge.
- Safe cleanup candidates are merged PR heads and branches explicitly marked superseded/duplicate in the audit. Do not delete branches with unresolved unique work until it is reviewed and preserved.


## Post-audit verification — 2026-12-19

- PR [#70 — full branch inventory and tracker reconciliation](https://github.com/nktmane8/enterprise-banking-platform/pull/70) merged at `72b6149a63d9d43598a5ad2a09f84b5426fe107f`. Exact-head Java CI [#50513409065](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513409065) passed.
- Main CI after PR #70: [#50513563428](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50513563428); status was pending when this tracker update was prepared.
- Current remote inventory after creating the audit PR branch: 70 branches total (69 non-main), 56 merged PRs, 14 closed unmerged PRs and zero open PRs.
- The branch audit file is a point-in-time inventory of the 69 branches that existed before the audit branch was created. The additional branch `docs/branch-inventory-reconciliation-2026-12-19` at head `26c93a933105b898550d4e4ff48be2ede4b08af7` was merged by PR #70 and is also a cleanup candidate.
- No branches were deleted. The connected GitHub integration has no branch/ref DELETE operation. The original PR #63 branch remains preserved because its detached debit-policy classes were not accepted into main; the useful concurrency tests and ADR changes were preserved through PR #68.
- The target of `main` as the only permanent remote branch is therefore **not yet achieved**. Delete safe branches only after branch-delete capability is available; preserve the PR #63 branch until its remaining unique classes are either integrated or explicitly rejected for disposal.


## Technical interview answer quality — 2026-12-19

- Established [Technical Answer Quality Standard](TECHNICAL_ANSWER_FRAMEWORK.md) as internal author/reviewer guidance covering precise concepts, internal mechanisms, practical examples, correctness and performance, alternatives, and relevant production operations.
- Updated contributor instructions, study workflow, interview knowledge-base indexes and all 12 topic-wise interview guides.
- Interview answers must read naturally and address the needs of the question. Do not name, recite or expose the editorial standard or a fixed answer formula in user-facing answers.
- The guidance applies across Java, JVM, Spring, persistence, distributed systems, messaging, caching, security, DevOps/cloud, system design, coding and DSA.
- Expanded all 12 Academy technical topic guides in branch `docs/interview-java-core-answer-expansion-2026-12-19`: Java Core/OOP; Collections; Concurrency/JMM; Streams; Spring; JPA/Hibernate/SQL; Microservices/Distributed Systems; Kafka/Messaging; Security; DevOps/Cloud; System Design; Coding/DSA.
- The guides now contain detailed mechanisms, Java examples or design flows, correctness constraints, edge cases, complexity where relevant, alternatives/trade-offs, production operations and senior-level follow-ups.
- Updated the Academy index to describe topic coverage and keep author/reviewer guidance internal. Technical answers should read naturally; do not expose a fixed formula.
- Added `docs/interview-preparation/transcript-derived-model-answers.md`, a topic-organized answer companion covering every numbered transcript-derived question 1–101. It references the expanded Academy guides for deeper technical explanations and avoids inventing missing transcript questions or candidate-specific experience.
- The consolidated master contains 50 Senior/Lead/Architect appendix answers (Questions 102–151) and 36 coding tasks (Tasks 1–36). Their systematic audit is recorded in docs/interview-preparation/master-bank-audit-2026-12-20.md.

## Interview frequency and scenario coverage — 2026-12-20

- Added interview-preparation/interview-frequency-and-scenarios.md with qualitative Very frequently asked / Frequently asked / Role-depth dependent priorities across all 12 technical topics.
- Added two production-style scenario prompts with model-answer guidance for every main topic: Java Core/OOP, Collections, Concurrency/JVM, Streams, Spring, JPA/SQL, Microservices, Kafka/Messaging, Security, DevOps/Cloud, System Design, and Coding/DSA.
- Added individual qualitative preparation-priority labels to all 50 senior-level gap-analysis questions (102–151); they are expected interview prompts, not verbatim transcript questions.
- Frequency labels are qualitative preparation guidance, not statistical probabilities. Transcript-backed references are distinguished from general industry patterns; unavailable historical transcripts are not used to infer frequency.
- PR #74 merged transcript-derived model answers for Questions 1–101 at merge commit 191c50edafbcda3b61ca8ed5bca97af3adbb3886; exact-head PR CI run #50523687848 passed.
- PR #75 merged the frequency-priority and scenario guide at merge commit 38eceea0ba047dd2a72a30b17864920270c4f3cb; exact-head PR CI run #50524208695 passed and main push CI run #50524398220 passed.
- Completed the systematic audit of all 50 master appendix answers (Questions 102–151) and all 36 coding tasks (Tasks 1–36). Corrections, topic-guide reconciliation, limitations and validation evidence are recorded in docs/interview-preparation/master-bank-audit-2026-12-20.md.
- The frequency/scenario guide is cross-linked from both the consolidated master index and the Academy interview-preparation index.


## Master interview bank audit — 2026-12-20

- Audited all 50 Senior/Lead/Architect model answers (Questions 102–151) against the 12 Academy technical topic guides.
- Reviewed all 36 coding tasks (Tasks 1–36) for correctness, overflow, null handling, complexity, edge cases and production suitability.
- Corrected weighted-selection and token-bucket validation, transaction-aware cache invalidation, deadlock lock-order guidance, outbox row validation, event-version gap handling, Unicode code-point processing, integer overflow, LRU capacity validation, monetary precision, and deterministic top-K tie behavior.
- Added docs/interview-preparation/master-bank-audit-2026-12-20.md with question-range coverage, task-by-task audit summary, cross-guide alignment and validation limitations.
- Linked the frequency/scenario guide from the Academy index and the master question index; reconciled the Academy Coding/DSA guide's Unicode reversal and top-K tie-order examples with the master bank.
- Added the master-bank audit report to the interview-preparation index.
- A standalone Java 17 harness compiled with javac --release 17 and passed targeted tests for the corrected algorithm examples. Framework-dependent snippets remain illustrative and are not represented as a single independently compiled application.
- Audit branch: `docs/audit-senior-answers-coding-2026-12-20`; PR #76 merged at `476db4fb11032f009684f64d61bfe155a9ed2efb`. Exact-head CI #50525191817 and post-merge main CI #50526164547 both passed.


## Concept-to-code workbook and scenario follow-ups — 2026-12-20

- Added [Developer Story Workbook](../learning-academy/DEVELOPER_STORY_WORKBOOK.md), a Jira-style learning backlog spanning Java/JVM, Collections, Concurrency, Streams, Spring, SQL, Microservices, Messaging, Redis, Security, Testing, Observability, Platform, Cloud, System Design, BFS, DSA, Frontend and AI.
- Each epic includes feature/story scope, implementation tasks and subtasks, acceptance criteria and links to the corresponding Academy track. The workbook defines local clone/build/branch/test workflow, Definition of Ready/Done, progress evidence rules and a fully worked transfer-idempotency story.
- Added [Production Scenario Model Answers and Follow-ups](interview-preparation/production-scenario-model-answers-and-follow-ups.md): 24 scenario model answers and 48 answered follow-up questions across the 12 interview topics.
- Added docs/engineering/academy-repository-audit-2026-12-20.md to record inspected repository baseline, Academy coverage, Java 17/CI contract, gaps and validation boundaries.
- Updated repository, Academy, skills-matrix and interview-preparation indexes to expose the workbook, audit and model-answer resources.
- Current branch: `docs/concept-to-code-story-workbook-2026-12-20`. Documentation changes are authored; exact PR-head CI and post-merge main CI remain pending. No implementation or runtime validation is claimed for the planned stories in the workbook.


## Repository audit and DSA pattern/formula reference — 2026-12-20

- PR #77 merged at `48cb46bec95747bb17f111ca57a9cc6b02d47026`. Exact PR-head CI [#50527100558](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50527100558) passed on `be34054d09145746e493da94c2e47ac975866ce3`; both Java learning labs and simulated banking application checks succeeded.
- Post-merge main CI [#50585421623](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50585421623) completed successfully for merge commit `48cb46bec95747bb17f111ca57a9cc6b02d47026`.
- Recursive tree inventory at the PR #77 merge commit: 377 tracked files, 222 Markdown, 131 Java, 40 Java test-like files, 181 Academy Markdown files, 49 docs, 18 Java-learning-lab files and 125 banking-platform files.
- Added `learning-academy/dsa/README.md` and `coding-patterns-and-formula-reference.md`: pattern cues, prefix/difference-sum formulae, sliding windows, two pointers, binary search, stack/heap, intervals, BFS/DFS, topological sort, DSU, backtracking, DP, greedy, trie, bit manipulation and safe numeric formulae.
- Mapped coding tasks 1–36 to the underlying DSA pattern, algorithmic invariant, formula or application concept. Added expected/general model answers with What/How/Used/Correctness & Complexity/Trade-offs/Production sections.
- Kept expected questions separate from transcript-derived questions. Qualitative priority labels are revision guidance, not measured probabilities.
- Cross-linked the DSA reference from the root README, Academy index, coding topic guide and interview index. Updated the skills matrix to keep DSA at Learning — partial; no executable DSA lab or test status was inferred from documentation.
- Repository audit report: `docs/engineering/academy-repository-audit-2026-12-20.md`. It records inventory, navigation/traceability checks, Java 17/21 compatibility boundaries and explicit unverified work.
- PR #78 merged at `0ac4b6ff34068e3d4a16d1869fc80f672ebdf988`; exact-head Java 17/21 CI [#50586038111](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586038111) and post-merge main CI [#50586177659](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586177659) passed.
- **Completed:** PR #77 exact-head CI; PR #77 merge; repository inventory; DSA reference authoring and index cross-links.
- **Completed:** PR #78 exact-head CI on both Java 17 and 21; PR #78 merge.
- **Completed:** PR #78 post-merge main CI.
- **Completed:** [PR #79](https://github.com/nktmane8/enterprise-banking-platform/pull/79) merged at `96d5f13c8dd61f6eb1592f85d89b83d923adc0ab`; exact-head CI [#50586463481](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586463481) and post-merge main CI [#50586605562](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586605562) passed on Java 17 and Java 21.
- **Unverified:** line-by-line review of all 131 Java files and 40 test files; external broker/database/cache/cloud runtime integration; complete security assurance.
- **Failed:** no new failure recorded in this workstream. Missing evidence is not a pass.


## Senior interview answer framework update — 2026-12-20

- Replaced the flexible six-dimension editorial guidance with a mandatory seven-section structure for substantial technical interview answers: Concept and Production Context; Internal Working and Execution Flow; Production-Grade Java Implementation; Failure Scenarios, Correctness, Complexity and Edge Cases; Trade-offs, Alternatives and Best Practices; Production Operations, Monitoring, Security and Scalability; Senior-Level Interview Follow-up Questions with Detailed Answers.
- Added a reusable answer template at `docs/interview-preparation/SENIOR_INTERVIEW_ANSWER_TEMPLATE.md`.
- Updated `AGENTS.md`, the Academy study workflow, both interview-preparation indexes, the coding/DSA guide and expected high-yield answer guidance to enforce the same standard.
- Updated expected/general model-answer dimension labels to remove the simplified What/How/Used framing. Transcript-derived questions remain a separate evidence category.
- Coding/DSA answers additionally require problem-solving intuition, DSA pattern, formula/mathematical reasoning, algorithm invariant, dry run, optimized Java 17 solution, complexity, edge/overflow handling and alternatives.
- The repository remains Java 17 source/release compatible; Java 21-only APIs must be labelled separately.
- Merged through [PR #81](https://github.com/nktmane8/enterprise-banking-platform/pull/81) at `983263bb0cf2fbe330a7fc8641a23f8e1d369645`. Exact-head Java 17/21 CI [#50603173908](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50603173908) and post-merge main CI [#50612933348](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50612933348) passed. Legacy answer expansion and answer-level source verification remain tracked follow-ups; the merged standard does not imply every legacy answer has been individually audited.


## General-public question bank and natural answer style — 2026-12-20

- Added `docs/interview-preparation/PUBLIC_RESEARCH_SOURCES.md` with public primary-source links, source hierarchy, question curation workflow, evidence labels and privacy rules.
- General-public questions and model answers must not be generated, selected, ranked, rewritten or validated using the repository owner's resume, employment history, personal profile, private interview transcripts, private project details or prior conversations.
- Kept user-supplied Interview Master and transcript-derived answer archive isolated from the general-public question bank. The archive must not be used as question-generation evidence and must be reviewed/sanitized before any public release.
- Changed the answer standard and authoring aid so the seven dimensions are internal quality controls only. Finished model answers must be coherent natural prose, without seven visible headings, numbered sections or a printed framework.
- Converted the 24 expected/general model-answer bodies from labelled dimension bullets into connected prose. Priority labels are qualitative learning priorities, not measured interview frequencies.
- Updated public interview indexes, Academy instructions, root README and scenario-priority guidance.
- Public-source baseline includes Oracle Java SE 17 specifications/API, Spring Framework and Boot documentation, Apache Kafka documentation, PostgreSQL documentation, Redis, OWASP Cheat Sheets, OpenTelemetry, AWS Well-Architected and Kubernetes documentation. Individual answer-level source verification remains a follow-up quality gate; the source register does not claim every legacy answer is already fully audited.
- Merged with PR #81. Exact-head and post-merge Java 17/21 CI passed; the archive remains separate from the public question bank and must be sanitized before any public release.

## Java 17 lambdas and functional interfaces — 2026-12-20

- Added [Lesson 11 — Lambdas and Functional Interfaces](../learning-academy/java/lesson-11-lambdas-functional-interfaces.md) as the next sequential Core Java topic after generics.
- The lesson explains the motivation for passing behaviour as a value, functional-interface contracts, target typing, standard `java.util.function` interfaces, lambda syntax, method-reference forms, composition, effectively-final capture, checked-exception boundaries, side effects and the Java 17 `invokedynamic` implementation model.
- Added an isolated synthetic transfer-policy lab: `TransferCommand`, `TransferDecision` and `TransferBatchProcessor`, with JUnit 5 tests for order preservation, predicate composition, immutable results, null/invalid input, mapper contract violations and exception propagation.
- Updated the Java track sequence and Academy lesson index. No Spring Boot application or banking-platform runtime code was changed.
- Merged through [PR #82](https://github.com/nktmane8/enterprise-banking-platform/pull/82) at `25eeb95a7499ff2586b4cc356db17864a94c32c4`. Exact-head Java 17/21 CI [#50613147633](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50613147633) and post-merge main CI [#50614845429](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50614845429) passed. Learner practice and exercise completion remain pending.
- Scope boundary: the lab is an in-memory learning example, not payment authorization, persistence, balance reservation or a production transfer workflow.


## Current unfinished-work reconciliation — 2026-12-20

- Full inventory and prioritized unfinished-work register: [Unfinished Work and Branch Reconciliation](engineering/UNFINISHED_WORK_RECONCILIATION_2026-12-20.md).
- Verified main: `25eeb95a7499ff2586b4cc356db17864a94c32c4`. PR #82 post-merge CI run [#50614845429](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50614845429) passed both Java 17 and Java 21 jobs.
- Baseline inventory before creating this reconciliation branch: 82 branches total (81 non-main), 82 closed pull requests (68 merged, 14 closed without merge), zero open pull requests and zero open issues. The 509-entry recursive Git tree is not a line-by-line quality audit. The reconciliation branch was merged as PR #83; its branch ref remains present because branch deletion is unavailable.
- The 14 closed/unmerged PRs are superseded or intentionally rejected variants: #25→#29; #26 stale tracker snapshot; #35/#40→#41; #37→#39; #42→#43; #46/#47/#50→#51; #49→#52; #56/#58→#59; #63→#68 for concurrency tests/ADR only (detached debit-policy classes intentionally not merged); #65→#66/#68. No closed PR is still open work merely because its branch remains.
- At baseline, the 40 non-main branches without a merged PR were legacy/no-PR or superseded branches already dispositioned in [the branch audit](engineering/BRANCH_AUDIT_2026-12-19.md). The 13 later branches associated with PRs #70–#82 all have merged PRs. No unique unreviewed implementation was identified in the recorded branch dispositions.
- Remote branch deletion was not performed: the available GitHub integration does not expose a branch/ref DELETE operation. Branches remain preserved; do not claim a main-only remote.
- Java Core: Generics (track order 6) is merged through PR #69; Lambdas (order 7) is merged through PR #82. Their authored lessons/labs are present and Java 17/21 CI has passed. Learner practice is separate from repository implementation. Stream API and Collectors (order 8) is the next Core Java lesson; it is not started by this reconciliation.
- Engineering Leadership: lessons 02–06 are authored; learner practice and advanced Lesson 01 remain pending.
- DSA remains Learning — partial: pattern/formula reference and BFS/DFS lessons exist, but progressive executable Java 17 solutions and tests are pending.
- High-priority application gaps remain: verify end-to-end transfer/ledger financial invariants and balance projection/reconciliation; run disposable PostgreSQL and broker-backed Kafka integration suites; validate trusted issuer/JWKS and authorization policy; perform threat modelling and security testing. Outbox dispatcher and Kafka DLT code are merged, but broker-backed runtime behaviour is not proven by Java-only CI.
- Redis, RabbitMQ, React UI, Kubernetes deployment simulations, performance/load testing and broader cloud/on-prem operational validation remain planned or unverified. The 106 intentionally unstarted curriculum placeholders remain planned; they are not half-completed work.
- Repository-wide line-by-line review of all 131 application Java files and 40 test-like Java files remains unverified. CI success is not a substitute for that review.
- Interview quality follow-ups: verify legacy answers against primary sources individually; keep transcript-derived content separate and sanitize the private transcript archive before any public release. Seven historical interview transcripts were previously reported unavailable and must not be fabricated.


## Java 17 Stream API and Collectors — 2026-12-20

- Started Core Java curriculum order 8 from verified main `6dbc44540b5653e1071621fa6d4e4a5a1f097f47`, after Generics (PR #69) and Lambdas (PR #82) were confirmed merged and tested.
- Added [Lesson 12 — Stream API and Collectors](../learning-academy/java/lesson-12-stream-api-collectors.md) with step-by-step learning, pipeline/laziness, intermediate and terminal operations, map/flatMap, reduce versus collect, downstream collectors, custom Collector contract, parallel-stream trade-offs, complexity, correctness, exercises and senior interview follow-ups.
- Added an isolated synthetic transaction analytics lab with immutable transaction records, exact BigDecimal aggregation, grouping/partitioning, deterministic top-N and a custom non-concurrent collector.
- Added JUnit 5 coverage for aggregation correctness, empty/null/invalid input, immutability, deterministic ordering and sequential-versus-parallel collector equivalence.
- Merged through [PR #84](https://github.com/nktmane8/enterprise-banking-platform/pull/84) at `89ac56aac73b605d028bd616323eb829147ff172`. Exact-head Java 17/21 CI [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464) passed both jobs. Post-merge main CI [#50636559093](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636559093) was queued at this reconciliation and remains pending.
- Scope boundary: in-memory analytics only; no financial authorization, persistence, external I/O or production workload claims.


## Post-merge reconciliation — Java Stream API and Collectors

- PR #84 is merged at `89ac56aac73b605d028bd616323eb829147ff172`.
- Exact PR-head run [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464) completed successfully. Both `Compile and run unit tests (Java 17)` and `(Java 21)` jobs, including the isolated Java learning labs and simulated banking application checks, passed.
- Post-merge main run [#50636559093](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636559093) was queued when this entry was written; do not mark post-merge validation complete until it finishes successfully.
- Java lesson order 8 is implemented and exact-head tested. Learner practice is still separate from repository completion. Optional/null-safety is the next sequential Core Java topic.


## Reconciliation service unit coverage — 2026-12-20

- Selected after inspecting the current main branch, reconciliation SQL/service, schema migrations and existing PostgreSQL tests. Existing integration coverage verifies a matching projection and a recorded projection drift without silently changing the bank-account balance; no isolated `ReconciliationService` unit test existed.
- Added `ReconciliationServiceTest` with four cases: matching projection completes with zero exceptions; positive and negative discrepancies persist exact `BigDecimal` differences; a failed RUNNING-to-COMPLETED update is rejected; and a difference-query failure does not complete the run.
- PR [#86 — reconciliation unit coverage and gated execution](https://github.com/nktmane8/enterprise-banking-platform/pull/86), branch `test/reconciliation-unit-coverage-2026-12-20`.
- CI [run #50646275953](https://github.com/actions/runs/50646275953): the Java 17 and Java 21 unit-test gates both passed. Each banking unit suite reported 166 tests with zero failures/errors; the new `ReconciliationServiceTest` reported 4 passing tests. The unit-test jobs exclude container-backed `Postgres*Test` and `*IntegrationTest` suites.
- CI now separates unit and full-verification jobs. The full banking verification matrix has `needs: unit-tests`, so PostgreSQL/Kafka container integration suites are scheduled only after both Java-version unit-test jobs succeed.
- The full banking verification stage in run [#50646275953](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50646275953) subsequently completed successfully on Java 17 and Java 21, including the PostgreSQL/Kafka container-backed suites.
- Scope remains intentionally narrow: no reconciliation SQL, ledger posting, account balance or database schema behaviour was changed. This PR improves service contract coverage and test-stage ordering; it does not establish complete financial reconciliation or production readiness.


## P0 closeout and module recovery sequence — 2026-12-21

### PR and CI reconciliation

- PR #90 was closed as a duplicate after comparing its only changed file with PR #91. Both change `JwtDecoderValidationTest.java`; PR #91 is the accepted merged implementation and adds the equivalent configured-audience rejection test. PR #90 was not merged.
- PR #91 is merged. Its exact-head CI run [#50671610230](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50671610230) passed Java 17 and Java 21 unit gates and full banking verification.
 PL/pgSQL dollar delimiter. The assertions now compare parsed JSON and the function uses `$...$`.
- PR #93 commit `86ec62bc25050e8147330bf3a239bc800312a5c7` adds malformed-token rejection and JWKS signing-key rotation tests. Run [#50673176430](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50673176430) validates the preceding commit `6cdf8da`, not this final head; final-head Java 17/21 unit and full integration verification remains required.
- PR #93 is the active P0 recovery PR: [test PostgreSQL recovery, outbox/Kafka redelivery and HTTP authorization](https://github.com/nktmane8/enterprise-banking-platform/pull/93).
- First PR #93 run [#50672276184](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50672276184) failed both Java unit gates at test compilation. The cause was incorrect Java string escaping in the Kafka JSON assertion at line 244 of `PostgresMessagingReconciliationTest`; this was corrected in a later commit. Do not count that failed run as evidence of a passing test.
- PR #93 now additionally includes malformed JWT rejection and JWKS key-rotation coverage using a disposable local JWKS endpoint. Its new exact-head CI must pass both Java unit gates and full banking verification before merge.

### P0 test evidence matrix

| Requirement | Current evidence | Status |
|---|---|---|
| JWT issuer, audience, expiry and signature validation | PR #91 merged; exact-head run #50671610230 passed Java 17/21 and full banking verification | Done |
| Kafka DLT broker publication and retry behaviour | PR #92 merged; exact-head run #50671709471 passed Java 17/21 and full banking verification | Done |
| PostgreSQL lock-timeout rollback | Added Testcontainers test in PR #93; exact-head CI pending | In progress |
| Retry after uncertain client response without duplicate posting | Existing PostgreSQL same-key replay test is explicitly named as uncertain-commit retry in PR #93; exact-head CI pending. This simulates the client retry after an unknown response, not a network fault injected between commit and response | In progress |
| Reconciliation snapshot during concurrent posting | Added concurrent PostgreSQL integration test in PR #93; exact-head CI pending | In progress |
| PostgreSQL outbox to Kafka broker redelivery after acknowledgement loss | Added broker-backed redelivery test in PR #93; exact-head CI pending | In progress |
| HTTP transfer authorization filter chain | Added MockMvc tests for anonymous, read-only and transfer-write scope plus public health endpoint in PR #93; exact-head CI pending | In progress |
| Malformed JWT and JWKS key rotation | Added tests to PR #93 using a local test JWKS server; exact-head CI pending | In progress |

### Partially developed module recovery queue

This is a recovery plan, not a claim that the modules are complete. Start each module only after the P0 gate is green, with one small PR and exact Java 17/21 evidence at a time.

1. **Java / Spring** — audit the current lesson sequence and executable labs; finish the next sequential Java topic, then Spring Boot configuration, validation, MVC, transactions and security exercises. Keep lesson completion separate from application feature status.
2. **SQL / PostgreSQL** — recover schema/migration lessons, transaction isolation, row locks, deadlocks/timeouts, query plans and Testcontainers labs. Tie each lesson to a reproducible exercise.
3. **Kafka** — complete producer/consumer semantics, key ordering, retries, DLT, replay governance, consumer idempotency and broker-backed tests. No automatic replay or exactly-once claims.
4. **Security** — finish authentication and authorization lessons, JWT/JWKS rotation, scopes, malformed-token handling, tenant boundaries, audit/redaction and threat-model exercises. Keep real external IdP integration out of scope.
5. Reconcile each module against `docs/TECHNICAL_SKILLS_MATRIX.md`; do not mark planned placeholders as partially implemented without source evidence.

