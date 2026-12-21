# Enterprise Banking Platform — Project Instructions

This is the canonical repository instruction source for contributors, coding agents and reviewers. It defines how to select, design, implement, test and report work. It does not replace system, organization or security policies.

## General-public learning and privacy boundary

The Academy and its general interview question bank are designed for the public, not personalized to the repository owner. Never use the owner's resume, employment history, personal profile, private interview transcripts, private project details or prior conversations to generate, select, rank, rewrite or validate general questions or answers. General content must be grounded in public technical sources recorded in `docs/interview-preparation/PUBLIC_RESEARCH_SOURCES.md`. Keep any user-supplied transcript archive isolated; it must not influence public question content or priority. Use generic hypothetical examples and synthetic data only.

## What this repository is

The project is a Java 17 and Spring Boot banking application under development, paired with a practical learning academy. The current backend is a **modular monolith**, not a set of independently deployed microservices. Use synthetic data only. Do not connect real funds, customers, payment providers, production credentials or services.

Use the repository documents for their distinct purposes:

- `docs/progress.md` — canonical current delivery state, PRs, exact-head CI evidence, dependencies and next actions.
- `docs/PROJECT_TRACKER.md` and `docs/PROJECT_PROGRESS.md` — historical snapshots only; do not use them to infer current status or update them as parallel trackers.
- `docs/TECHNICAL_SKILLS_MATRIX.md` — the requested topic inventory and separate learning, application and operations coverage.
- `docs/architecture/adr/` — material technical decisions and alternatives.
- `learning-academy/` — explanations, exercises and topic-specific practice.
- `learning-academy/STUDY_WORKFLOW.md` — the lesson structure and learning quality gate.

A lesson, design, open pull request or green compile is not proof of a merged, tested, deployable or operational capability.

## Before selecting work

1. Fetch current references: `git fetch origin --prune`.
2. Inspect `main`, recent commits, open pull requests, exact-head CI results, active branches, `docs/progress.md` and relevant files.
3. Confirm dependencies and file ownership. Do not take over another contributor's active branch or modify files they own.
4. Select the highest-priority actionable tracker item that does not conflict with active work. Respect prerequisites; do not jump to a later feature for convenience.
5. If required work is in a shared tracker, progress report, skills matrix or navigation page owned by an active PR, coordinate and update it after that PR merges rather than editing it concurrently.

## Required feature instruction

Before implementation, express every new feature as a short, reviewable brief containing:

1. **Business outcome:** who needs what and why.
2. **Scope and exclusions:** what this slice delivers and what it explicitly does not.
3. **Acceptance criteria:** observable success, failure and edge cases.
4. **Financial invariants:** balances, currency, idempotency, state transitions, reversals, timeout/unknown handling and concurrency where relevant.
5. **Ownership and dependencies:** target branch, files, contracts and prerequisites; identify active work that must not be changed.
6. **Persistence and interface:** schema/migration, transaction boundaries, API or event contracts, uniqueness and compatibility where relevant.
7. **Security and privacy:** authorization, trust boundaries, data minimization, secrets and synthetic test data.
8. **Test sequence:** unit tests first, then the required later test stages; name the exact cases and environment.
9. **Operations and recovery:** failure outcome, logs/metrics/traces, runbook, rollback and known limitation.
10. **Evidence and documentation:** related lesson, ADR, tracker/matrix updates, tests and PR reporting.

Keep scope minimal. Use existing conventions and dependencies. Add a technology only when the feature needs it, and record material trade-offs in an ADR. Do not claim a capability that the code, tests and evidence do not establish.

## Financial correctness rules

- The ledger is the financial source of truth. Balance every journal per currency.
- Posted entries are immutable; correct them with compensating entries.
- Database uniqueness and constraints must protect critical financial operations.
- The same idempotency key and payload returns the original operation; a changed payload conflicts.
- A timeout may mean **UNKNOWN**, not FAILED. Do not blindly retry a potentially completed debit.
- Cached balances cannot independently authorize debits.
- Protect concurrent account debits and reversal uniqueness with durable coordination and database guarantees; test concurrency before claiming correctness.
- Use durable state, idempotency, outbox/inbox and reconciliation. Never claim exactly-once processing.
- A reversal is successful only after the compensating ledger posting succeeds.

## Branch, implementation and testing

