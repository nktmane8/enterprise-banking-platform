# P0–P10 Master Acceptance Standard

## Purpose and boundary

This standard turns the P0–P10 roadmap into an evidence-driven engineering process. It applies to features, bug fixes, refactors that change behaviour, security work, infrastructure exercises and claims that a phase is complete.

This repository is a learning-only simulated banking platform. P0–P10 completion means the documented learning scope has implementation and verification evidence; it does **not** mean the system is suitable for real customers, real funds, production deployment, regulatory use or live financial integrations. The Learning-Only Project Policy remains mandatory.

## Non-negotiable rule

**No item or phase is Done because code was written, a PR was opened, documentation was added, or a build happened to pass.** Done requires traceable acceptance criteria, implementation, appropriate tests, exact-commit CI evidence, review, documentation and explicit residual-risk disclosure.

Each work item must be represented in the master acceptance matrix below or in a linked detailed issue/matrix whose identifier is recorded here. Keep the matrix and canonical progress tracker aligned.

## P0–P10 coverage map

These are coverage domains, not a claim that the project has completed them. Refine the scope as the application evolves; do not silently remove a domain or mark it complete based on a neighbouring domain's evidence.

| Phase | Required coverage | Minimum acceptance evidence |
|---|---|---|
| P0 — Financial correctness and recovery | Atomic transaction boundaries, idempotency, uncertain outcomes, reconciliation, rollback, duplicate handling, recovery after partial failure | Tests demonstrate invariants under success, failure, retry and recovery; database-backed evidence for database guarantees |
| P1 — Core banking workflows | Customer/account lifecycle and the explicitly scoped banking use cases | End-to-end use-case tests, validation/error contracts, lifecycle and authorization checks |
| P2 — Ledger and accounting | Double-entry balance per currency, immutable posted entries, compensating reversals, chart-of-accounts integrity | Ledger invariant tests, persistence constraints, reversal and audit evidence |
| P3 — Concurrency and consistency | Lock ordering, competing debits, isolation, deadlocks, optimistic/pessimistic coordination and race conditions | Repeatable database concurrency tests; demonstrate no lost update, overdraft or duplicate posting within scope |
| P4 — Messaging and event processing | Transactional outbox/inbox, delivery semantics, deduplication, bounded retry, DLT and replay | Broker-backed tests for success, redelivery, ack loss, poison messages, retry exhaustion and replay safety |
| P5 — Security and privacy | Authentication, authorization, tenant/owner boundaries, token validation/rotation, webhook signatures, input validation, secrets and data minimization | Positive and negative security tests, malformed/expired/rotated credential cases, authorization matrix and synthetic-data checks |
| P6 — API and integration contracts | Versioning, validation, error mapping, compatibility, timeouts and external-adapter boundaries | Contract/API tests, compatibility review and failure/timeout behaviour tests |
| P7 — Performance and scalability | Query/index efficiency, resource use, throughput/latency assumptions, back-pressure and load behaviour | Reproducible benchmark/load profile, stated workload and thresholds, query plans or profiling evidence |
| P8 — Observability and operations | Structured logs, metrics, traces/correlation, health/readiness semantics, alerts and runbooks | Observable failure exercises, verified signals, actionable runbook and operational review |
| P9 — Resilience and deployment learning | Configuration, local container lifecycle, restart/recovery, backup/restore exercises, dependency outage and resource constraints | Disposable-environment exercises and recovery evidence; no production deployment or release automation |
| P10 — Governance and production-readiness concepts | Auditability, threat/risk review, compliance concepts, data governance, accessibility where applicable, documentation and final quality review | Traceable controls/evidence matrix and explicit learning limitations; never a production certification |

## Required acceptance record

For every work item, record:

| Field | Required content |
|---|---|
| ID and phase | Issue/PR/work-item ID and P0–P10 phase(s) |
| Outcome and scope | User/business outcome, included behaviour and exclusions |
| Dependencies | Prerequisite items and their current status |
| Acceptance criteria | Observable success, failure, boundary and edge-case outcomes |
| Invariants and risks | Financial, data, security, concurrency, privacy and operational risks as applicable |
| Implementation | Exact modules/files, schema/API/event changes and relevant ADR |
| Verification | Named tests, commands/profiles, test environment and manual checks if unavoidable |
| Evidence | Test/CI URLs, exact commit SHA, logs/reports and reviewer findings |
| Residuals | Known limitations, deferred work, severity, owner and follow-up ID |
| Decision | Status, reviewer/approval and date |

A criterion must be testable or inspectable. Replace vague statements such as “works correctly”, “secure” or “production ready” with measurable outcomes and explicit boundaries.

## Status definitions

