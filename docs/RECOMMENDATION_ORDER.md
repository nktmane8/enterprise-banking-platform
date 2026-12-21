# Engineering Recommendation Order and Shared Task Claims

> Canonical task-selection and coordination register. Update this file when work is selected, claimed, started, blocked, verified, merged or released. `docs/progress.md` remains the canonical delivery-evidence tracker; this file owns recommendation order, dependencies, file ownership and session claims.

## Operating rules

1. Read this file and `docs/progress.md` before selecting work. Recheck open PRs, exact-head CI and main SHA.
2. Select the first actionable task whose dependencies are Done and whose owned files are not actively claimed.
3. Claim a task here **before** implementation. Record task ID, status, session ID, owner, branch, claim date, lease expiry, file scope and acceptance criteria.
4. One task has one active owner and one branch. Do not edit another active claim's owned files. Independent tasks may run in parallel only when file scopes and prerequisites do not overlap.
5. Claims expire after 24 hours unless renewed in this file. Before taking an expired claim, verify the branch/PR is inactive; never assume expiry means abandoned work.
6. Update the claim on every material transition. Release it after merge, cancellation or explicit handoff. Record the merged PR/commit and evidence.
7. GitHub issues are the task/backlog record for discrete work. Do not claim Jira was updated unless an actual Jira integration is connected and used.
8. A session claim is a coordination convention, not a distributed lock. Sessions must refresh this file immediately before editing; concurrent writes must be reconciled by reloading the latest main/branch content and preserving other claims.
9. Never claim automated cross-session visibility. Other sessions can coordinate only through the committed register, GitHub issues/PRs and explicit handoffs.
10. A task is Done only after acceptance criteria, review, required exact-head CI and documentation are satisfied. Implemented or green CI alone is not Done.
11. After merge, verify the merge commit on `main` and successful required post-merge CI. Then delete the source branch only after confirming that no open PR, active claim or handoff depends on it; prune stale remote-tracking refs. Retain the branch and document the reason whenever safety is uncertain.

## Status vocabulary

- **Not started** — not selected or claimed.
- **Picked up** — an owner/session has reserved it; implementation may not yet have begun.
- **In progress** — implementation or audit is underway.
- **Blocked** — dependency, evidence, access or technical issue prevents progress.
- **Implemented — unverified** — changes exist but required verification is incomplete.
- **Verified** — acceptance evidence and required checks pass; review/merge may remain.
- **Done** — reviewed, merged and documented with evidence.
- **Released** — claim is closed and files are available for new work.

## Recommendation order

