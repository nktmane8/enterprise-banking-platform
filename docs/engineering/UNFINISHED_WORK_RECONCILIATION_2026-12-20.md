# Unfinished Work and Branch Reconciliation — 2026-12-20

## Verified baseline

- Repository: `nktmane8/enterprise-banking-platform`
- Default branch: `main`
- Verified main commit after PR #84: `89ac56aac73b605d028bd616323eb829147ff172`
- Post-merge CI after PR #83: [run #50631212912](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631212912) — Java 17 and Java 21 both passed. PR #84 exact-head CI [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464) also passed on Java 17 and Java 21; post-merge main CI [#50636559093](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50636559093) was queued at this reconciliation.
- Recursive tree at the PR #83 merge checkpoint: 510 entries; this is an inventory, not a line-by-line review.
- Current remote inventory after PR #83: 83 total (82 non-main). The reconciliation branch remains as a merged branch because the available GitHub integration does not expose branch deletion.
- Pull requests at the PR #83 merge checkpoint: 83 closed; 69 merged and 14 closed without merge. Zero open PRs and zero open issues at that checkpoint.

## Branch and pull-request disposition

The earlier [remote branch audit](BRANCH_AUDIT_2026-12-19.md) contains the per-branch inventory and dispositions for the 69-branch baseline. The subsequent PR branches #70–#84 were all merged. The 40 non-main branches without a merged PR at the baseline snapshot are retained historical, no-PR, duplicate or superseded branches; branch presence is not evidence of pending work.

| Closed PR without merge | Disposition |
|---|---|
| #25 | Superseded by authenticated transfer API PR #29 |
| #26 | Stale progress snapshot; canonical tracker is authoritative |
| #35, #40 | Superseded by Java exceptions PR #41 |
| #37 | Superseded by servlet-context fix PR #39 |
| #42 | Superseded by final interview answer PR #43 |
| #46, #47, #50 | Superseded by clean outbox dispatcher PR #51 |
| #49 | Superseded by ledger invariants PR #52 |
| #56, #58 | Superseded by final leadership lesson PR #59 |
| #63 | Concurrency tests and ADR changes recovered through PR #68; standalone debit-policy classes intentionally not merged because they were detached from the authoritative transactional orchestration |
| #65 | Superseded by the final concurrency-test recovery in PRs #66 and #68 |

No stale branch was merged merely to reduce the branch count. The connected GitHub integration does not expose a branch/ref deletion operation; no remote branch deletion was performed.

## Work reconciled in this update

