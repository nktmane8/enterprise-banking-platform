# General Technical Interview Preparation

A reusable, topic-wise interview knowledge base for backend and software engineering roles.

**Scope:** general technical questions with model answers; general communication questions with answer structures; project discussion questions with preparation guidance only.

**Exclusions:** personal biographies, candidate-specific project descriptions, employer/client names, interview dates, interviewer names, company-specific question sets and chronological interview transcripts. This is a learning resource, not a record of any individual's interview history.

## Part 1 — General, behavioural and communication
[General and behavioural answer frameworks](general-and-behavioural-questions.md)

For questions such as "Tell me about yourself", "What are your strengths?", "Describe a conflict" or "Why should we hire you?", use a clear structure and fill it with truthful details from your own background.

## Part 2 — Project and experience discussion
[Project discussion preparation guide](project-discussion-guide.md)

These questions provide a structure, checklist and probing prompts—not a ready-made project answer. Use your own verified project facts and distinguish personal contribution from team outcomes.

## Part 3 — Technical questions and model answers

| Topic | Reference |
|---|---|
| Java Core and OOP | [01 — Java Core](topics/01-java-core-oop.md) — OOP, immutability, dispatch, equality, Strings, exceptions, generics |
| Collections | [02 — Collections](topics/02-collections-framework.md) — HashMap internals, tree bins, concurrent maps, LRU and iterator semantics |
| Concurrency | [03 — Concurrency](topics/03-concurrency-multithreading.md) — JMM, locks, atomics, executors, deadlocks, virtual threads |
| Streams | [04 — Streams](topics/04-java-streams-functional.md) — collectors, reductions, parallelism, ordering and performance |
| Spring | [05 — Spring](topics/05-spring-framework-boot.md) — lifecycle, AOP, transactions, scopes, validation and production concerns |
| JPA, Hibernate and SQL | [06 — Persistence](topics/06-jpa-hibernate-sql.md) — persistence context, N+1, locking, isolation, query tuning and pools |
| Microservices and distributed systems | [07 — Distributed systems](topics/07-microservices-distributed-systems.md) — resilience, Saga, outbox, discovery and backpressure |
| Messaging and Kafka | [08 — Messaging](topics/08-messaging-kafka.md) — partitions, offsets, delivery, idempotency, DLT and lag |
| Application security | [09 — Security](topics/09-application-security.md) — JWT, OAuth2/OIDC, CSRF/CORS, mTLS and secrets |
| DevOps and cloud | [10 — DevOps and cloud](topics/10-devops-cloud-platform.md) — CI/CD, containers, Kubernetes, AWS and observability |
| System design | [11 — System design](topics/11-system-design.md) — banking, notification, scheduler, cache and capacity design |
| Coding and DSA | [12 — Coding and DSA](topics/12-coding-and-dsa.md) — worked Java algorithms, invariants and complexity |

## Interview answer audit

The completion and validation work for the 12 topic guides is tracked in the [Issue #89 audit and validation ledger](../../docs/interview-preparation/issue-89-audit-and-validation.md). Its topic statuses distinguish inventory from reviewed, improved, and verified content.

## Interview revision priorities

Use the [frequency priorities and production scenarios](../../docs/interview-preparation/interview-frequency-and-scenarios.md) and [Expected High-Yield Questions and Answers](../../docs/interview-preparation/expected-high-yield-questions-and-answers.md) alongside these topic guides. Expected questions are preparation prompts, not transcript-confirmed questions. The linked guide classifies the 12 major topics and provides two production scenarios per topic. The topic guides keep related follow-up questions and answers directly with their parent questions.

## Mandatory interview answer standard

Use the [technical answer standard](../../docs/TECHNICAL_ANSWER_FRAMEWORK.md) and [reusable interview answer template](../../docs/interview-preparation/INTERVIEW_ANSWER_AUTHORING_GUIDE.md). Substantial technical answers must explain the concept and production context, internal working, implementation, correctness and failure modes, trade-offs, operational concerns and relevant further questions. Keep the progression natural rather than exposing a fixed framework as headings. Do not collapse answers into What/How/Used or What/How/When summaries. Coding/DSA answers additionally require intuition, pattern, formula, invariant, dry run, optimized Java 17 code, complexity, edge/overflow handling and alternatives.

Prefer Java 17-compatible examples unless another version is requested. Label version-specific behaviour and avoid presenting assumptions as framework guarantees.

## Contribution rules

- Add material to the relevant topic file; do not create interview-session or company-specific sections.
- Do not include personal names, employer/client names, real project names, confidential architecture or production data.
- Use neutral examples and synthetic data.
- General/behavioural questions get answer frameworks.
- Project questions get preparation guidance, not fabricated ready-to-say narratives.
- Technical questions get complete, accurate model answers.


## Public research and answer presentation

This Academy is designed for a general audience. Its technical question bank is curated from public specifications, official framework/vendor documentation, recognized standards and reputable engineering publications—not from any candidate's CV, employment history, personal profile, private interview transcripts or prior conversations. See the [public research sources and curation policy](../../docs/interview-preparation/PUBLIC_RESEARCH_SOURCES.md).

The technical answer framework is an internal authoring aid. Finished model answers must read as connected, natural interview responses, not as seven visible sections or a numbered checklist. Examples are generic and hypothetical; learners must adapt experience-based answers only with facts they can verify themselves.

## Question and answer presentation

Every topic must progress naturally from foundational concepts to advanced implementation, troubleshooting, production and architecture questions. Do not label questions by experience level or job title. Keep each main question followed by its complete answer; place related follow-up questions and their complete answers immediately after that answer. Do not add a separate follow-up-question section at the end of a topic. Preserve useful existing questions and examples while improving incomplete answers.

## Registry and traceability

See the [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv), [canonical lesson registry](../LESSON_REGISTRY.md) and [authoritative references/version baseline](../REFERENCES_AND_VERSION_BASELINE.md). This index is navigation only; consult the matrix's independent Learning, Application and Operations statuses before treating a topic as complete.
