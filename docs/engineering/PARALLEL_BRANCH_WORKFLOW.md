# Parallel Branch and Integration Workflow

## Purpose
Independent learning and implementation scopes can progress on separate branches without placing unrelated edits directly on main.

## Branch naming
- feature/bfs-<topic> — Banking and Financial Services curriculum or domain work.
- feature/dsa-<topic> — Data Structures and Algorithms lessons or exercises.
- feature/java-<topic> — Java/JVM curriculum.
- feature/spring-<topic> — Spring curriculum or implementation.
- feature/<bounded-context>-<topic> — application feature work.
- docs/<topic> — cross-cutting documentation.
- fix/<topic> — defect correction.

## Scope boundaries

| Scope | Preferred paths | Typical dependency |
|---|---|---|
| Banking and Financial Services | learning-academy/banking-financial-services/ | Business domain and authoritative references |
| DSA | learning-academy/dsa/ | Java 17 and algorithm foundations |
| Java/JVM | learning-academy/java/ | Java 17 baseline |
| Spring | learning-academy/spring/ and application modules | Java/JVM foundations |
| Application bounded context | banking-platform/src/main/java/com/enterprisebanking/<context>/ | Domain/API/DB/event contracts |
| Unit tests | Matching path under banking-platform/src/test/java/ | Production code in same scope |
| Architecture | docs/architecture/ and docs/engineering/ | Label proposed vs implemented |

## Parallel development rules
1. Inspect latest main, branch list, relevant files and CI before starting.
2. Record scope and exact paths before editing.
3. Keep each branch focused on one coherent deliverable.
4. Avoid shared-file edits in parallel. Prefer additive files and scope-owned navigation pages.
5. If a shared index must change, nominate one integration owner and update it after scope branches merge.
6. Do not start dependent implementation before contracts and prerequisites are agreed.
7. Never represent planned work as implemented or tested.

## Quality gates
For application code:
1. Unit tests first (JUnit 5; Mockito where appropriate).
2. Review business invariants, edge cases, concurrency and security.
3. Run the Java 17 Maven build and relevant static checks.
4. Only after the unit-test gate passes, add integration tests.
5. Continue with black-box, white-box, API, UI, E2E, regression, performance and security testing in the project-defined order.

For learning content:
- Plain-language explanation, purpose, actors, lifecycle and terminology.
- Practical synthetic example.
- Implementation mapping and failure scenarios.
- Java version and technology baseline stated accurately.
- Authoritative references for version-sensitive or regulated topics.
- Exercises, test checklist and senior interview questions.
- Correct folder and links from the relevant index.

## Pull request and merge policy
1. Commit only to the scope branch.
2. Open a pull request targeting main.
3. Review changed files for scope, naming, secrets and accidental generated files.
4. Wait for required CI checks to complete successfully.
5. Resolve review feedback and merge conflicts on the feature branch.
6. Merge in dependency order; independent learning pages can merge separately.
7. After each merge, verify the resulting main commit and CI against that exact commit.
8. Update shared indexes and project progress after scope branches land.
9. Delete branches only after successful merge and verification, subject to repository policy.

Prefer squash merges for self-contained learning/documentation changes when repository history policy permits. Use merge commits when preserving a coordinated multi-commit history is valuable. Do not force-push shared branches as routine conflict resolution.

## Integration order
1. Banking business concepts and requirements.
2. Domain model, invariants and architecture contracts.
3. Java/Spring implementation foundations.
4. Application bounded-context implementation and unit tests.
5. Persistence, messaging and integration tests.
6. API/UI, deployment and operations.

DSA and independent Java/JVM lessons can progress alongside BFS lessons because they do not change the same files.

## Safety and repository boundaries
- Work only in nktmane8/enterprise-banking-platform.
- Never request or commit personal access tokens, passwords, production credentials or real customer data.
- Use synthetic examples and simulated providers.
- Do not modify unrelated repositories.
- Green CI proves only the checks that actually ran, not production readiness.
- Record branch names, PRs, merge commits, test evidence and remaining work.

## Definition of done
A branch is complete when its scoped changes are committed, relevant quality gates pass, the pull request is reviewed, conflicts are resolved, the change is merged, and integrated main is verified.