- PR #81 is merged at `983263bb0cf2fbe330a7fc8641a23f8e1d369645`; exact-head Java 17/21 CI #50603173908 and post-merge main CI #50612933348 passed.
- PR #82 is merged at `25eeb95a7499ff2586b4cc356db17864a94c32c4`; exact-head Java 17/21 CI #50613147633 and post-merge main CI #50614845429 passed.
- PR #83 is merged at `6dbc44540b5653e1071621fa6d4e4a5a1f097f47`; exact-head Java 17/21 CI #50631048540 and post-merge main CI #50631212912 passed.
- PR #84 is merged at `89ac56aac73b605d028bd616323eb829147ff172`; exact-head Java 17/21 CI #50631900464 passed. Post-merge main CI #50636559093 was queued at this reconciliation.
- Java track order 6 (Generics, PR #69) and order 7 (Lambdas, PR #82) are merged. The lesson files and track index previously retained stale "authored/pending" labels; those labels are corrected. Learner exercises remain learner work, not repository implementation gaps.
- Engineering Leadership lessons 02–06 are authored and merged. The track's learner practice and advanced Lesson 01 remain incomplete.
- The canonical progress tracker, Java track and technical skills matrix now distinguish merged lessons from remaining planned topics.

## Remaining work — prioritized

### P0 — Financial correctness and integration evidence

1. Re-review the end-to-end transfer orchestration as one transaction: customer-scoped idempotency, stable account/ledger lock order, balance check, conditional debit/version update, double-entry journal, lifecycle/idempotency state and outbox insert. Validate rollback and uncertain-commit recovery.
2. Complete and run disposable PostgreSQL/Testcontainers scenarios for same-key concurrency, opposite-direction transfers, concurrent overspending, lock timeout/deadlock handling, journal failure rollback, balance projection and reconciliation. A passing Java CI job alone is not evidence of broker/database behaviour unless the relevant integration profile actually ran.
3. Run broker-backed Kafka tests for outbox dispatch, fenced lease acknowledgement, bounded retry, DLT publication and controlled replay. Preserve at-least-once semantics and idempotent consumers.
4. Validate the JWT resource server against a trusted disposable issuer/JWKS, issuer/audience/scope failures, key rotation and abuse controls. Keep public deployment blocked until this evidence exists.

### P1 — Core Java and learning completion

1. Core Java order 8 (Stream API and Collectors) is merged in [PR #84](https://github.com/nktmane8/enterprise-banking-platform/pull/84) with exact-head Java 17/21 CI passed; post-merge main CI is pending.
2. Review the existing JVM runtime memory lesson and expand class loading, JIT, garbage collection and diagnostic tooling where needed.
3. Continue Java topics in order: Streams, Optional/null-safety, records/sealed classes/pattern matching, JMM/concurrency, executors/CompletableFuture/virtual-thread comparison, class loading/reflection, I/O/NIO and profiling/GC.
4. DSA remains Learning — partial. Convert the pattern/formula guide and BFS/DFS lessons into progressive executable Java 17 solutions with JUnit tests, complexity, overflow and edge-case coverage.
5. Engineering Leadership: complete learner practice for lessons 02–06 and author advanced Lesson 01 on code reviews, mentoring and delivery planning.

### P2 — Platform and operations

- Redis and RabbitMQ integration and failure testing.
- React/TypeScript banking UI with accessibility and UI tests.
- Docker/Kubernetes local simulations, probes, resource limits, rollback and security.
- Load/performance testing, capacity evidence, observability and disaster-recovery exercises.
- Broader cloud/on-prem infrastructure exercises and operational runbooks.

### P2 — Quality and interview content

- Complete a line-by-line review of the 131 application Java files and 40 test-like Java files; the earlier inventory does not prove this review is complete.
- Perform threat modelling, dependency/container scanning, security testing and authorization review.
- Verify legacy interview answers individually against primary sources. The public question bank must remain independent of personal interview transcripts and employment history.
- Keep the private transcript archive isolated and sanitize it before any public release. Do not fabricate the seven historical transcripts previously reported unavailable.

### Intentionally planned, not half-done

The 106 curriculum placeholders recorded in the Academy audit are deliberately unstarted. They remain Planned until their dependencies, lesson, implementation, tests and evidence exist. They are not counted as abandoned or partially completed work.

## Evidence rules

- A merged PR proves integration, not learner mastery or production readiness.
- Java 17/21 CI proves the checks actually configured in the workflow; it does not prove external database, broker, cloud, Kubernetes or security behaviour unless those environments and tests ran.
- Do not upgrade a status from Planned/Partial/Unverified without linked implementation and validation evidence.
- Preserve superseded branches until the repository owner chooses to delete them; this audit did not delete branches.


## PR #84 — Java Stream API and Collectors completion

- Merged commit: `89ac56aac73b605d028bd616323eb829147ff172`.
- Exact-head CI [#50631900464](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50631900464): Java 17 and Java 21 jobs passed, including both Maven projects.
- Added the sequential Java 17 lesson and isolated synthetic transaction analytics lab. Unit tests cover exact BigDecimal totals, grouping, partitioning, deterministic top-N, immutable results, null/invalid inputs and custom collector sequential/parallel equivalence.
- Next Core Java lesson: Optional and null-safety. P0 transfer/ledger correctness and disposable PostgreSQL/Kafka integration evidence remain higher priority than starting new platform tracks.
