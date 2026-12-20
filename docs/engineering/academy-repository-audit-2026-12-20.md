# Academy and Repository Consistency Audit — 2026-12-20

## Audit baseline

- Repository: nktmane8/enterprise-banking-platform
- Main commit inspected: 96d5f13c8dd61f6eb1592f85d89b83d923adc0ab
- Repository tree inventory at PR #78 merge: 380 tracked files (225 Markdown, 131 Java, 40 Java test-like files, 183 Academy Markdown, 50 docs, 18 Java-learning-lab files and 125 banking-platform files).
- Java baseline: 17.
- CI definition: GitHub Actions tests both Maven projects on Temurin Java 17 and Java 21; Maven source/release remains Java 17.
- PR #77 post-merge main CI: [run #50585421623](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50585421623) passed. PR #78 post-merge main CI: [run #50586177659](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586177659) passed for merge commit 0ac4b6ff. PR #79 exact-head Java 17/21 CI [#50586463481](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586463481) and post-merge main CI [#50586605562](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586605562) also passed.
- Repository policy: learning-only, synthetic data and disposable local/test infrastructure; no production deployment or real financial integrations.

## What was inspected

1. Repository entry point, contributor instructions and learning-only boundary.
2. Canonical progress tracker, skills matrix and sequential curriculum index.
3. Academy root index, study workflow and topic/track indexes.
4. Twelve topic-wise interview guides and the existing frequency/scenario guide.
5. Master interview-bank audit for Questions 102–151 and Coding Tasks 1–36.
6. Java learning-labs Maven compiler baseline, simulated banking application Maven baseline and CI workflow.
7. Cross-links and navigation changes introduced by this PR.
8. DSA pattern/formula reference, 36-task mapping and expected/general interview Q&A additions.
9. Temurin 17/21 CI matrix, retaining Java 17 as the compiler release target.

This is a repository inventory and cross-guide consistency audit with focused technical review. It is not a claim that every line of all 374 files was independently reviewed or that every planned Academy lesson has been implemented. The topic-level correctness review of the 50 senior answers and 36 coding tasks is separately evidenced by the master-bank audit.

## Findings and decisions

| Area | Finding | Decision / status |
|---|---|---|
| Java version | Java 17 remains the source/release target; CI executes both Maven projects on Temurin 17 and 21. | PR #78 adds a dual-runtime matrix; Java 21-only APIs remain outside the Java 17 source baseline. |
| Academy coverage | The curriculum index contains 106 intentionally unstarted placeholders. The skills matrix separates learning, application and operations. | Preserve Planned/Partial states; a story definition or placeholder is not a completed lesson or implementation. |
| Interview preparation | Twelve topic guides, qualitative priority guide, 24 production scenarios and 48 follow-ups exist. | Added 24 expected/general model Q&As across 12 topics; kept distinct from transcript-derived Q&As. |
| Transcript integrity | Transcript-derived material and expected senior-level gap-analysis questions are distinct. | Preserve evidence categories; no missing transcript questions or personal experience claims are invented. |
| Practical learning | Existing lessons explain concepts, but there was no single cross-track backlog showing how to convert each concept into local implementation work. | Added Jira-style epics, features, stories, tasks, subtasks, acceptance criteria, test strategy and evidence workflow. |
| Test correctness | Java CI compiles/tests both Maven modules. Database and broker semantics require integration tests against the relevant disposable service. | Stories explicitly require Testcontainers/target-database validation where mocks or H2 cannot prove concurrency semantics. |
| Financial safety | The repository is a simulated learning platform. | All new stories use synthetic data; no live provider, customer or production integration is proposed. |
| Progress evidence | PR #77 and PR #78 advanced main after the earlier audit snapshot. | Reconciled canonical tracker to main 0ac4b6ff; PR #78 exact-head CI passed on Java 17/21; post-merge main CI pending at last check. |

## New learning and interview artifacts

- [Developer Story Workbook](../../learning-academy/DEVELOPER_STORY_WORKBOOK.md)
  - Jira-style epics for Java/JVM, Collections, Concurrency, Streams, Spring, SQL, Microservices, Messaging, Redis, Security, Testing, Observability, Platform, Cloud, System Design, BFS, DSA, Frontend and AI.
  - Feature/story/task/subtask breakdowns and observable acceptance criteria.
  - Local clone, branch, Maven, test and evidence workflow.
  - Definition of Ready and Definition of Done.
  - Fully worked transfer-idempotency story with tests and follow-up answers.
- [DSA Coding Patterns and Formula Reference](../../learning-academy/dsa/coding-patterns-and-formula-reference.md) — patterns, formulas, 36-task map and expected coding questions.
- [Expected High-Yield Questions and Answers](../interview-preparation/expected-high-yield-questions-and-answers.md) — 24 expected/general questions across 12 topics, not transcript-derived.
- [Production Scenario Model Answers and Follow-ups](../interview-preparation/production-scenario-model-answers-and-follow-ups.md)
  - 24 detailed model answers.
  - 48 answered follow-up questions.
  - Twelve major technical interview topics.
- Index links updated in the repository README, Academy README, Academy interview-preparation README and interview-preparation README.

## Validation and limitations

- Verified that the story workbook covers 19 Academy topic families and 21 initial user stories and points to the corresponding curriculum/lesson areas.
- Verified that the scenario answer guide contains two scenarios and two answered follow-ups for each of the 24 scenarios (48 follow-up Q&As total).
- Verified Maven compiler release and application Java version are both 17. PR #78 exact-head CI [#50586038111](https://github.com/nktmane8/enterprise-banking-platform/actions/runs/50586038111) passed both Maven modules on Temurin 17 and 21; Java 17 remains the release target.
- DSA prefix-sum example compiled with javac --release 17 and passed six targeted cases, including checked subtraction overflow. Internal relative links and Markdown fences were checked across the DSA/interview navigation files.
- The PR changes are documentation and navigation. No new executable Java source was added; the repository CI still compiles and tests both existing Maven modules.
- The new planned stories have not been implemented by this documentation PR. Their acceptance criteria define future implementation and test evidence; they must not be marked Done merely because they are listed.
- Java 21 runtime compatibility for Java 17-targeted source is validated by the PR #78 Temurin 21 CI job; Java 21-only APIs remain optional comparison material and are not part of the Java 17 release target.
- Cloud, multi-pod Redis, broker and production-like Kubernetes behaviour is not validated by a Java-only CI run. Those require their explicitly named disposable integration environments.

## Status

- Documentation artifacts: authored and indexed on the dedicated branch.
- Local Java harness: no new harness required for this documentation-only change.
- PR #78 exact-head CI: passed on Java 17 and Java 21.
- PR #78 merge: completed at 0ac4b6ff34068e3d4a16d1869fc80f672ebdf988.
- Post-merge main CI for PR #78: passed (run #50586177659). PR #79 merged at 96d5f13c8dd61f6eb1592f85d89b83d923adc0ab; exact-head Java 17/21 CI (run #50586463481) and post-merge main CI (run #50586605562) passed.

This report is reconciled through the PR #78 merge and its successful main CI. The separate tracker-reconciliation PR #79 status is maintained in docs/progress.md.