- **Not started** — no implementation work has begun.
- **In progress** — work is actively being designed or implemented.
- **Blocked** — progress depends on a named prerequisite, decision or external condition.
- **Implemented — unverified** — code or learning material exists, but required verification is incomplete.
- **Verified** — required tests/evidence pass for the exact change, but review/documentation/phase gates may remain.
- **Done** — all applicable acceptance criteria, exact-head CI, review, documentation and residual-risk gates are satisfied.

Do not use “complete”, “finished”, “green” or “ready” as substitutes for these statuses. A skipped, cancelled, pending or missing test is not a pass. A test that cannot run in the available environment must be reported with the reason and remain an explicit gap.

## Mandatory workflow and merge gate

1. **Define:** select the highest-priority unblocked item; document scope, exclusions, dependencies, risk and acceptance criteria before coding.
2. **Design:** inspect current architecture and ownership; record material design decisions in an ADR; define schema, transaction, API/event and security boundaries where relevant.
3. **Implement:** use an isolated branch and small reviewable changes; preserve existing invariants and learning-only restrictions.
4. **Verify progressively:** focused unit tests first, then relevant database/broker integration tests, API/security tests, failure-path tests and regression tests. Add performance or UI/E2E checks when the changed scope requires them.
5. **Inspect:** review the full diff, migrations, test quality, error handling, logs, secrets, dependency changes and stale/dead code in the touched scope.
6. **Prove exact head:** run required CI on the final PR head SHA. If the branch changes after a successful run, wait for checks on the new SHA. Do not merge with required checks pending, skipped or failing.
7. **Review and document:** obtain review; update this matrix or linked record, docs/progress.md, relevant ADR/runbook/lesson and PR summary.
8. **Merge and reconcile:** merge only when the gate is satisfied; then verify the merge result and main-branch CI. Update the canonical tracker with the actual merge SHA and evidence.
9. **Close the loop:** list residual risks and follow-up IDs. Never hide an unimplemented acceptance criterion inside a generic “future improvement”.

### Test selection rule

Not every change needs every test category. The author must identify which categories apply and justify exclusions in the PR. At minimum, changed business logic needs unit tests; persistence/transaction/locking changes need real database integration coverage; messaging changes need broker-backed failure/delivery coverage; authentication/authorization changes need HTTP security tests; externally observable API changes need API/contract tests. Regression tests must cover the defect being fixed. Manual checks supplement rather than replace automation where automation is feasible.

### Financial and distributed-systems proof points

For relevant banking paths, acceptance must explicitly consider:
- balanced journal entries per currency and immutable posted entries;
- atomic commit/rollback across idempotency, account projection, transfer lifecycle, ledger and outbox;
- same-key/same-payload replay and same-key/different-payload conflict;
- uncertain commit/response loss and safe status resolution before retry;
- concurrent debits, stable lock ordering, deadlock/lock-timeout recovery and database constraints;
- duplicate, delayed, reordered and redelivered messages, poison-message handling and DLT replay;
- reconciliation detecting and explaining projection/ledger differences;
- authorization and ownership isolation, token validation and secret-free logs.

A test that only mocks a repository cannot prove a PostgreSQL locking or transaction guarantee. A unit test cannot prove Kafka broker delivery semantics. Name the actual boundary the test exercises.

## Master acceptance matrix

Use this table as the high-level phase register. Keep item-level records in linked issues or append rows beneath it. Update status only when the evidence meets the definitions above.

| Phase | Current status | Scope owner / linked work | Acceptance evidence | Open risks / blockers |
|---|---|---|---|---|
| P0 | **In progress — application regression evidence verified; Academy and P0-only QA gate outstanding** | [P0 readiness audit](P0_READINESS_AUDIT_2026-12-21.md), [docs/progress.md](progress.md), issue #88 | Application P0 tests/CI verified; ACADEMY-001 matrix-to-registry reconciliation and QA-001 P0-only sign-off remain | No P1/P2 implementation until QA-001 passes or an explicit exception is approved |
| P1 | Not started / unverified | To be assigned from canonical tracker | Workflow acceptance matrix and end-to-end evidence | Scope must be explicitly defined |
| P2 | Not started / unverified | To be assigned from canonical tracker | Ledger invariant and persistence evidence | Verify all posting and reversal paths |
| P3 | Not started / unverified | To be assigned from canonical tracker | Database concurrency and recovery evidence | Unit-only simulations are insufficient |
| P4 | Not started / unverified | To be assigned from canonical tracker | Broker-backed delivery, retry and DLT evidence | No exactly-once claims |
| P5 | Not started / unverified | To be assigned from canonical tracker | Authentication, authorization and negative security evidence | Review trust boundaries and configuration |
| P6 | Not started / unverified | To be assigned from canonical tracker | API/contract and compatibility evidence | Define supported contracts |
| P7 | Not started / unverified | To be assigned from canonical tracker | Reproducible workload and benchmark evidence | No unsupported capacity claims |
| P8 | Not started / unverified | To be assigned from canonical tracker | Logs, metrics, traces and runbook exercises | Operational signals must be actionable |
| P9 | Not started / unverified | To be assigned from canonical tracker | Disposable-environment resilience exercises | Production deployment is prohibited |
| P10 | Not started / unverified | To be assigned from canonical tracker | Governance/risk evidence and final learning review | Not a regulatory or production certification |