- Work on an isolated branch from current `main`; never make feature changes directly on `main`.
- Maximum four parallel lanes. One topic = one AI agent = one dedicated branch = explicitly owned files.
- Core implementation work is sequential when dependencies require it; documentation, DSA and interview preparation may run in parallel only when they do not touch the same files or violate prerequisites.
- Never modify another agent's active branch or owned files. If shared documentation is concurrently owned, record a handoff and update it after the owner merges.
- Use GitHub as the source-control host for this repository.
- Write focused JUnit 5 unit tests before implementation. Mockito is appropriate at boundaries, not as a substitute for domain tests.
- Pass the unit-test gate before starting integration tests. Continue in the project-defined order: unit, integration, black-box, white-box, API, UI component, UI automation/E2E, regression, performance, security.
- Run the smallest relevant test command, then the required Maven Java 17 CI. Report Docker/cloud/runtime limitations instead of implying those checks passed.
- Before commit/push, fetch again, check whether `main` advanced, synchronize safely, rerun affected tests, inspect the full diff and commit only scoped changes.
- Open a PR to `main`. Merge only after required checks pass and the change is reviewed. Do not force-push shared branches.

## Learning, architecture and interview answers

Every new lesson should follow `learning-academy/STUDY_WORKFLOW.md`, explain the concept in plain language, map it to a synthetic banking example and existing code, and describe failure handling and tests. Do not silently drop requested topics from the skills matrix.

Interview sections must include **model answers**, not just question lists. Use the [Technical Answer Quality Standard](docs/TECHNICAL_ANSWER_FRAMEWORK.md) and [internal authoring checklist](docs/interview-preparation/SENIOR_INTERVIEW_ANSWER_TEMPLATE.md) as invisible quality controls. Finished answers must be coherent natural prose, not seven visible headings, numbered sections or a printed framework. Cover production context, internals, implementation, correctness/failures/complexity, alternatives, operations/security/scalability and senior-level judgement naturally. Coding/DSA answers must also explain intuition, pattern, formula, invariant, dry run, optimized Java 17 code, complexity, edge/overflow handling and alternatives.

For important questions, provide both:
- a **Developer perspective** describing concrete code, data, transaction and test choices; and
- a **Lead perspective** explaining system boundaries, trade-offs, ownership, failure recovery, risk and rollout.

Scale depth to the topic; do not force irrelevant complexity analysis or code into conceptual questions. Answers must fit the actual implementation. Label hypothetical or planned designs as such. Distinguish API/JDK guarantees from implementation details and application recommendations. Include meaningful edge cases, operational signals and senior follow-ups where relevant. Avoid memorized slogans and unsupported claims.


## Mandatory project learning, architecture and career-development objective

The project is not merely a code sample or a collection of passing tests. Its primary educational outcome is that a developer or architect can enter the repository, understand the banking problem and system design, trace the implementation, run the learning exercises, and use the code as a reference for building their own skills. This objective applies to the whole repository and must shape feature design, documentation, lessons, tests and review.

Every substantial capability must connect these layers:
1. **Banking domain:** explain the business process, actors, lifecycle, terminology, rules, controls and realistic failure scenarios using synthetic examples.
2. **System design:** explain requirements and non-functional requirements; module/service boundaries; data ownership and flows; APIs/events; transaction boundaries; consistency; security; resilience; scalability; observability; and relevant architecture decisions and trade-offs.
3. **Working implementation:** link the explanation to actual source files, configuration, schema/migrations, API contracts, events and executable examples. Clearly label planned or illustrative designs that are not implemented.
4. **Verification:** show how to build and run the relevant local learning slice, the tests that prove its behaviour, expected results, debugging steps and known limitations. Keep commands accurate and reproducible in the supported local/disposable environment.
5. **Learning and career progression:** teach concepts progressively, explain why choices were made and compare alternatives. Include developer-level implementation work and lead/architect-level ownership, risk, sequencing, review and decision-making.

Maintain a coherent curriculum spanning **12–20 substantial technical skill areas**, using `docs/TECHNICAL_SKILLS_MATRIX.md` as the inventory and source of truth. The matrix must distinguish learning material, hands-on implementation, test evidence and operational/design understanding; do not count a technology name or a superficial overview as mastery. For each skill area, provide or link to: prerequisites, concept explanation, banking use case, relevant code path, practical exercise, verification/test evidence, common failure modes, alternatives/trade-offs and senior-level discussion. Include the actual stack and concepts evidenced by the repository; do not claim every listed technology is integrated merely because it appears in a roadmap.

The learning path must support progression from developer to technical lead and architect:
- **Developer:** navigate the repository, understand a feature end to end, implement a scoped change, write meaningful tests, debug failures and document the result.
- **Senior developer / lead:** decompose requirements, review designs and code, manage dependencies, protect invariants, plan delivery, mentor contributors, assess risks and coordinate cross-module changes.
- **Architect:** derive functional and non-functional requirements, model domain and system boundaries, produce context/container/component/sequence/data-flow views where useful, evaluate architecture styles and technology choices, record ADRs, reason about consistency/security/resilience/scale/cost/operability, and explain trade-offs and evolution paths.

