# Study Workflow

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

For substantial technical interview answers, follow the mandatory seven-section [Technical Answer Quality Standard](../docs/TECHNICAL_ANSWER_FRAMEWORK.md) and [reusable answer template](../docs/interview-preparation/SENIOR_INTERVIEW_ANSWER_TEMPLATE.md): Concept and Production Context; Internal Working and Execution Flow; Production-Grade Java Implementation; Failure Scenarios, Correctness, Complexity and Edge Cases; Trade-offs, Alternatives and Best Practices; Production Operations, Monitoring, Security and Scalability; Senior-Level Interview Follow-up Questions with Detailed Answers. Do not use a simplified What/How/Used or What/How/When format. Coding/DSA answers additionally require intuition, pattern, formula, invariant, dry run, optimized Java 17 code, complexity, edge/overflow handling and alternatives.

Every important interview question must include a **Developer perspective** (code, data, transaction and test choices) and a **Lead perspective** (system boundaries, trade-offs, ownership, failure recovery and risk). Answers must match the repository's actual implementation; label hypothetical designs clearly. Include senior follow-up questions for substantial topics.

The [sequential curriculum](curriculum/README.md) lists one placeholder for every topic currently marked `Learning: Planned` in the technical skills matrix. Follow the lesson order within each track. A placeholder is not lesson coverage: do not change the matrix to `Learning — partial` until substantive content has been written and reviewed.

## Testing gate

Do not start integration testing for a feature until its unit tests cover the important business rules, boundaries and error paths. A high line-coverage percentage alone is not proof of correctness.

## Lesson completion

A lesson is complete when the learner can explain the problem, implement the concept, demonstrate tests, reason about failure modes and defend the design trade-offs.
