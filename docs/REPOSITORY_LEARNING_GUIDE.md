# How to Understand and Use This Repository

This guide is for everyone who needs to use the Enterprise Banking Platform: a student opening it for the first time, a developer learning a technology, a tester checking behaviour, an architect evaluating design, an operator assessing risk, or a company owner deciding what the project can currently support.

It is a map, not a claim that every planned feature is already built. Use the canonical **progress tracker** at docs/progress.md for delivery state, the **Technical Skills Matrix** for topic coverage, and linked source, tests and architecture decisions for evidence. The legacy PROJECT_TRACKER.md and PROJECT_PROGRESS.md files are historical snapshots.

## 1. First, understand what this project is

This repository is a Java 17 and Spring Boot banking application under development, together with a learning academy. It uses synthetic banking examples. It is not connected to real customers, funds, payment providers or production credentials.

The backend is currently structured as a **modular monolith**: domain areas live in one application and are organized into packages. It is not a set of independently deployed microservices. [ADR-0005](architecture/adr/ADR-0005-modular-monolith-to-microservices.md) explains why service extraction is deferred until a measurable need justifies it.

### A two-minute explanation in everyday language

- **A lesson** teaches a topic. It does not prove that the application can perform that task.
- **Application code** is the part that has actually been built.
- **A test** checks a stated behaviour in a particular setup. It cannot prove every real-world condition.
- **CI** is the automatic build and test check run for code changes.
- **The tracker** says what is complete, underway and still waiting.
- **The skills matrix** lists the banking and technical subjects, and separately shows learning, application and operations coverage.
- **An ADR** records an important technical choice and why it was made.
- **Operationally validated** means there is evidence for running and supporting the capability, not just compiling it.

The simplest way to read the repository is:

1. **`banking-platform/`** — executable Java application, build configuration, tests and database migrations.
2. **`learning-academy/`** — lessons that explain banking and engineering concepts. A lesson is learning material, not proof that its described feature is running.
3. **`docs/`** — delivery status, the complete requested skills inventory, architecture decisions, diagrams and engineering guidance.

## 2. Pick the route for your role