A new major capability or learning track is not accepted as educationally complete until its documentation is navigable and consistent with the actual code; a reader can identify prerequisites and follow the concept-to-design-to-code-to-test path; examples and commands are validated or explicitly marked unverified; the skills matrix and learning navigation are updated; and lead/architect implications and limitations are explained where relevant. Reviewers must assess whether a newcomer can learn from and use the repository, not only whether the implementation compiles.

The repository remains a **learning-only simulated banking platform**. “Use this project code” means study, run and adapt the educational code in safe personal or disposable learning environments; it does not authorize production banking use, real customer data, real funds, live financial integrations or deployment. Career preparation is an educational objective, not a guarantee of promotion or employment.

## Mandatory P0–P10 acceptance rule

Every feature, defect fix, refactor that changes behaviour, and P0–P10 phase claim MUST follow the [P0–P10 Master Acceptance Standard](docs/P0_P10_MASTER_ACCEPTANCE_STANDARD.md). This is a required engineering gate, not optional documentation.

Before work starts, create or update the relevant acceptance-matrix row with scope, owner, dependencies, observable acceptance criteria, risk, and planned verification. During implementation, link each criterion to code, automated tests and/or a justified manual verification. Before a PR is eligible to merge, record the exact tested commit, required CI results, review outcome, known limitations and rollback/recovery considerations. Update the canonical progress tracker in the same PR or record an explicit documentation handoff if another active change owns it.

A P0–P10 item may be marked **Done** only when all of the following are true:
- Every acceptance criterion is met and has traceable evidence; no critical/high-risk criterion is silently waived.
- Relevant unit, integration, API/security, regression and failure-path tests pass at the required level for that change. Tests that were not run are marked **Not run**, never implied to have passed.
- Required CI checks pass on the exact PR head SHA proposed for merge. A result from an earlier commit, a local-only run or a different branch is not equivalent.
- Database migrations, compatibility, concurrency, idempotency, security/privacy, observability and recovery are addressed where relevant.
- Documentation, ADRs, runbooks, progress status and known limitations are accurate.
- The reviewer can reproduce or inspect the evidence without relying on an undocumented claim.

Use only these status meanings: **Not started**, **In progress**, **Blocked**, **Implemented — unverified**, **Verified**, and **Done**. “Implemented” is not “Verified”; “Verified” is not “Done” until review and documentation gates are satisfied. A green build alone never proves business correctness or production readiness.

Never advance a dependent phase while its prerequisites remain anything other than **Done**, unless an explicit, documented dependency exception is approved and the downstream work is clearly marked blocked from release/acceptance. The P0–P10 labels organize learning and engineering coverage; they do not certify a real banking product. The repository remains learning-only under the policy below.

## Status, documentation and completion report

Keep learning, implemented code, tested behaviour, merged code, deployability and operational validation as distinct statuses. `docs/progress.md` is the only current delivery tracker; the legacy tracker/progress documents are historical snapshots. Link evidence for every claimed status. Update the tracker, progress report, skills matrix and lesson navigation in the same feature PR when their files are not concurrently owned; otherwise record the handoff and coordinate the follow-up.

At completion, report exact files and behaviour, branch and commit, PR link or blocker, tests actually run and their result, CI link/status, remaining work, risks and the next dependency. Never report unverified tests or production readiness.


## Mandatory task selection and session claims

Before selecting or starting any task, read [Recommendation Order and Shared Task Claims](docs/RECOMMENDATION_ORDER.md), inspect the current `docs/progress.md`, open PRs and exact-head CI, then claim the task with a unique session ID, branch and explicit owned-file list. Follow the recommendation order and dependency gates. Refresh the register before editing and before committing; do not edit files actively owned by another session. Record status transitions, lease renewal/expiry, blockers, handoffs and final merge evidence. This is cooperative GitHub-based coordination, not an automatic cross-session lock; never claim that another ChatGPT session is visible unless its claim is present in the shared register.

Use [Engineering Git and Contributor Workflow Guide](docs/ENGINEERING_GIT_AND_AGENT_GUIDE.md) for Git command meanings and safe branch/recovery practices. Prefer squash merge for focused feature PRs unless preserving branch topology is intentional. Never force-push shared branches or use destructive history rewriting as routine recovery.

## Mandatory post-merge branch cleanup

After a PR is merged, the owner must verify that the expected merge commit is present on `main` and that required post-merge CI has passed. Then verify that the source branch is not the default/protected branch, is not used by another open PR, and is not referenced by an active task or handoff. If all checks pass, delete the remote source branch (GitHub's post-merge **Delete branch** action or `git push origin --delete <branch-name>`) and run `git fetch origin --prune` to remove stale remote-tracking references. Record cleanup in the PR completion report or progress tracker when relevant. If any safety check is uncertain, retain the branch and report why; never delete `main`, an active branch, or an unmerged branch.
