# Project Progress Tracker

Last reconciled: 2026-12-24 (main at `be8ae279a8955abf62b151d7f70e787983226228`; PR #115 Java records/sealed lesson merged; post-merge main CI #51619607475 passed all five jobs; QA-001 remains blocked by P0-REPO-01; JVM runtime/memory lesson and lab in review PR)
Source of truth: this file on `main`. Legacy `docs/PROJECT_PROGRESS.md` and `docs/PROJECT_TRACKER.md` are historical snapshots; do not use them to infer current PR status. Update it in the same PR as meaningful project work.
Rule: a topic is eligible to start only when every dependency is marked **Done**. **Unverified** is not Done.

## Project baseline

| Item | Current value |
|---|---|
| Default branch | `main` |
| Verified main commit at latest reconciliation | `be8ae279a8955abf62b151d7f70e787983226228` |
| Java baseline | Java 17 |
| Backend baseline | Spring Boot / Maven |
| Test baseline | JUnit 5, Mockito; Testcontainers for integration tests |
| Main CI at recorded commit | Post-merge main CI [#51619607475](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/51619607475) passed all five jobs on `be8ae279a8955abf62b151d7f70e787983226228`. |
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


## Documentation improvement — project implementation guide

- **PR #94** adds [Project and Implementation Guide](PROJECT_IMPLEMENTATION_GUIDE.md) and links it from the root README.
- The guide documents the actual Java/Spring/Maven/PostgreSQL/Kafka/JWT/Testcontainers stack and explicitly separates implemented technologies from curriculum/roadmap topics such as Redis, RabbitMQ, JMS, React and Kubernetes.
- It includes the repository/package map, modular-monolith architecture, internal transfer request flow, transaction and idempotency boundary, ledger invariants, outbox/inbox delivery semantics, reconciliation, security, Liquibase, local build/test instructions and a newcomer reading path.
- Documentation is not a substitute for implementation evidence. PR #93's P0 recovery work remains subject to its own exact-head Java 17/21 and full banking verification; this documentation PR does not mark those checks complete.
- No runtime code, dependency or production integration was added.


## Current reconciliation — 2026-12-21

### Main branch and merged governance / Academy foundation

- Current main: `5db73caee119d154a42888d803f07dd9a2a89f8f`.
- [PR #96 — P0–P10 acceptance governance](https://github.com/nktmane8/enterprise-banking-platform/pull/96) merged at `9c4ee0c9883c4828e9c802f9a468031661238c1e`. Its exact-head Java CI run [#50675157097](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50675157097) passed both Java 17/21 unit gates and full banking verification.
- [PR #97 — connected Academy foundation](https://github.com/nktmane8/enterprise-banking-platform/pull/97) merged at `8305fc8d2e112e294cfcafdf2028a962ac83047f`. Its exact-head Java CI run [#50676484812](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50676484812) passed both Java 17/21 unit gates and full banking verification.
- Post-merge main CI [#50676962584](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50676962584) passed all four jobs: Java 17/21 unit gates and Java 17/21 full banking verification.

### Completed application P0 work

- [PR #95 — P0 recovery evidence](https://github.com/nktmane8/enterprise-banking-platform/pull/95), branch `test/p0-recovery-rebased-main-2026-12-21`, merged at `5db73caee119d154a42888d803f07dd9a2a89f8f` (tested head `38534a014e2c1cec36777870075633e496217a21`).
- Exact-head Java CI [#50678068189](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50678068189) passed all four jobs: Java 17/21 unit gates and Java 17/21 full verification. Each full-verification job reports 247 tests, zero failures and zero errors.
- Post-merge main CI [#50678353209](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50678353209) passed all four jobs. Both Java 17 and Java 21 full-verification jobs report 247 tests, zero failures and zero errors.
- Verified P0 regression coverage: lost HTTP response after committed transfer with safe idempotent retry; actual transfer during a PostgreSQL repeatable-read reconciliation snapshot; first-failure Kafka non-retryable DLT routing; PostgreSQL deadlock-victim rollback and same-key retry.
- [Issue #88](https://github.com/nktmane8/enterprise-banking-platform/issues/88) is closed as completed after exact-head and post-merge CI verification. This is P0 regression evidence for the learning-only application, not production banking certification.

### Academy Week 2 registry — PR #98 review

- [PR #98 — canonical lesson registry](https://github.com/nktmane8/enterprise-banking-platform/pull/98), branch `academy/week-2-canonical-lesson-registry-2026-12-21`.
- The registry implementation commit `8b295fe526e6ecf150ea165a1565198e9167e2ca` passed all four Java 17/21 unit and full-verification jobs in CI [#50677900835](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50677900835).
- Later commits on this PR are tracker-only updates. This reconciliation update records P0 merge and post-merge evidence; exact-head CI must pass before PR #98 merges.
- Registry inventory: 108 sequential curriculum files (5 authored but review-pending; 103 placeholders), 32 authored lesson anchors, one supporting reference, four explicit foundation gaps and 145 unique IDs. Prerequisite references resolve, no cycles were found, and local links resolve.
- Eight microservices curriculum lessons remain planned placeholders. The application is a modular monolith. Skills-matrix topic crosswalk, placeholder decomposition and source/test/ADR links remain future work.
- Lesson existence does not change learning, implementation, verification or operations status in `docs/TECHNICAL_SKILLS_MATRIX.md`.

### Parallel execution rule

Application P0 recovery and Academy authoring may proceed in parallel on isolated branches. Merge gates remain independent: application changes require exact-head tests and P0 evidence; Academy changes require registry consistency, source/version review, accurate implementation links and documentation CI. A green documentation build does not close application P0 work, and application CI does not establish learner mastery.


## Reconciliation accounting-invariant coverage — 2026-12-21

- PR [#86](https://github.com/nktmane8/enterprise-banking-platform/pull/86) is merged. It added four isolated reconciliation-service unit tests and separated Java 17/21 unit gates from full banking verification. Post-merge main CI [#50685185514](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50685185514) passed all four jobs.
- PR [#102](https://github.com/nktmane8/enterprise-banking-platform/pull/102) is merged by squash at `471c275997469d2728a6ad95b3ff6a3cd3bbb959`. Its exact-head CI [#50708751987](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50708751987) passed all four jobs: Java 17/21 unit gates and Java 17/21 full banking verification.
- It adds PostgreSQL integration coverage for currency isolation on a shared ledger subaccount and normal-balance calculation across ASSET, LIABILITY, EQUITY, INCOME and EXPENSE. Tests use synthetic journal entries and account rows only.
- No production SQL, ledger posting behaviour or schema changed. This test-only slice verifies selected reconciliation query invariants; it does not prove all ledger-account mappings, multi-tenant isolation, multi-ledger reconciliation or production operational readiness.
- Post-merge main CI [#50745801472](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50745801472) is still running at the time of this update; both unit-test gates passed and both full banking verification jobs are queued.


## Open PR reconciliation — 2026-12-21

- PR [#101 — five solution analysis documents](https://github.com/nktmane8/enterprise-banking-platform/pull/101) merged by squash at `7f2ad29c944344e1370a5d6a089267a2e37621f3`. Exact-head CI [#50681840105](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50681840105) passed Java 17/21 unit gates and full banking verification. The documents are design proposals only; no OIDC, authorization, replay, deployment, DR or certification control is implemented by that PR.
- PR [#102 — reconciliation currency and normal-balance invariants](https://github.com/nktmane8/enterprise-banking-platform/pull/102) merged at `471c275997469d2728a6ad95b3ff6a3cd3bbb959`; exact-head CI passed all four jobs. Post-merge CI status is recorded above.
- PR [#99 — governance and task claims](https://github.com/nktmane8/enterprise-banking-platform/pull/99) was based on the pre-PR-100 main commit and conflicts with the latest progress/agent-instruction changes. It is being replaced by a rebased equivalent PR; do not merge the stale branch or force-push it.


## Governance recovery and release — 2026-12-21

- Inspected the four original GOV-001 commits: `e720c75e` (recommendation order/task claims), `2505aff7` (Git/session workflow), `099aeed5` (mandatory claim instructions), and `c230edc0` (progress update).
- Original PR #99 was closed without merge. Its changes were reconstructed/rebased against current main in [PR #103](https://github.com/nktmane8/enterprise-banking-platform/pull/103), merged at `f6af92df7cae7194b9019f053bd6865c1e5c1ed9`. Exact-head Java CI [#50745980244](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50745980244) passed.
- [PR #104](https://github.com/nktmane8/enterprise-banking-platform/pull/104) added mandatory safe post-merge branch cleanup; merged at `2875643b3a2020c9097f37544c864344108b2dd5`. Exact-head Java CI [#50747575825](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50747575825) passed.
- Post-merge main CI [#50754627841](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50754627841) passed all four jobs: Java 17/21 unit gates and Java 17/21 full banking verification.
- GOV-001 is **Done / Released**. The original branch is superseded by merged PR #103; retain it until branch deletion is explicitly available and verified. No destructive ref operation was attempted.
- Next dependency-ready task: **ARCH-001 — evidence-based architecture and SOLID audit**. Scope is architecture inspection and findings first; no blind refactor or financial behavior change.


## ARCH-001 — architecture audit — 2026-12-21

- GOV-001 is complete: PR #103 merged at `f6af92df7cae7194b9019f053bd6865c1e5c1ed9`; PR #108 reconciled the stale claim and merged at `a93208871d49b8f0c28d1f03cf2b2b48839f53dc`.
- ARCH-001 started on branch `architecture/arch-001-audit-2026-12-21`, based on `a93208871d49b8f0c28d1f03cf2b2b48839f53dc`. Scope is a static architecture audit of the current modular-monolith transfer, ledger, messaging, reconciliation and security slices; no blind runtime refactor.
- Repository evidence inspected: root README, project implementation guide, Maven dependency set, source/test package tree, transfer orchestration, account snapshots/repository, journal aggregate/repository, reconciliation service, Kafka/outbox/inbox components, Liquibase migrations 001–008, architecture principles, ADRs and sequence diagrams.
- Initial finding: transfer orchestration uses concrete JDBC repositories and direct JdbcTemplate SQL for outbox persistence. The application use case therefore owns infrastructure details; a future narrow persistence port is recommended.
- High-priority financial boundary finding for BANK-001: transfer account snapshots expose the ledger-account ID but not its `ledger_id`; the transfer application validates currency and account status but does not prevalidate that both accounts belong to the same ledger. Migration 008 defers the same-ledger journal invariant to PostgreSQL, so cross-ledger transfer attempts are rejected at commit rather than with a stable domain/API error. The next safe slice is to expose ledger scope in the locked snapshot and reject unsupported cross-ledger transfers before projection/journal writes. Inter-ledger clearing remains out of scope.
- Other findings: application-layer boundaries are package conventions rather than compile-time rules; transfer success JSON is manually assembled in the orchestration service; reconciliation combines a repeatable-read use case with SQL; ADR IDs ADR-0009 and ADR-0014 are duplicated.
- Existing safeguards verified: locked account snapshots, conditional balance updates, customer-scoped idempotency, immutable journal lines, per-currency balance checks, PostgreSQL same-ledger and reversal constraints, and reconciliation without silent correction.
- Architecture audit status: **Done / Released** through PR #109; exact-head CI #50824162527 and post-merge main CI #50828073655 passed. The cross-ledger transfer guard is classified P1 in the audit and remains paused until the P0-only QA-001 gate passes.


## ARCH-001 — architecture audit — 2026-12-21

- Claim: **Done / Released**; owner ChatGPT; session `chat-session-2026-12-21-arch-001-01`; branch `architecture/arch-001-audit-2026-12-21`; merged by PR #109 at `d5a0147a2cd6a5537b0cb39558c85da33414613b`.
- Owned files: `docs/architecture/ARCHITECTURE_AUDIT_2026-12-21.md`, `docs/architecture/README.md`, `README.md`, `docs/RECOMMENDATION_ORDER.md`, `docs/progress.md`.
- Scoped static audit completed across the transfer/ledger/reconciliation path, Maven dependency set, Liquibase invariants, tests, ADRs and diagrams. Full repository line-by-line review remains out of scope.
- Key architectural findings: transfer application layer directly depends on JDBC adapters and JdbcTemplate; layer boundaries are not build-enforced; outbox payload JSON is manually assembled in orchestration; reconciliation combines SQL and use-case responsibilities; ADR-0009 and ADR-0014 identifiers collide.
- Selected financial correctness gap: locked transfer snapshots omit `ledger_id`, while migration 008 requires every journal's lines to belong to one ledger. The application does not prevalidate common ledger scope. Next task **BANK-001-FIN-001** will reject cross-ledger internal transfers before any posting side effects, using unit tests first and PostgreSQL verification only after unit gates pass.
- Audit implementation status: **Done / Released** as a scoped documentation-only audit. PR #109 exact-head CI #50824162527 and post-merge CI #50828073655 passed. No application tests were run specifically for the audit because no application code changed.


## P0 readiness audit and task reconciliation — 2026-12-21

- Latest inspected main: `d5a0147a2cd6a5537b0cb39558c85da33414613b`. Post-merge main CI [#50828073655](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50828073655) passed Java 17/21 unit gates and Java 17/21 full banking verification.
- The evidence-based acceptance matrix is [P0_READINESS_AUDIT_2026-12-21.md](P0_READINESS_AUDIT_2026-12-21.md). It distinguishes application P0 regression evidence from Academy/governance deliverables and from P1/P2 architecture follow-ups.
- GOV-001: Done / Released. ARCH-001: Done / Released as a scoped static architecture audit; PR #109 merged at `d5a0147a2cd6a5537b0cb39558c85da33414613b`; exact-head CI #50824162527 and post-merge CI #50828073655 passed. This does not mark its P1/P2 recommendations implemented.
- ACADEMY-001: In progress under [issue #110](https://github.com/nktmane8/enterprise-banking-platform/issues/110). PR #98 created the canonical registry, but the registry itself explicitly says the full skills-matrix crosswalk remains incomplete. Four foundation gaps, a banking lesson numbering collision, authored-but-review-pending material and incomplete source/test/ADR cross-links remain. See the P0 audit for acceptance criteria.
- QA-001 is Blocked pending ACADEMY-001. Its pre-P1 scope is clarified as a P0-only readiness gate; the full P0–P10 final acceptance is a later closeout and cannot be a prerequisite to starting P1.
- P1/P2 implementation remains paused until QA-001 passes. In particular, BANK-001-FIN-001 is a P1 follow-up, not the next task.
- Open PR #107 (interview transcript recovery) and issue #89 (P1 topic-wise interview answers) are not P0 dependencies.


## P0-DOC-01 — readiness audit and documentation closeout — 2026-12-21

- **Status:** Done / Released. PR [#111](https://github.com/nktmane8/enterprise-banking-platform/pull/111) merged at `16d2e83143d18900de097d7e17ba7843b7cf2de2`.
- Exact-head CI [#50831473290](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50831473290) passed all four jobs (Java 17/21 unit and full banking verification).
- Post-merge main CI [#50848600750](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50848600750) passed all four jobs on the merge commit.
- Issue #88 documentation-reconciliation acceptance item was checked after PR #111 merged; issue remains closed. This reconciles the historical issue record, not the separate ACADEMY-001 or QA-001 acceptance.
- The audit matrix is [P0_READINESS_AUDIT_2026-12-21.md](P0_READINESS_AUDIT_2026-12-21.md). P1/P2 architecture recommendations remain explicitly separate.

## ACADEMY-001 — complete skills-matrix reconciliation — 2026-12-21

- **Status:** Done / Released. PR [#112](https://github.com/nktmane8/enterprise-banking-platform/pull/112) merged at `ab6c3f82dc0348c68e772a31fd173314bad22694`; branch `academy/academy-001-crosswalk-2026-12-21-r2`.
- Added `learning-academy/SKILLS_MATRIX_CROSSWALK.csv` with 149 matrix rows, preserving Learning/Application/Operations status independently. Each row maps to one registry ID/path or an explicit gap.
- Expanded `learning-academy/LESSON_REGISTRY.md` with 20 additional explicit crosswalk gaps, prerequisite edges and a canonical alias for Spring AI (`CURR-SPRING-05` → `CURR-AI-02`).
- Added `learning-academy/REFERENCES_AND_VERSION_BASELINE.md`, `learning-academy/IMPLEMENTATION_EVIDENCE_MAP.md` and `learning-academy/curriculum/OVERPACKED_PLACEHOLDER_REVIEW.md`; refreshed `docs/P0_READINESS_AUDIT_2026-12-21.md` with PR #111 and issue #88 closeout evidence.
- Resolved the banking lesson display collision as 11A/11B while retaining stable IDs and legacy paths. Reconciled all 18 curriculum track README indexes plus Java, BFS, DSA, Spring, Messaging, Cloud/Platform, Leadership, Interview and Production Engineering indexes to the canonical crosswalk and source register.
- Added `scripts/academy/validate_academy_registry.py` and an Academy validation job in `.github/workflows/ci.yml`. Exact-head PR CI [#50853033690](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50853033690) passed all five jobs on head `f3bd99adcaa821c04a33f9b8a68e598e907a6a7a`. Post-merge main CI [#50853669018](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50853669018) passed all five jobs on merge commit `ab6c3f82dc0348c68e772a31fd173314bad22694`. Each full banking verification ran 249 tests with zero failures/errors/skips. Issue #110 was closed after post-merge verification.
- QA-001 was executed after ACADEMY-001 post-merge verification and is **Blocked** only by P0-REPO-01: GitHub main protection and required checks remain disabled. See [QA-001 P0 gate result](QA-001_P0_GATE_RESULT_2026-12-21.md). No P1/P2 work is authorized.


## P0-REPO-01 — main branch protection enforcement — 2026-12-21

- **Status:** Blocked; repository administrator action required. Issue [#113](https://github.com/nktmane8/enterprise-banking-platform/issues/113).
- Verified on main `ab6c3f82dc0348c68e772a31fd173314bad22694`: `main.protected=false`; branch protection `enabled=false`; required status checks are empty.
- Ruleset #29976079 (deletion/non-fast-forward protection) and ruleset #30099082 ("Never delete main", PR/status rules) both report `enforcement=disabled`.
- The connected GitHub interface can inspect rulesets but cannot change enforcement. A repository administrator must enable the controls in Settings → Rules → Rulesets.
- Required checks should include Academy registry/crosswalk validation and Java 17/21 unit plus Java 17/21 full banking verification. Verify API state after enabling; do not mark this item Done from UI intent alone.
- QA-001 remains Blocked on both P0-REPO-01 and ACADEMY-001. No P1/P2 implementation is authorized.


## QA-001 — P0-only gate execution — 2026-12-21

- **Result:** Blocked — executed; not a P0 sign-off. Full evidence: [QA-001_P0_GATE_RESULT_2026-12-21.md](QA-001_P0_GATE_RESULT_2026-12-21.md).
- Evaluated main: `ab6c3f82dc0348c68e772a31fd173314bad22694`; post-merge CI #50853669018 passed all five jobs. Both Java 17/21 full banking verification jobs ran 249 tests with zero failures, errors or skips.
- GOV-001, ARCH-001, P0-DOC-01, P0-APP-01 through P0-APP-06 and ACADEMY-001 are Done for their documented/tested scopes.
- P0-REPO-01 remains Blocked: main is unprotected, rulesets #29976079/#30099082 are disabled and required checks are empty. Repository admin action is tracked in issue [#113](https://github.com/nktmane8/enterprise-banking-platform/issues/113).
- P1 PR #107 and issue #89 remain open. No P1/P2 implementation was started or merged.


## Java 17 records and sealed types — 2026-12-24
- **Status:** Done / Merged. PR [#115](https://github.com/nktmane8/enterprise-banking-platform/pull/115) merged at `be8ae279a8955abf62b151d7f70e787983226228`. Exact-head CI [#51619185390](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/51619185390) passed all five jobs on `1edc183a2bd3c37db8d2c505c60f255b90a0f091`; post-merge main CI [#51619607475](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/51619607475) also passed all five jobs.
- Added a Java 17 lesson covering records, defensive copying, sealed interfaces, and final `instanceof` pattern matching. Pattern matching for `switch` remains explicitly out of scope because it was preview-only in Java 17.
- Added isolated JUnit 5 labs for a validated `PaymentInstruction` record and a sealed payment-outcome hierarchy with accepted, rejected and pending variants.
- Updated the Java track index, canonical lesson registry and row 1 of the 149-row crosswalk. The broader Java 17/SOLID matrix item remains a gap until the remaining coverage is authored and reviewed.
- Branch base: `c5b75fbc61cccbe2b558f8f2de5c1a0346ceefd3`. No changes were made directly to `main`.
\n\n## Java 17 JVM runtime and memory lesson — 2026-12-24\n- **Status:** Review PR in progress on `learning/java-jvm-runtime-memory-lab`; exact-head Java 17/21 and full banking CI pending.\n- Re-reviewed and expanded `lesson-03-jvm-runtime-memory.md`: JVM runtime areas, heap versus process/container memory, object reachability, class loading/linking/initialization, class-loader leaks, HotSpot JIT/escape-analysis boundaries, Java 17 GC context, failure classification and safe diagnostic commands.\n- Added isolated `RuntimeHeapSnapshot` and bounded `RetentionBuffer<T>` teaching examples plus five JUnit tests. Tests intentionally avoid nondeterministic `System.gc()` assertions and do not run destructive OOM experiments.\n- Updated the Java track, canonical registry, JVM crosswalk row and technical skills matrix. JFR/JMH profiling, GC tuning and learner practice remain pending.\n- Base commit: `be8ae279a8955abf62b151d7f70e787983226228`. `main` remains unchanged.\n