| Order | Task ID | Workstream | Recommendation | Dependencies | Priority | Status |
|---:|---|---|---|---|---|---|
| 1 | GOV-001 | Governance | Establish this recommendation order, claim protocol and Git workflow guide; reconcile contributor instructions and progress tracker. | PR #98 merged; current main inspected | P0 | **Done** |
| 2 | ARCH-001 | Architecture | Perform evidence-based architecture and SOLID audit: module boundaries, dependency direction, domain/application/infrastructure separation, patterns, transaction ownership, security and testability. Produce findings and ADR candidates; do not refactor blindly. | GOV-001 | P0 | **Done** |
| 3 | P0-DOC-01 | Governance | Publish the evidence-backed P0 readiness matrix, reconcile stale architecture/progress records and close issue #88 documentation evidence. | GOV-001; ARCH-001; application P0 issue #88 | P0 | **Done** |
| 4 | P0-REPO-01 | Repository controls | [Issue #113](https://github.com/nktmane8/enterprise-banking-platform/issues/113): enable enforced `main` protection, block deletion/non-fast-forward updates and require all Academy/Java 17/21 CI checks. | GOV-001; repository administrator action | P0 | **Blocked** |
| 5 | ACADEMY-001 | Academy | Reconcile every skills-matrix concept against the canonical lesson registry; validate prerequisites, duplicate coverage, missing foundations and official sources. | GOV-001, ARCH-001, PR #98 registry merged | P0 | **In progress** |
| 6 | JAVA-001 | Java Labs | Complete the ordered Java/JVM/Core Java foundations with executable Java 17 labs, tests, edge cases and verified explanations. | GOV-001; Academy prerequisite map | P1 | Not started |
| 7 | BANK-001 | Banking | Close domain foundation gaps: Money/currency, account/customer lifecycle, ledger invariants, authorization and domain error model. | ARCH-001 | P1 | Not started |
| 8 | BANK-002 | Banking | Complete end-to-end simulated banking journeys and API contracts with authorization, idempotency and failure-path tests. | BANK-001 | P1 | Not started |
| 9 | REL-001 | Reliability | Deepen persistence and distributed reliability: PostgreSQL transactions/locking, outbox/inbox, Kafka retries/DLT, reconciliation and observability. | BANK-002; ARCH-001 | P1 | Not started |
| 10 | WEB-001 | Frontend | Complete React/TypeScript workflows against stable API contracts, including accessibility and UI/E2E tests. | BANK-002 | P2 | Not started |
| 11 | OPS-001 | Platform | Complete Docker/local Kubernetes/CI operational learning; add AWS learning exercises only where justified. No production deployment. | REL-001; WEB-001 | P2 | Not started |
| 12 | MS-001 | Architecture | Teach and prototype microservices decomposition only after modular boundaries, ownership and distributed failure semantics are mature. Keep the current app labelled modular monolith until actually decomposed. | ARCH-001, REL-001, OPS-001 | P2 | Not started |
| 13 | QA-001 | Quality | Run the P0-only readiness gate: trace all P0 criteria to source/tests/PR/commit/CI, reconcile docs and residual risks. Reserve final P0–P10 acceptance for later closeout after those phases are delivered. | GOV-001, ARCH-001, P0-DOC-01, P0-REPO-01, ACADEMY-001, application P0 issue #88 | P0 gate | **Blocked** |

## Active claims

| Task ID | Status | Owner | Session ID | Branch | Claimed (UTC date) | Lease expires (UTC date) | Owned files | Handoff / notes |
|---|---|---|---|---|---|---|---|---|
| ACADEMY-001 | **In progress** | ChatGPT | `chat-session-2026-12-21-academy-001-01` | `academy/academy-001-crosswalk-2026-12-21-r2` | 2026-12-21 | 2026-12-22 | `learning-academy/LESSON_REGISTRY.md`, `learning-academy/SKILLS_MATRIX_CROSSWALK.csv`, `learning-academy/CONCEPT_DEPENDENCY_MAP.md`, `learning-academy/curriculum/README.md`, `learning-academy/curriculum/OVERPACKED_PLACEHOLDER_REVIEW.md`, `learning-academy/README.md`, `learning-academy/java/README.md`, `learning-academy/dsa/README.md`, `learning-academy/spring/README.md`, `learning-academy/messaging/README.md`, `learning-academy/banking-financial-services/README.md`, `learning-academy/deployment-operations/README.md`, `learning-academy/engineering-leadership/README.md`, `learning-academy/interview-preparation/README.md`, `learning-academy/production-engineering/README.md`, `learning-academy/curriculum/*/README.md`, `learning-academy/REFERENCES_AND_VERSION_BASELINE.md`, `learning-academy/IMPLEMENTATION_EVIDENCE_MAP.md`, `docs/TECHNICAL_SKILLS_MATRIX.md`, `docs/P0_READINESS_AUDIT_2026-12-21.md`, `docs/progress.md`, `scripts/academy/validate_academy_registry.py`, `.github/workflows/ci.yml` | Track: [issue #110](https://github.com/nktmane8/enterprise-banking-platform/issues/110). Crosswalk and evidence artifacts are drafted; execute the validator and resolve all CI/review findings before marking Verified. P1/P2 work remains paused until QA-001 P0 gate passes. |

## Recently completed claims

| Task ID | Status | Owner | Session ID | Branch | Completion evidence |
|---|---|---|---|---|---|
| GOV-001 | **Done / Released** | ChatGPT | `chat-session-2026-12-21-governance-01` | `governance/recommendation-order-and-task-claims-rebased-2026-12-21` | PR #103 merged at `f6af92df7cae7194b9019f053bd6865c1e5c1ed9`; exact-head CI #50745980244 passed. PR #104 cleanup policy merged; main CI #50754627841 passed. PR #108 reconciled tracker status and merged at `a93208871d49b8f0c28d1f03cf2b2b48839f53dc`. |
| ARCH-001 | **Done / Released** | ChatGPT | `chat-session-2026-12-21-arch-001-01` | `architecture/arch-001-audit-2026-12-21` | PR #109 merged at `d5a0147a2cd6a5537b0cb39558c85da33414613b`; exact-head CI #50824162527 and post-merge main CI #50828073655 passed all four Java 17/21 unit/full-verification jobs. Scoped audit deliverable only; P1/P2 remediations remain follow-ups. |

## Definition of done for every claim

- [ ] Dependencies are Done or an explicit approved exception is recorded.
- [ ] Scope, exclusions, owner, branch and file ownership are recorded.
- [ ] Acceptance criteria map to changed files and executable/manual evidence.
- [ ] SOLID and design-pattern choices are justified by concrete code; no pattern is added ceremonially.
- [ ] Relevant tests are run and exact-head CI is green; unrun checks are labelled.
- [ ] Relevant Academy lessons, code labs, skills matrix, ADRs, diagrams, runbooks and progress records are updated when materially affected.
- [ ] GitHub issue and PR describe scope, criteria, evidence and known limitations.
- [ ] Review completed; merge commit and final evidence recorded; claim released.

## Artifact impact policy

| Change type | Required artifacts |
|---|---|
| Behaviour/domain/API/security change | Source, focused tests, API/schema/event contract as applicable, GitHub issue, PR, `docs/progress.md`; ADR/diagram/runbook when design or operations change |
| Teachable concept or prerequisite changes | Canonical Academy lesson/registry/dependency map, relevant Java lab, skills matrix if coverage state changes, navigation |
| Build/dependency/toolchain change | Maven/build files, CI workflow, compatibility notes, build lesson and tests |
| Container/Kubernetes/AWS change | Relevant manifests/IaC, local/disposable validation, security/cost notes, runbook and platform lesson |
| Architecture boundary or pattern change | Architecture audit, ADR, context/component/sequence/data-flow diagrams as useful, tests and Academy links |
| Governance/task-order change | This file, `AGENTS.md`, `docs/progress.md`, Git workflow guide and related GitHub issue |

Do not update unrelated artifacts mechanically. Every update must be relevant and truthful.
