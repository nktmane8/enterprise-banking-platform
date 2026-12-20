# Public Research Sources and Question Curation Policy

**Audience:** General-public Java/backend engineers preparing for Senior Developer, Technical Lead, Staff Engineer and Solution Architect roles.  
**Last reviewed:** 2026-12-20  
**Purpose:** Provide a transparent public-source baseline for generating and validating questions and model answers.

## Privacy and source boundary

The general-purpose question bank is not personalized to the repository owner or any individual candidate. Do not use a person's resume, profile, employment history, private interview transcripts, private project details, prior conversations or connected-account data to create, select, rank, rewrite or validate public questions or model answers.

The repository's user-supplied historical transcript files are an isolated archive. They are not a research source for the general-public question bank. Do not merge transcript-derived questions into the public question set, use transcript counts to assign priorities, or publish candidate-identifying details. The transcript archive should be removed or sanitized before any public release unless the owner has explicitly authorized its publication after review.

## Source hierarchy

Use sources in this order:

1. **Normative specifications and official language/API references** for language semantics, runtime guarantees and version-specific behaviour.
2. **Official framework, database, broker, cloud and platform documentation** for configuration, execution behaviour, supported features and operational guidance.
3. **Recognized security and engineering standards** for security controls, threat modelling, reliability and quality practices.
4. **Reputable engineering publications and peer-reviewed material** for design patterns, performance investigations and operational lessons. Verify claims against primary sources whenever possible.
5. **Public job descriptions and broad interview-preparation material** only as secondary signals for role expectations. Do not treat anecdotal lists or SEO articles as proof of interview frequency.

## Primary public references

| Domain | Primary source | How it should be used |
|---|---|---|
| Java 17 language and JVM | [Java SE 17 specifications](https://docs.oracle.com/en/java/javase/17/docs/specs/) and [Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/) | Language semantics, memory model, bytecode/JVM contracts and API availability. |
| Spring Framework | [Spring transaction management](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-decl-explained.html) and [transaction abstraction](https://docs.spring.io/spring-framework/reference/data-access/transaction/strategies.html) | Proxy interception, transaction managers, propagation and declarative transaction behaviour. Match claims to the framework version used by the project. |
| Spring Boot | [Spring Boot reference documentation](https://docs.spring.io/spring-boot/reference/) | Auto-configuration, configuration properties, web/runtime features and operational integration. Confirm exact version before making version-specific claims. |
| Apache Kafka | [Kafka design documentation](https://kafka.apache.org/design/) and [Kafka 4.3 implementation/distribution documentation](https://kafka.apache.org/43/implementation/distribution/) | Partition ordering, consumer groups, replication, offset storage and delivery boundaries. Verify client/broker version details. |
| PostgreSQL | [PostgreSQL current documentation](https://www.postgresql.org/docs/current/) and [transaction isolation](https://www.postgresql.org/docs/current/transaction-iso.html) | MVCC, isolation anomalies, locking, indexes, query plans and SQL behaviour. Prefer the version matching the project's configured database. |
| Redis and caching | [Redis data types](https://redis.io/docs/latest/develop/data-types/) and [key eviction](https://redis.io/docs/latest/develop/reference/eviction/) | Data-structure semantics, caching, eviction policy and memory-bound behaviour. |
| Application security | [OWASP Cheat Sheet Series](https://cheatsheetseries.owasp.org/) and [OWASP Secure Application Development Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secure_Application_Development_Cheat_Sheet.html) | Authentication, authorization, input validation, secrets, session/token handling and secure development controls. |
| Observability | [OpenTelemetry documentation](https://opentelemetry.io/docs/) and [observability primer](https://opentelemetry.io/docs/concepts/observability-primer/) | Instrumentation and the semantics of traces, metrics and logs. |
| Cloud architecture | [AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/framework/framework.html) | Reliability, security, operational excellence, performance, cost and architecture trade-offs. |
| Kubernetes | [Kubernetes workload management](https://kubernetes.io/docs/concepts/workloads/management/), [probes](https://kubernetes.io/docs/concepts/workloads/pods/probes/) and [deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/) | Scheduling/workload lifecycle, readiness/liveness/startup probes, rollout and recovery semantics. |

These links are a starting source set, not a claim that every answer in the repository has already been individually audited against every linked page. Add topic-specific primary references as the question bank expands.

## Question-generation and validation workflow

1. Start from a public technical capability map: Java language/JVM, collections, concurrency, Spring, persistence, distributed systems, messaging, security, cloud/platform, system design and algorithms.
2. Identify concepts that create meaningful engineering decisions, correctness risks, failure modes or operational responsibilities at the target role level.
3. Turn each concept into an open-ended interview prompt that tests reasoning, not memorized definitions. Include both implementation-level and architecture-level questions.
4. Validate factual claims against the primary source for the relevant technology and version. Cross-check important claims where implementation details are easy to misstate.
5. Create a model answer as natural connected prose. The internal answer-quality guide should shape the content but must not appear as visible numbered sections or labels in the answer.
6. Include realistic generic scenarios and synthetic data. Do not claim the candidate has personally delivered the example.
7. Assign only qualitative learning priority labels based on technical criticality, prerequisite value and role responsibility. Never claim "most asked", "frequently asked" or statistical probability without defensible public evidence.
8. Record source links, version scope and review date. Recheck moving targets (framework defaults, cloud services, broker behaviour and security guidance) before release.
9. Keep transcript-derived content isolated from the public bank. It must not influence question wording, ranking, selection or validation.

## Evidence labels

- **Specification-backed:** the core behaviour is defined by a normative language/protocol/API specification.
- **Official-documentation-backed:** the behaviour or recommended configuration is described by the relevant vendor/framework documentation.
- **Standards-backed:** the security or engineering recommendation is grounded in a recognized standard or maintained standards project.
- **Engineering synthesis:** a design recommendation derived from multiple sources and stated assumptions; label assumptions and trade-offs explicitly.
- **Unverified:** the source/version has not yet been checked. Do not present the claim as a guaranteed fact.

## Claims we must not make without evidence

- That a question is asked by a particular company or interviewer.
- That a question is "most asked" or has a numerical probability of appearing.
- That an implementation is production-ready because it compiles or passes unit tests.
- That Kafka, a database, Spring or a cloud platform provides end-to-end exactly-once effects without defining the boundary.
- That a framework default is universal across versions or configuration.