The phase statuses above are an initial conservative register, not an automatic replacement for the more detailed canonical status in docs/progress.md. Reconcile each row against current code, issues, CI and evidence before changing it.

## PR checklist template

Copy and complete this checklist in each relevant PR:

- [ ] Work item and P0–P10 phase(s) identified; scope and exclusions stated.
- [ ] Dependencies are Done or documented as an approved exception.
- [ ] Acceptance criteria cover success, failure and relevant edge cases.
- [ ] Financial/security/privacy/concurrency invariants reviewed where applicable.
- [ ] Unit tests added/updated and passed.
- [ ] Required database, broker, API/security, regression, performance or UI tests run; exclusions justified.
- [ ] Failure and recovery behaviour tested where relevant.
- [ ] Exact PR head SHA recorded; all required CI checks passed on that SHA.
- [ ] Full diff, migrations, dependencies, secrets and touched-scope stale code reviewed.
- [ ] ADR, docs, runbook, lesson and canonical progress tracker updated or handoff recorded.
- [ ] Known limitations, residual risks and follow-up work listed.
- [ ] Learning-only policy preserved; no real funds, customer data, live integrations or production deployment.
- [ ] Reviewer approval obtained; merge and main-branch CI verified before marking Done.


## Project mission: reusable learning reference and developer-to-architect pathway

The project's primary goal is to be a coherent, usable learning reference—not just a codebase that compiles. A developer should be able to read the project from its entry points, understand the simulated banking domain, follow the architecture and data flows, run relevant code and tests, and adapt the learning patterns in their own safe development work. An architect should be able to inspect the system and understand how requirements become a banking-domain model, architecture, interfaces, data design, security controls, failure handling, operational concerns and documented trade-offs.

### Required concept-to-code learning chain

Every substantial feature or technical topic must connect:
- **Domain and requirements:** business purpose, actors, lifecycle, terminology, functional requirements, non-functional requirements and realistic failure scenarios.
- **Architecture and system design:** boundaries, responsibilities, data ownership, request/event/data flows, API and messaging contracts, transaction/consistency model, security, resilience, scalability, observability and relevant alternatives.
- **Actual implementation:** navigable links to real source files, configuration, schema/migrations, interfaces and tests. Mark planned, illustrative or partial designs honestly.
- **Hands-on learning:** prerequisites, a practical exercise, reproducible local/disposable run instructions, expected output, debugging guidance and verification evidence.
- **Engineering judgement:** trade-offs, failure modes, limitations, review considerations and how the design could evolve.

### Technical skills curriculum

Maintain a focused curriculum of **12–20 substantial technical skill areas** in `docs/TECHNICAL_SKILLS_MATRIX.md`. That matrix is the source of truth and must distinguish concept learning, actual implementation, automated verification and design/operational understanding. For each area, provide or link to prerequisites, explanations, a synthetic banking use case, actual code paths, a practical exercise, test evidence, common failure modes, alternatives and senior-level follow-ups. Do not treat a technology appearing in a planned stack or roadmap as implemented expertise.

### Career progression outcomes

The learning materials and project tasks should deliberately build three levels of capability:
- **Developer:** understand and trace a feature, implement a scoped change, write tests, debug it and document it.
- **Technical lead:** decompose requirements, sequence work, review code/design, protect business and technical invariants, manage dependencies and risks, mentor contributors and coordinate delivery.
- **Architect:** derive functional and non-functional requirements; model domain and system boundaries; create appropriate context, container, component, sequence and data-flow views; evaluate architecture styles and technology choices; write ADRs; and reason about consistency, security, resilience, scale, cost and operability.

### Educational acceptance gate

A major feature or learning track is not educationally Done until a newcomer can navigate from concept to design to real code to tests; documentation matches the current implementation; instructions and commands are validated or clearly marked unverified; learning navigation and the skills matrix are updated; and relevant lead/architect decisions and trade-offs are explained. Reviewers must assess learnability and reuse value in addition to code correctness.

This is a learning-only simulated banking system. Reuse means safe study, local execution and adaptation of educational patterns—not production banking use, real funds, customer data, live financial integrations or deployment. Career development is an intended learning outcome, not a promise of promotion or employment.
