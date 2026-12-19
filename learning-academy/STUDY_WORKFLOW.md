# Study Workflow

For project-wide feature, testing, branching and reporting instructions, see the repository-root [AGENTS.md](../AGENTS.md).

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
10. **Defend:** senior-level interview questions, model answers for both a Developer and a Lead, and a concise design explanation. Do not leave questions as prompts without answers.

## Testing gate

Do not start integration testing for a feature until its unit tests cover the important business rules, boundaries and error paths. A high line-coverage percentage alone is not proof of correctness.

## Lesson completion

A lesson is complete when the learner can explain the problem, implement the concept, demonstrate tests, reason about failure modes and defend the design trade-offs. Interview questions must include accurate model answers at both implementation and technical-leadership levels; distinguish current repository behaviour from hypothetical designs.
