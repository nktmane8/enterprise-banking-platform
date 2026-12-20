# Academy Baseline Inventory and Week 1 Audit

> **Snapshot:** 2026-12-21  
> **Inspected ref:** `academy/connected-concept-learning-path-2026-12-21`  
> **Inspected commit:** `a1f3c4a8668fd31e06ca782cc4ccc801c01d88ed`  
> **Purpose:** Establish an evidence-based starting point before adding or rewriting Academy lessons.

## 1. Scope and method

This is a structural inventory and focused baseline audit, not a claim that every line of every Academy document has been technically reviewed.

The audit used the recursive Git tree at the inspected commit, the Academy root index, sequential curriculum index, Java track index, study workflow, repository contributor instructions, the existing repository/Academy audit, and focused inspection of representative authored and placeholder lessons.

The recursive tree contained **188 files** under `learning-academy/`. File and lesson counts below describe this inspected branch snapshot, not necessarily `main` or a later commit.

## 2. Inventory findings

### Sequential curriculum

- The sequential curriculum contains **108 lesson files**.
- **Five** are substantive authored lessons in the Engineering Leadership and Interview Preparation curriculum (lessons 02–06).
- **103** are short, intentionally unstarted lesson placeholders.
- The curriculum index previously said **106** unstarted placeholders. That count is stale for this tree snapshot and has been corrected to 103.
- A placeholder is a planned topic, not lesson coverage, a verified example or learner completion.

### Existing authored lesson material outside the placeholder set

| Track/location | Existing lesson files | Coverage note |
|---|---:|---|
| Java | 13 | Includes domain-oriented money/account lessons and core Java/JVM topics. The Java track index marks learner practice pending for several lessons. |
| Banking and Financial Services | 12 | Domain, transfer, ledger, persistence, API and event-contract material. Two files currently use lesson number 11; see the issue below. |
| Data Structures and Algorithms | 2 | BFS and DFS lessons; broader DSA sequence remains incomplete. |
| Spring | 2 | Webhooks and HTTP security/filter/interceptor lessons; not a complete Spring curriculum. |
| AWS | 1 | Lambda/serverless lesson; cloud implementation labs remain separate work. |
| Messaging | 1 | Kafka outbox/inbox integration lesson; not complete coverage of all broker/protocol topics. |
| Production engineering | 1 | Observability/SLO lesson; broader production scenarios and operational practices are separate. |
| Engineering leadership curriculum | 5 | Confidence/ownership, communication, voice/presentation, stakeholder communication and incident/decision topics. |
| **Total** | **37** | Authored content is not automatically reviewed, example-verified, tested or mastered. |

Other Academy material includes track indexes, the interview preparation bank, deployment/operations guidance, the developer story workbook, the dependency map and the Java Engineering Bible charter. These are valuable references but must not be counted as completed technical lessons.

## 3. Material gaps and quality risks

1. **Foundational Java sequence is incomplete.** Existing Java lessons include useful domain and advanced topics, but a learner-first path still needs explicit foundations for values/types, variables, expressions, control flow, methods, object/reference semantics and basic program execution before advanced abstractions.
2. **Curriculum placeholders are too broad in places.** Some single lesson titles combine several substantial concepts (for example collections plus sorting, or threads plus locks, atomics and deadlocks). The registry and dependency review must split these into teachable units where depth requires it; do not preserve a placeholder grouping merely because it exists.
3. **Canonical lesson mapping is missing.** Similar concepts appear in the Java track, the sequential curriculum, the skills matrix, the dependency map and application-specific BFS lessons. Each concept needs one canonical teaching location, with other files linking to it instead of duplicating definitions.
4. **Authorship and evidence are conflated easily.** Several existing Java lessons explicitly leave learner practice pending. Lesson status must distinguish authored, technically reviewed, code example verified, tests verified, applied in the application and learner mastered.
5. **Microservices is a planned track, not a completed one.** All eight sequential microservices lesson entries are placeholders. The existing modular-monolith-to-microservices ADR and production scenarios are supporting material, not a substitute for the eight lessons. The current application is a modular monolith; do not describe it as independently deployed microservices.
6. **Banking lesson numbering collision.** Both `11-transactional-ledger-posting.md` and `11-webhook-subscriptions-and-event-contracts.md` use the number 11. Check inbound links and intended sequence before renumbering either file.
7. **Interview material is a separate artifact class.** The interview guides and question bank must link to canonical technical lessons. They should not become competing definitions or be counted as lesson coverage.