| If you are a... | Pick up these parts first | Your main question |
|---|---|---|
| **Student, fresher or new team member** | Start with [README](../README.md), then follow the [beginner learning algorithm](#3-beginner-learning-algorithm). Begin with BFS Lesson 01, Java Lesson 01 and one small domain test. | What does this business term mean, and where can I see it in code? |
| **Banking, product or business analyst** | Read the [BFS curriculum](../learning-academy/banking-financial-services/README.md), the relevant BFS lesson, then the matching journey in the [skills matrix](TECHNICAL_SKILLS_MATRIX.md#19-full-stack-banking-application-journeys) and [tracker](progress.md). | What user/business outcome is intended, and what is not yet delivered? |
| **Java/Spring developer** | Choose the relevant skills-matrix section, read its linked lesson, then inspect the matching application package, tests and migration. Read the relevant ADR before changing architecture. | What invariant must the code preserve, and how is it tested? |
| **QA or test engineer** | Use the tracker to find implemented scope, read the acceptance/failure notes in its lesson or ADR, then inspect existing tests and the build. Follow the [testing sequence](progress.md#execution-rules). | What can fail, what evidence exists, and what remains untested? |
| **Architect or engineering leader** | Read the [skills matrix](TECHNICAL_SKILLS_MATRIX.md), [project progress](progress.md), relevant ADRs and the delivery queue. Compare proposed architecture with the implementation boundary. | Are the boundaries, trade-offs, dependencies and evidence clear? |
| **DevOps, SRE or security engineer** | Read the matrix sections for platform, cloud, security and operations; then the production scenario playbook, relevant ADR and tracker. Treat planned capabilities as gaps, not controls. | What is deployed, monitored, recoverable and security-validated? |
| **Company owner, executive or delivery sponsor** | Read the [README](../README.md), [project progress](progress.md), [tracker](progress.md) and [skills matrix](TECHNICAL_SKILLS_MATRIX.md). You do not need to start with source code. | What exists today, what is only planned, what is risky, and what should be funded next? |
| **Contributor or maintainer** | Read the tracker queue, confirm open PR/file ownership, inspect the target source/tests and follow the [parallel branch workflow](engineering/PARALLEL_BRANCH_WORKFLOW.md). | Is this work in scope, independently owned, tested and accurately documented? |

**For a company owner:** choose the business outcome you care about, then check its tracker row. Ask whether it is merged, what test and CI evidence exists, whether it has been run in a target environment, who will operate it, and which risks or dependencies remain. Use the skills matrix to see whether the supporting banking and technical topics are taught, implemented or still planned. Do not treat a roadmap, lesson, passing build or demo as production readiness.

## 3. Beginner learning algorithm

Use this repeatable route for any topic. Do not skip from a business requirement straight to infrastructure or copy code before understanding the rule it must preserve.

1. **Name the outcome.** Write one sentence about what a customer, employee or system needs to do. Example: “A customer submits a transfer once, even if the request is repeated.”
2. **Learn the banking meaning.** Find the topic in the [BFS curriculum](../learning-academy/banking-financial-services/README.md). If there is a lesson, read its business actors, lifecycle, terms and failure cases first.
3. **Find the engineering topic.** Open the relevant row in the [Technical Skills Matrix](TECHNICAL_SKILLS_MATRIX.md). Follow its lesson link and note whether learning is partial or planned.
4. **Check delivery reality.** Find the capability in the [canonical progress tracker](progress.md). Read its status and evidence; a curriculum entry or open PR is not a merged feature.
5. **Trace the implementation.** Start at the domain model, then follow application logic, persistence or API code if it exists. If there is no such layer, record that as a gap rather than assuming it exists.
6. **Read the tests.** Match each important rule to a test. Notice what the tests do not establish, such as production database behaviour, multi-instance concurrency or deployment readiness.
7. **Read the decision and failure notes.** Check the related ADR, progress report and production scenario. Understand why the design was selected and how an uncertain outcome should be handled.
8. **Run the smallest useful check.** Use the exact command documented below or in the relevant module. Do not report a test as passed unless you ran it and saw the result.
9. **Explain it back.** In your own words, state the business outcome, the code path, one failure case, the evidence you ran and what remains incomplete.
10. **Only then change or extend it.** Add focused tests first, work on an isolated branch, update directly related documentation, and submit a reviewable pull request.

### Example: follow a transfer request

1. Read [BFS Lesson 03 — Transfer Requests and Idempotency](../learning-academy/banking-financial-services/03-transfer-idempotency-foundations.md) and [BFS Lesson 04 — Transfer Lifecycle and Payment Outcomes](../learning-academy/banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md).
2. Learn the money representation in [Java Lesson 01](../learning-academy/java/lesson-01-money-and-currency.md). Remember that a payment timeout can leave the outcome **unknown**; it is not automatically a failure.
3. Inspect `TransferRequest`, `Transfer`, and `TransferStatus` under `banking-platform/src/main/java/com/enterprisebanking/transfer/domain/`.
4. Follow `TransferIdempotencyService` and its JDBC repository, then `JdbcTransferLifecycleRepository`. Compare them with tests under `banking-platform/src/test/java/com/enterprisebanking/transfer/`.
5. Read the related entries in the tracker and skills matrix. Durable idempotency and lifecycle persistence are foundations; this does **not** mean the end-to-end transfer is complete.
6. Keep the current gap in view: transactional coordination of reservation, lifecycle and ledger posting, concurrent overspending protection, a complete HTTP/UI journey and operational validation are still separate work.

## 4. Find learning details by subject

The matrix is the exhaustive inventory of requested topics. Its numbered sections are the authoritative index, including topics whose lessons are not written yet. These links below point to learning material that exists in the repository; **partial** means it covers only part of the wider topic.

| Skills-matrix area | Learning material currently available | Coverage boundary |
|---|---|---|
| Java/JVM (1) | [Money and currency](../learning-academy/java/lesson-01-money-and-currency.md), [account lifecycle](../learning-academy/java/lesson-02-account-lifecycle.md), [JVM runtime memory](../learning-academy/java/lesson-03-jvm-runtime-memory.md) | Partial; collections, concurrency, JMM, GC, profiling and other topics remain in the matrix roadmap. |
| Spring (2) | [Webhook design and delivery](../learning-academy/spring/lesson-01-webhooks.md) | Partial; the wider Spring Core, MVC, Security, transactions and Data curricula remain planned. |
| Microservices and distributed architecture (3) | [Modular monolith to microservices ADR](architecture/adr/ADR-0005-modular-monolith-to-microservices.md) | A decision and extraction criteria exist; deployed microservices and comprehensive lessons do not. |
| HLD, LLD and system design (4) | [Production engineering scenarios](../learning-academy/production-engineering/README.md) | Partial scenario-based learning; capacity, consistency and design exercises remain in the matrix. |
| SQL/database (5) | [Durable transfer lifecycle lesson](../learning-academy/banking-financial-services/05-durable-transfer-lifecycle.md) | Partial; JDBC and optimistic update code exists, while broader PostgreSQL internals, JPA, jOOQ and operations are not covered comprehensively. |
| Redis and caching (6) | No full dedicated lesson yet | Planned; see the topic-by-topic matrix. |
| Messaging and communication (7) | [Webhook lesson](../learning-academy/spring/lesson-01-webhooks.md), [AWS Lambda lesson](../learning-academy/aws/lesson-01-lambda-serverless.md) | Partial conceptual coverage; Kafka, RabbitMQ, JMS and durable outbox/inbox implementations are not complete. |
| React/frontend (8) | No frontend track lessons or application yet | Planned; see the topic-by-topic matrix. |
| Testing (9) | Lessons include test strategy and examples; executable tests are under `banking-platform/src/test/` | Partial; UI, API, performance, security and full test-pyramid coverage remain planned. |
| Docker/Kubernetes/platform (10) | No complete deployment lesson or platform implementation yet | Planned; see the topic-by-topic matrix. |
| Cloud/on-prem/IaC (11) | [AWS Lambda and serverless](../learning-academy/aws/lesson-01-lambda-serverless.md) | Partial learning only; no claim of executable Lambda deployment or cloud readiness. |
| CI/CD (12) | [Parallel branch and integration workflow](engineering/PARALLEL_BRANCH_WORKFLOW.md) | Partial; GitHub Actions Java CI exists; release/deploy and other CI providers remain planned. |
| Security/compliance (13) | [KYC lesson](../learning-academy/banking-financial-services/02-customer-onboarding-and-kyc.md), [webhook security material](../learning-academy/spring/lesson-01-webhooks.md) | Partial educational coverage; production identity, compliance controls and comprehensive security validation are not established. |
| Observability/operations (14) | [Observability, metrics and SLOs](../learning-academy/production-engineering/lesson-observability-slos.md), [scenario playbook](../learning-academy/production-engineering/README.md) | Learning exists; runtime dashboards, alerts, SLO enforcement and operational validation remain separate. |
| DSA (15) | [Breadth-First Search](../learning-academy/dsa/lesson-01-breadth-first-search.md), [Depth-First Search](../learning-academy/dsa/lesson-02-depth-first-search.md) | Partial graph-algorithm coverage; the broader algorithm curriculum remains planned. |
| Banking and Financial Services (16) | [BFS curriculum](../learning-academy/banking-financial-services/README.md), [banking foundations](../learning-academy/banking-financial-services/01-banking-foundations.md), [customer onboarding/KYC](../learning-academy/banking-financial-services/02-customer-onboarding-and-kyc.md), and transfer/ledger lessons | Partial; the curriculum map is broader than the authored lessons and implemented features. |
| AI (17) | No dedicated AI engineering lesson or implementation yet | Planned; use the matrix for the requested Spring AI, RAG, MCP, agent and safety topics. |
| Engineering leadership (18) | ADRs, this guide, progress/tracker documents and production scenarios | Partial; leadership and interview topics are not yet a complete course. |
| Full-stack journeys (19) | Transfer and ledger foundations are the most developed journey | Partial; the React-to-API-to-ledger transfer path is not a complete working user journey. |
| Governance (20) | This guide, tracker and matrix | Use these rules to keep learning, application and operational evidence distinct. |

**Important naming note:** BFS means **Banking and Financial Services** in the business curriculum. Breadth-First Search is a separate DSA topic under `learning-academy/dsa/`.

## 5. Read status correctly

Use the status definitions in the [skills matrix](TECHNICAL_SKILLS_MATRIX.md) and [canonical progress tracker](progress.md). In practical terms:

- **A lesson exists** means there is material to study; it does not mean code exists.
- **Learning — partial** means some educational material exists, not a complete curriculum.
- **Implementation — partial** means only the named slice exists; do not infer a complete customer journey.
- **Tested** means the specified tests actually passed in the cited environment. It does not imply deployable or production-safe.
- **Deployable** requires runtime/deployment evidence; **operationally validated** additionally requires evidence for security, observability and recovery.
- **Planned** means it is not a delivered capability. The skills matrix still lists planned technologies so they do not disappear from the roadmap.

For owners and sponsors: a useful delivery review asks, for each business outcome, **what is merged, what test evidence exists, what is deployable, who owns operations, what risks remain, and what dependency blocks the next step?** A green CI build alone is not proof of production readiness.

## 6. Run and contribute safely

### Prerequisites and first checks

Use JDK 17 and Maven 3.9 or later, as specified by the root [README](../README.md). From the repository root, run:

```text
mvn -f banking-platform/pom.xml test
```

For the full Maven verification lifecycle:

```text
mvn -f banking-platform/pom.xml verify
```

Some PostgreSQL Testcontainers tests require Docker. If Docker is unavailable, report that requirement as an environment limitation; do not describe skipped integration tests as passed. Read `banking-platform/pom.xml` and `.github/workflows/ci.yml` for actual build and CI configuration.

### Contribution sequence

1. Read the tracker and check open PRs/branches for ownership.
2. Pick one bounded task whose dependencies are satisfied; do not take a file another contributor is actively changing.
3. Create a dedicated branch and write focused unit tests before implementation.
4. Run the relevant tests and review the complete diff.
5. Update the tracker, progress report, skills matrix and lesson/index only where the change provides evidence for them.
6. Open a PR and report the exact test/CI result. Keep implemented, tested, merged, deployable and operationally validated claims separate.

Use synthetic data only. Never add real account/customer information, secrets or production payment integrations.
