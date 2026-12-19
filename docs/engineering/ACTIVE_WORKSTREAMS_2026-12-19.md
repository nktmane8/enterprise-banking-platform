# Active Workstreams and Integration Dependencies

**Inspection date:** 2026-12-19
**Repository:** https://github.com/nktmane8/enterprise-banking-platform
**Inspected main SHA:** `90a4997686a82e790c3ee915440013e096422998`
**Main CI:** [Run #50468082445](https://github.com/actions/runs/50468082445) passed on that exact SHA.

This inventory reflects the live pull-request state inspected on 2026-12-19. Passing CI on an old PR head does not validate its merge with current main. PR branches remain untouched; integration work is isolated on `integration/pr25-pr26-current-main-2026-12-19`.

## Open pull requests

| PR | Workstream | Head SHA | Exact-head CI | State against current main |
|---|---|---|---|---|
| [#25](https://github.com/nktmane8/enterprise-banking-platform/pull/25) | Authenticated internal-transfer REST adapter | `304992b161e6e05014ddc088a0f764dcddc4fb8e` | [Run #50464326581](https://github.com/actions/runs/50464326581) passed | Open; base is `9ce26fb60443639c3b506e4817a89f23fe8d99a3`; GitHub reports conflicts with current main. |
| [#26](https://github.com/nktmane8/enterprise-banking-platform/pull/26) | Workstream reconciliation | `0c42f0f7c224511e6cadcda4c3a20049a4ba90fd` | [Run #50464684206](https://github.com/actions/runs/50464684206) passed | Open; base is `c533bf9a978abf3355158a02dbee86538c8f9621`; tracker snapshot is stale and GitHub reports conflicts with current main. |

PRs #18, #23, #24 and #27 are merged. PRs #19–#22 are also merged. They are not pending items.

## Other unmerged work

| Branch | Head SHA | Validation | Remaining work |
|---|---|---|---|
| `feature/ledger/account-chart-persistence-2026-12-19` | `4da9323a47f60f733a2f0643459e81ac341ee650` | Focused Java 17 suite: 23 tests passed | No PR is open; PostgreSQL/Testcontainers validation remains pending. |

## Integration status

- PR #25's REST adapter is integrated on a fresh branch from current main. `pom.xml` preserves Kafka and Testcontainers dependencies and adds Spring Web.
- PR #26's stale tracker snapshots were not copied over current main. The active-workstream inventory was rebuilt from live PR state and exact-head CI results.
- Shared progress/tracker files now distinguish merged PRs from the two still-open original PRs.
- Focused controller tests pass (8 tests; JDK 23 compiling with release 17). Full current-head CI remains pending; the old PR checks do not validate this combined head.
- Keep PR #25 and #26 open until the integrated result is reviewed and merged through the repository's normal PR process.

## Boundaries and limitations

- The REST adapter delegates to the existing transactional transfer service; it must not duplicate ledger, locking, idempotency or outbox logic.
- It fails closed without a trusted servlet principal. Identity-provider/OAuth2 integration and public exposure remain out of scope.
- The fresh integration branch is not yet validated by CI. No PR has been merged or closed by this integration work.
- The ledger branch is independent and is not included in this integration branch.