## 4. Existing source-of-truth responsibilities

| Artifact | Responsibility |
|---|---|
| `docs/TECHNICAL_SKILLS_MATRIX.md` | Requested topic inventory and independent Learning / Application / Operations status. |
| `docs/progress.md` | Current delivery state, evidence, dependencies and next implementation actions. |
| `learning-academy/curriculum/README.md` | Sequential topic index and placeholder navigation. |
| `learning-academy/CONCEPT_DEPENDENCY_MAP.md` | Cross-track prerequisite graph and concept-to-application reasoning. |
| `learning-academy/JAVA_ENGINEERING_BIBLE.md` | Technical depth, source hierarchy, lesson quality and progression charter. |
| `learning-academy/STUDY_WORKFLOW.md` | Repeatable study, practice, verification and lesson-completion workflow. |
| This audit | Dated structural baseline and identified inventory risks; update it only when a new inventory audit is performed. |

Do not create another competing project-progress tracker.

## 5. Week 1 completion record

| Deliverable | Result |
|---|---|
| Inspect existing Academy tree | Complete for the inspected branch snapshot (188 files). |
| Count curriculum lesson files | 108 identified. |
| Identify authored curriculum lessons vs placeholders | Five substantive leadership lessons and 103 placeholders identified. |
| Compare index count with actual tree | Stale count 106 identified and corrected to 103. |
| Identify major duplication/sequence risks | Canonical mapping gap and BFS lesson-number collision recorded. |
| Identify explicit microservices status | Eight placeholders; no complete authored microservices lesson. |
| Preserve honest evidence states | No skills-matrix completion status changed by this audit. |

This audit does **not** certify technical correctness of all 37 existing lesson files, validate every code example, or demonstrate learner mastery.

## 6. Next four weekly deliverables

### Week 2 — Canonical lesson registry

Create a single registry mapping each requested concept to:
- canonical lesson ID and path;
- track and prerequisite concept IDs;
- next concept and application use case;
- Java/runtime/framework version where applicable;
- lesson and evidence status;
- code example, lab and test paths;
- official source references;
- duplicate/overlap links.

Acceptance: every matrix topic in the Academy scope maps to one canonical teaching location or an explicitly recorded gap; no concept is silently dropped.

### Week 3 — Dependency and gap reconciliation

Reconcile the registry with the dependency map, skills matrix, Java/BFS indexes and interview guides. Split overpacked placeholder lessons, resolve numbering/link issues, and ensure the microservices track is sequenced after domain boundaries, modular monoliths, transactions, messaging and distributed failure foundations.

Acceptance: prerequisites are acyclic and understandable; every lesson has a reason for its position; duplicate explanations have one canonical owner.

### Week 4 — First foundation lesson and verification template

Author the first missing foundational Java lesson: values, primitive/reference types, variables, expressions, object identity and value semantics. Include Java 17 runnable examples, a small lab, unit tests, failure examples, exercises and primary references.

Acceptance: examples compile with `--release 17`; tests run in the learning-labs Maven project; lesson links to prerequisites/next lessons; technical claims distinguish language/API guarantees from JVM implementation details.

## 7. Guardrails

- Keep Java 17 as the source and release baseline; label later-JDK comparisons explicitly.
- Prefer JLS, JVMS, Java SE API documentation, OpenJDK JEPs/source and official framework/database/broker documentation.
- Use synthetic banking examples and disposable local/test infrastructure only.
- Do not mark a skill complete because a placeholder, outline or document exists.
- Do not claim CI, code execution or test success unless the exact command or workflow run has been observed.
- Do not split the current modular monolith into services merely to demonstrate microservices. Teach extraction decisions and trade-offs first.
