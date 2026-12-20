# Study Workflow

Before authoring or studying a lesson, consult the [Canonical Lesson Registry](LESSON_REGISTRY.md) for its stable ID, canonical path, prerequisites and material state; read the dated [Academy Baseline Inventory and Week 1 Audit](ACADEMY_BASELINE_AUDIT.md) for coverage and known gaps; then follow the [Connected Concept Learning Path](CONCEPT_DEPENDENCY_MAP.md). The registry owns lesson identity and dependency edges, the dependency map explains why the sequence exists, and the workflow below defines the depth expected inside each lesson.

Every lesson follows this sequence:

1. **Why:** business problem and consequence of getting it wrong.
2. **What:** plain-language explanation and vocabulary.
3. **Where:** which application module uses the concept.
4. **How:** internal working, code path and configuration.
5. **Build:** a small implementation in the banking platform.
6. **Test:** unit tests first; integration tests only after unit behaviour is stable.
7. **Break:** invalid input, concurrency, timeout, duplicate request and dependency failure cases as relevant.
8. **Operate:** logs, metrics, traces, alerts, recovery and runbooks.
9. **Decide:** alternatives, trade-offs and when not to use the technology.
10. **Defend:** senior-level interview questions, substantive model answers and a concise design explanation.

For substantial technical interview answers, use the [Technical Answer Quality Standard](../docs/TECHNICAL_ANSWER_FRAMEWORK.md) and [internal authoring checklist](../docs/interview-preparation/SENIOR_INTERVIEW_ANSWER_TEMPLATE.md) as invisible quality controls. Finished answers must be coherent natural prose, not seven visible headings, numbered sections or a printed framework. Cover production context, internals, implementation, correctness/failures/complexity, alternatives, operations/security/scalability and senior-level judgement naturally. Coding/DSA answers must also explain intuition, pattern, formula, invariant, dry run, optimized Java 17 code, complexity, edge/overflow handling and alternatives.

Every important interview question must naturally address both the **Developer perspective** (code, data, transaction and test choices) and the **Lead perspective** (system boundaries, trade-offs, ownership, failure recovery and risk), woven into the prose rather than presented as labelled answer sections. Answers must match the repository's actual implementation; label hypothetical designs clearly. Include senior follow-up questions with substantive answers for substantial topics.

The [sequential curriculum](curriculum/README.md) lists one placeholder for every topic currently marked `Learning: Planned` in the technical skills matrix. Follow the lesson order within each track. A placeholder is not lesson coverage: do not change the matrix to `Learning — partial` until substantive content has been written and reviewed.

## Testing gate

Do not start integration testing for a feature until its unit tests cover the important business rules, boundaries and error paths. A high line-coverage percentage alone is not proof of correctness.

## Lesson completion

A lesson is complete when the learner can explain the problem, implement the concept, demonstrate tests, reason about failure modes and defend the design trade-offs.


General-public question generation must rely on public technical sources, not on the repository owner's resume, personal profile, employment history, private transcripts or prior conversations. Keep the historical transcript archive separate and never use it to select, rank or validate public questions. See [Public Research Sources](../docs/interview-preparation/PUBLIC_RESEARCH_SOURCES.md).
