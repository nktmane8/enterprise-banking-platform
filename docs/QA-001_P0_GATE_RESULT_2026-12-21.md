# QA-001 — P0-only readiness gate result

**Execution date:** 2026-12-21  
**Evaluated main commit:** `ab6c3f82dc0348c68e772a31fd173314bad22694`  
**Post-merge main CI:** [#50853669018](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50853669018)  
**Result:** **BLOCKED — not a P0 sign-off**

## Executive result

The P0 application regression suite, governance/documentation deliverables, architecture audit and Academy reconciliation have been delivered and verified. The gate cannot pass because GitHub does not enforce the intended protection policy on `main`: branch protection is disabled, both repository rulesets are disabled, and required checks are empty.

No time-bounded exception has been approved. Therefore QA-001 remains Blocked and P1/P2 work must remain paused.

## P0 acceptance matrix

| Requirement | Result | Traceable evidence | Remaining condition |
|---|---|---|---|
| GOV-001 — governance workflow and task claims | **Done** | PR #103 head `d73222acfcafa456ce9be5ebd11f9a21f2b4a2ea`, merge `f6af92df7cae7194b9019f053bd6865c1e5c1ed9`, CI #50745980244; PR #104 head `a58340c7ca9d7e707cbd41a4362cc2d19133184d`, merge `2875643b3a2020c9097f37544c864344108b2dd5`, CI #50754627841; PR #108 head `5268483547b60c5efdfd9f741d4be5d85e29b3d1`, merge `a93208871d49b8f0c28d1f03cf2b2b48839f53dc`, exact-head CI #50823351982 and post-merge CI #50823945916. | Documentation workflow delivered. Server-side GitHub enforcement is separately blocked under P0-REPO-01. |
| ARCH-001 — scoped architecture audit | **Done** | PR #109 head `52fdaed5c0734cc26b32f419496df0cc3100c255`, merge `d5a0147a2cd6a5537b0cb39558c85da33414613b`, exact-head CI #50824162527 and post-merge CI #50828073655. Audit: [ARCHITECTURE_AUDIT_2026-12-21.md](architecture/ARCHITECTURE_AUDIT_2026-12-21.md). | Audit findings are not all remediated. P1/P2 architecture recommendations remain deferred and are not P0 blockers unless separately reclassified with evidence. |
| P0-APP-01 — atomic transfer/idempotency/concurrency | **Done** | PR #95 head `38534a014e2c1cec36777870075633e496217a21`, merge `5db73caee119d154a42888d803f07dd9a2a89f8f`, exact-head CI #50678068189 and post-merge CI #50678353209. Tests: `PostgresTransferOrchestrationTest`, `TransferIdempotencyServiceTest`. | Tested same-ledger internal transfer scope only. |
| P0-APP-02 — reconciliation consistency and discrepancy handling | **Done** | `ReconciliationServiceTest`; `PostgresMessagingReconciliationTest`: repeatable-read snapshot, discrepancy persistence, currency isolation, no silent correction. PR #95 and current main CI #50853669018. | Reconciliation records discrepancies; it does not auto-correct balances. |
| P0-APP-03 — outbox lease fencing and retry | **Done** | `PostgresOutboxRepositoryLeaseTest`; `PostgresMessagingReconciliationTest` stale lease reclaim and concurrent disjoint claims. PR #95 and current main CI #50853669018. | Delivery remains at-least-once. |
| P0-APP-04 — Kafka DLT/error handling | **Done** | `KafkaDeadLetterPublishingIntegrationTest`; `KafkaMessagingConfigurationTest`; `KafkaOutboxEventPublisherIntegrationTest`. PR #95 and current main CI #50853669018. | DLT replay remains operator-controlled; no exactly-once network delivery claim. |
| P0-APP-05 — JWT and transfer HTTP authorization | **Done** | `JwtDecoderValidationTest`; `TransferSecurityFilterChainTest`. PR #95 and current main CI #50853669018. | Local issuer/JWKS fixtures only; external identity-provider operations are not verified. |
| P0-APP-06 — uncertain HTTP outcomes, rollback and duplicate prevention | **Done** | `PostgresTransferHttpUncertainCommitTest`; `PostgresTransferOrchestrationTest` rollback/deadlock retry scenarios. PR #95 and current main CI #50853669018. | Same-ledger internal transfer scope only. |
| P0-DOC-01 — P0 audit and issue #88 reconciliation | **Done** | PR #111 head `b60df6ec67949f0970ef0cd36382a324e68011e6`, merge `16d2e83143d18900de097d7e17ba7843b7cf2de2`, exact-head CI #50831473290 and post-merge CI #50848600750. Issue #88 documentation checkbox reconciled. | No remaining scoped documentation work. |
| ACADEMY-001 — 149-row registry/crosswalk reconciliation | **Done** | PR #112 head `f3bd99adcaa821c04a33f9b8a68e598e907a6a7a`, merge `ab6c3f82dc0348c68e772a31fd173314bad22694`, exact-head CI #50853033690 and post-merge CI #50853669018. Validator: 149/149 topics, 165 IDs, 24 explicit gap mappings with owners/rationales/next actions, one alias, no unapproved duplicate concepts, acyclic prerequisites and resolved local links. Both full verification jobs: 249 tests, 0 failures/errors/skips. | Academy delivery is released. Authored lessons still marked technical-review-pending remain so; gap records are not authored lessons. |
| P0-REPO-01 — enforced main protection and required checks | **Blocked** | At main `ab6c3f82dc0348c68e772a31fd173314bad22694`: `main.protected=false`; branch protection disabled; required status checks empty; rulesets #29976079 and #30099082 both `enforcement=disabled`. Tracking issue [#113](https://github.com/nktmane8/enterprise-banking-platform/issues/113). | Repository administrator must enable and verify main protection, block deletion/non-fast-forward, require PR and configure all five CI checks, or approve an explicit time-bounded exception. |
| QA-001 — integrated P0-only gate | **Blocked — executed** | This report; evaluated main commit `ab6c3f82dc0348c68e772a31fd173314bad22694`; post-merge CI #50853669018 passed all five jobs. | Cannot sign off while P0-REPO-01 remains Blocked. |

## Exact post-merge verification

Main commit `ab6c3f82dc0348c68e772a31fd173314bad22694` was checked by CI [#50853669018](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50853669018). All five jobs passed:
1. Academy registry and crosswalk validation.
2. Unit-test gate (Java 17).
3. Unit-test gate (Java 21).
4. Full banking verification (Java 17): 249 tests, 0 failures, 0 errors, 0 skipped.
5. Full banking verification (Java 21): 249 tests, 0 failures, 0 errors, 0 skipped.

## Repository-control blocker

Verified repository state:
- `main.protected=false`.
- Branch protection `enabled=false`.
- Required status checks are empty.
- Ruleset #29976079 (deletion/non-fast-forward protections) is disabled.
- Ruleset #30099082 ("Never delete main", PR/status rules) is disabled.

A repository administrator must use GitHub **Settings → Rules → Rulesets** to enable the intended controls. Required checks must include:
- `Academy registry and crosswalk validation`
- `Unit-test gate (Java 17)`
- `Unit-test gate (Java 21)`
- `Full banking verification (Java 17)`
- `Full banking verification (Java 21)`

After saving, verify through the GitHub API that `main.protected=true`, branch protection is enabled, required checks are present and ruleset enforcement is active. The connected GitHub integration is read-only for these settings; no change is claimed.

## Stop rule and exclusions

- P1 PR #107 (interview transcript recovery) remains open and untouched.
- P1 issue #89 remains open.
- P1 work such as BANK-001-FIN-001 and architecture remediations has not been started or merged.
- P2 frontend, cloud and microservices work has not been started or merged.
- The application remains a learning-only modular monolith. All examples use synthetic data; no production credentials, customer data, external banking rails or live funds are involved.
- A green CI run proves only the configured checks on the tested commit; it does not prove production readiness, regulatory compliance or external provider readiness.

**QA-001 decision:** Blocked. Do not resume P1/P2 until issue #113 is resolved and a fresh P0-only QA run passes, or a documented exception is explicitly approved by the repository owner.
