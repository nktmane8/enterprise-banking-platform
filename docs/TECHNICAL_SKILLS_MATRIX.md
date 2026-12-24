# Enterprise Banking Platform — Master Technical Skills Matrix

> This matrix is the inventory of requested engineering skills. It tracks curriculum coverage independently from application implementation and operational validation. A technology is not considered implemented merely because it appears in this matrix or in a lesson.

**Repository:** https://github.com/nktmane8/enterprise-banking-platform  
**Verified application baseline:** Java 17; Spring Boot 3.5.9; Maven; PostgreSQL 16 and Kafka 3.8.0 in container-backed integration tests. **React + TypeScript:** curriculum targets; no frontend package or UI/E2E suite was verified in this repository snapshot.  
**Delivery source of truth:** [Canonical Project Progress](progress.md) and [Project Tracker](PROJECT_TRACKER.md)

**Sequential learning backlog:** [Learning Academy curriculum](../learning-academy/curriculum/README.md) — ordered placeholders for every topic still marked `Learning: Planned`; placeholders are not completed lessons.
**Last reviewed:** 2026-12-21  
**Complete topic crosswalk:** [149-row skills-matrix-to-registry crosswalk](../learning-academy/SKILLS_MATRIX_CROSSWALK.csv) — every row maps to one canonical ID/path or an explicit gap. This mapping does not change the Learning/Application/Operations statuses below.  
**Source/version baseline:** [Authoritative references and verified version boundaries](../learning-academy/REFERENCES_AND_VERSION_BASELINE.md).
**Practical story backlog:** [Developer Story Workbook](../learning-academy/DEVELOPER_STORY_WORKBOOK.md) — maps major skill families to Jira-style epics, stories, tasks, acceptance criteria and local implementation exercises. Story planning does not change the Learning/Application/Operations status below.

## Status model

| Status | Meaning |
|---|---|
| Planned | In agreed scope; no meaningful lesson or executable implementation yet. |
| Learning — partial | Some lessons exist; the topic family is not comprehensively taught. |
| Learning — complete | The agreed topic-level curriculum and practical exercise are authored and reviewed. |
| Implementation — partial | Some related code exists, but the requested capability is not complete. |
| Implemented | Relevant application code is committed; this does not imply adequate testing. |
| Tested | Required tests have run and passed; evidence must be linked. |
| Deployable | Build and runtime/deployment validation have passed in the stated environment. |
| Operationally validated | Security, observability, recovery and operational evidence are recorded. |

Every row uses three separate dimensions: **Learning**, **Application**, and **Operations**. "Partial" means only the explicitly linked scope exists. Unlinked topics remain Planned.

## 1. Java 17, JVM and performance

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Java 17 language, OOP, SOLID, generics, records, sealed classes, immutability | Learning — partial | Implementation — partial | Planned | OOP, equality/immutability, strings, exceptions, collections, generics, lambdas and the Java 17 records/sealed/instanceof lesson and lab are authored; SOLID coverage and technical review remain pending. |
| Collections: HashMap internals, ConcurrentHashMap, lists, sets, maps, queues, sorting | Learning — partial | Planned | Planned | Java Lesson 09 and isolated collections lab merged in PR #55; learner practice, profiling and broader concurrent-collection scenarios remain pending. |
| Exceptions, streams, Optional, NIO and large-file processing | Learning — partial | Planned | Planned | Exception design, Stream API/Collectors and Optional lessons/labs are authored; NIO and large-file processing remain planned, and learner practice is pending. |
| Threads, synchronization, locks, AQS, CAS, atomics, deadlocks and race conditions | Planned | Planned | Planned | Add reproducible concurrency labs. |
| JMM, happens-before, visibility, volatile, safe publication and memory barriers | Planned | Planned | Planned | Add concurrency correctness lessons and tests. |
| ExecutorService, Future, CompletableFuture, ForkJoinPool and virtual-thread comparison | Planned | Planned | Planned | Java 17 baseline; later-JDK features are comparison material, not baseline dependencies. |
| Heap, stack, metaspace, class loading, JIT, GC, leaks and OOM | Learning — partial | Planned | Planned | [JVM runtime memory lesson](../learning-academy/java/lesson-03-jvm-runtime-memory.md) reviewed and expanded with class loading/linking/initialization, HotSpot tiered JIT, Java 17 collector context, failure classification and safe diagnostics; isolated heap snapshot/retention labs and JUnit tests authored. JFR/JMH profiling exercises, GC tuning and learner practice remain pending. |
| JFR, JMH, profiling, allocation analysis, thread/heap dumps and GC tuning | Planned | Planned | Planned | Add measurement-led performance labs. |

## 2. Spring ecosystem

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Spring Core, IoC/DI, BeanFactory, ApplicationContext, lifecycle, scopes and post-processors | Planned | Implementation — partial | Planned | Spring Boot skeleton exists; add focused lessons and tests. |
| Boot auto-configuration, starters, profiles and external configuration | Planned | Implementation — partial | Planned | Existing Maven/Spring Boot skeleton; document configuration and startup behaviour. |
| Spring MVC, DispatcherServlet, filters, interceptors and request lifecycle | Learning — partial | Implementation — partial | Planned | [HTTP security lesson](../learning-academy/spring/lesson-02-http-security-filter-interceptor.md); correlation filter, security-header interceptor and MockMvc tests exist. Runtime HTTP/deployment validation remains pending. |
| AOP, JDK proxies, CGLIB and self-invocation | Planned | Planned | Planned | Add proxy behaviour lesson and executable examples. |
| Spring Security, OAuth2, OIDC, JWT, MFA and authorization | Learning — partial | Implementation — partial | Planned | [HTTP security lesson](../learning-academy/spring/lesson-02-http-security-filter-interceptor.md); JWT resource server, issuer/audience validation and transfer scope are implemented. MFA, RBAC/ABAC and external identity-provider validation remain pending. |
| Transactions, validation, exception handling, Spring JDBC and Spring Data | Planned | Planned | Planned | Add transaction-boundary and persistence implementation. |
| Actuator, health, Micrometer and WebClient/REST clients | Learning — partial | Implementation — partial | Planned | Context health smoke test exists; HTTP endpoint/runtime and metrics validation remain pending. |
| Webhooks and asynchronous processing | Learning — partial | Implementation — partial | Planned | [Webhook lesson](../learning-academy/spring/lesson-01-webhooks.md) plus HMAC-SHA256 signing/verification foundation in merged [PR #18](https://github.com/nktmane8/enterprise-banking-platform/pull/18); exact-head CI passed. Durable delivery, event-ID replay prevention, key rotation and endpoint security remain pending. |
| Spring AI | Planned | Planned | Planned | Add model integration, structured output, RAG and tool-use lessons. |

## 3. Microservices and distributed architecture

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Monolith, modular monolith, SOA, microservices and service boundaries | Planned | Planned | Planned | Design service decomposition from banking bounded contexts; do not split services without an ADR. |
| DDD, bounded contexts, aggregates, domain events and context mapping | Planned | Implementation — partial | Planned | Account, ledger and transfer domain foundations exist; add context map and boundary tests. |
| REST, gRPC and asynchronous service communication | Planned | Planned | Planned | Add contracts, examples and decision records. |
| API Gateway, service discovery, load balancing and service mesh | Planned | Planned | Planned | Add HLD/LLD and deployment labs. |
| Timeout, retry, circuit breaker, bulkhead, rate limiting and backpressure | Learning — partial | Planned | Planned | Production scenario playbook exists; executable resilience labs remain pending. |
| Saga, Outbox, Inbox, eventual consistency and distributed transactions | Planned | Planned | Planned | Immediate priority after durable transfer persistence. |
| Database-per-service, CQRS, event sourcing and schema evolution | Planned | Planned | Planned | Compare applicability to ledger, transaction history and reporting. |
| Service-to-service identity, OAuth2, mTLS and Zero Trust | Planned | Planned | Planned | Threat model and secured service-call lab pending. |
| Tracing, service health, deployment, scaling and backward compatibility | Planned | Planned | Planned | Add OpenTelemetry and versioned contract exercises. |

## 4. HLD, LLD and system design

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Functional/non-functional requirements and API/domain modelling | Planned | Implementation — partial | Planned | Existing domain models; formal requirements and traceability are needed per feature. |
| TPS/QPS, storage, bandwidth, concurrency and capacity estimation | Planned | Planned | Planned | Add worked estimates and measured synthetic workloads. |
| Availability, scalability, reliability, fault tolerance and horizontal/vertical scaling | Learning — partial | Planned | Planned | Production scenarios are documented; design and implementation labs pending. |
| Load balancers, gateways, database selection, partitioning, sharding and replication | Planned | Planned | Planned | Add architecture exercises and ADRs. |
| Caching, sync/async communication, CAP and PACELC | Planned | Planned | Planned | Add trade-off driven system design lessons. |
| Distributed locks, leader election and consensus fundamentals | Planned | Planned | Planned | Add failure and fencing-token exercises. |
| Rate limiting, admission control, multi-region, DR, RTO and RPO | Planned | Planned | Planned | Add capacity, failover and recovery evidence. |
| Context/container/component/deployment, sequence, state and ER diagrams | Learning — partial | Implementation — partial | Planned | Existing architecture principles and ADRs; expand diagrams per feature. |
| Design exercises: payments, UPI-like transfers, ledger, notifications, rewards and commerce | Planned | Implementation — partial | Planned | Use the integrated banking application as the recurring case study. |

## 5. SQL and database engineering

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| SQL joins, CTEs, window functions, subqueries and aggregation | Planned | Planned | Planned | Add PostgreSQL practical query set. |
| PostgreSQL ACID, MVCC, WAL, indexes and execution plans | Learning — partial | Implementation — partial | Planned | PostgreSQL-backed idempotency reservation and Testcontainers verification are implemented; broader persistence and query tuning remain pending. |
| Transactions, isolation, locks, deadlocks and optimistic/pessimistic concurrency | Learning — partial | Implementation — partial | Planned | Durable transfer lifecycle merged in PR #17. PR #19 adds immutable-snapshot validation and PostgreSQL 16 Testcontainers coverage; CI #50453158080 passed 106 tests. Transactional coordination and account-level debit concurrency remain pending. |
| Partitioning, replication, connection pools and query tuning | Planned | Planned | Planned | Add measured query and capacity labs. |
| JPA specification, entity lifecycle, persistence context, dirty checking and flush | Planned | Planned | Planned | Add persistence lesson and examples. |
| Hibernate fetching, N+1, batching and L1/L2 cache | Planned | Planned | Planned | Add query-count and performance tests. |
| JDBC prepared statements, batching and transaction control | Learning — partial | Implementation — partial | Planned | Transfer lifecycle and idempotency JDBC repositories use prepared statements; PostgreSQL transaction validation remains pending. |
| jOOQ type-safe SQL and complex queries | Planned | Planned | Planned | Compare with JDBC and JPA/Hibernate through ADR. |
| Liquibase migrations, rollback and expand/contract compatibility | Learning — partial | Implementation — partial | Planned | Idempotency and transfer-lifecycle H2 migrations exist; PostgreSQL rollback and expand/contract validation remain pending. |
| MongoDB, DynamoDB, OpenSearch and PostgreSQL full-text search | Planned | Planned | Planned | Select only where justified by workload and ADR. |
| Banking data integrity, concurrent debits, ledger, reconciliation and history | Planned | Implementation — partial | Planned | In-memory ledger foundation exists; durable constraints and persistence are pending. |

## 6. Redis and caching

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Redis architecture and strings, hashes, lists, sets, sorted sets and streams | Planned | Planned | Planned | Redis not yet integrated. |
| Cache-aside, read-through, write-through and write-behind | Planned | Planned | Planned | Add workload-driven pattern selection. |
| TTL, eviction, memory and invalidation/consistency | Planned | Planned | Planned | Add cache lifecycle labs. |
| Stampede, penetration, avalanche and hot keys | Planned | Planned | Planned | Add failure simulations and mitigations. |
| Partitioning, Sentinel, Cluster, replication and persistence | Planned | Planned | Planned | Add topology and failure trade-offs. |
| Distributed locks, leases and fencing tokens | Planned | Planned | Planned | Demonstrate why lease expiry alone is insufficient. |
| Rate limiting, counters, fallback and Redis outage behaviour | Planned | Planned | Planned | Add resilience and load tests. |
| Caffeine versus Redis and cache observability | Planned | Planned | Planned | Add local/distributed cache comparison. |
| Banking cache use cases and financial safety | Planned | Planned | Planned | Profile/catalogue/beneficiary/read caching; cached balances must never authorize debits. |

## 7. Messaging and communication

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Kafka topics, partitions, offsets, groups, rebalancing, ordering and retention | Planned | Planned | Planned | Add transfer-event and consumer recovery lab. |
| RabbitMQ exchanges, queues, bindings, routing, acknowledgements and DLQ | Planned | Planned | Planned | Add competing-consumer and retry lab. |
| JMS API, destinations, sessions, producers, consumers and transactions | Planned | Planned | Planned | Teach JMS as an API/specification, not a broker. |
| SQS/SNS, FIFO, visibility timeout and DLQ; EventBridge | Learning — partial | Planned | Planned | [AWS Lambda lesson](../learning-academy/aws/lesson-01-lambda-serverless.md); executable labs pending. |
| REST HTTP semantics, status/error contracts, versioning, pagination and idempotency | Learning — partial | Implementation — partial | Planned | [Internal transfer REST API lesson](../learning-academy/banking-financial-services/10-internal-transfer-rest-api.md); transfer HTTP API, validation, replay and error contract exist. Pagination and OpenAPI/contract testing remain pending. |
| gRPC, Protobuf, unary/streaming, deadlines and interceptors | Planned | Planned | Planned | Add service-to-service lab. |
| SOAP, WSDL, XSD, envelopes, faults and WS-Security | Planned | Planned | Planned | Add interoperability lesson and mock service. |
| Webhooks, signatures, retries and replay defence | Learning — partial | Implementation — partial | Planned | HMAC signature utility in open PR #18; synchronized CI #50452740027 passed. Timestamp freshness is implemented, but durable event-ID deduplication, delivery retries, key rotation and endpoint controls remain pending. |
| Outbox, Inbox, CDC/Debezium, Saga and delivery semantics | Planned | Planned | Planned | Add durable event workflow and duplicate protection. |
| Schema Registry, backpressure, retries, DLQ and replay | Planned | Planned | Planned | Add compatibility and operational recovery exercises. |

## 8. React and frontend engineering

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| HTML, CSS, JavaScript and TypeScript | Planned | Planned | Planned | Frontend application not yet present. |
| React components, JSX, props, state and hooks | Planned | Planned | Planned | Add frontend foundation. |
| Context/state management, React Router and component architecture | Planned | Planned | Planned | Add navigation and state design. |
| Forms, validation and API integration | Planned | Planned | Planned | Add transfer and beneficiary forms against simulated APIs. |
| Authentication, authorization and token handling | Planned | Planned | Planned | Align with backend security and safe token storage. |
| Loading, error, empty states, responsive design and accessibility | Planned | Planned | Planned | Include in each screen acceptance criteria. |
| Performance, lazy loading and design systems | Planned | Planned | Planned | Add profiling and component reuse. |
| XSS, CSRF, CSP and CORS | Planned | Planned | Planned | Add frontend threat model and security tests. |
| React Testing Library and Playwright | Planned | Planned | Planned | UI component and E2E stages follow backend/API gates. |
| Banking UI: login, dashboard, accounts, transfers, history, BBPS, cards, rewards and orders | Planned | Planned | Planned | Build one integrated user journey, not isolated mock screens. |

## 9. Testing and quality engineering

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| JUnit 5 and Mockito unit tests | Learning — partial | Tested — partial | Planned | Existing domain tests and Java 17 CI; expand per feature. |
| Spring Boot Test and Testcontainers integration tests | Learning — partial | Implementation — partial | Planned | Six PostgreSQL 16 Testcontainers idempotency scenarios passed in CI run #50450684843 (88 total tests); final PR head validation and broader ledger integration remain pending. |
| Black-box and white-box testing | Planned | Planned | Planned | Add test design and coverage strategy. |
| API testing with REST Assured and MockMvc | Planned | Planned | Planned | HTTP application layer pending. |
| React component tests and Playwright UI E2E | Planned | Planned | Planned | Frontend pending. |
| Regression and contract testing | Planned | Planned | Planned | Add API/event compatibility checks. |
| Performance testing with k6 and Gatling | Planned | Planned | Planned | Add baselines and load profiles. |
| Security testing with OWASP ZAP and dependency scanning | Planned | Planned | Planned | Add automated security gates. |
| JaCoCo, SonarQube, mutation testing and test pyramid | Planned | Planned | Planned | Define quality thresholds; distinguish line/branch/business-rule coverage. |
| Concurrency, rollback, duplicate delivery and financial invariant testing | Planned | Implementation — partial | Planned | Domain unit tests exist; persistence and multi-thread/multi-instance tests pending. |

**Mandatory test progression:** Unit → Integration → Black-box → White-box → API → UI component → UI automation/E2E → Regression → Performance → Security. Do not bypass the unit-test gate.

## 10. Docker, Kubernetes and platform engineering

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Dockerfiles, images, containers, multi-stage builds, volumes, networks and Compose | Planned | Planned | Planned | Containerize the integrated application. |
| Health checks, non-root runtime and image security | Planned | Planned | Planned | Add hardened image validation. |
| Kubernetes pods, deployments, services, ingress and Gateway API | Planned | Planned | Planned | Add local cluster deployment. |
| ConfigMaps, Secrets, RBAC, probes, resources, HPA and PDB | Planned | Planned | Planned | Add operational configuration and failure drills. |
| StatefulSets, Jobs, storage, networking and policies | Planned | Planned | Planned | Add only where workload requires them. |
| Helm, rollout, rollback and troubleshooting | Planned | Planned | Planned | Add release runbooks. |
| Linux, shell, networking, certificates and troubleshooting | Planned | Planned | Planned | Add practical operator exercises. |

## 11. Cloud, on-prem and infrastructure as code

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| AWS EC2, Lambda, ECS, EKS, Fargate, API Gateway and ALB/NLB | Learning — partial | Planned | Planned | Lambda/serverless lesson exists; executable lab and deployment pending. |
| AWS VPC, IAM, S3, RDS/Aurora, DynamoDB and ElastiCache | Learning — partial | Planned | Planned | Expand service-specific lessons and least-privilege labs. |
| AWS SQS, SNS, EventBridge, MSK and Step Functions | Learning — partial | Planned | Planned | Conceptual coverage in Lambda lesson; executable labs pending. |
| AWS KMS, Secrets Manager, CloudWatch, X-Ray and CloudTrail | Learning — partial | Planned | Planned | Add security/observability implementation. |
| Azure AKS, ACR, VNet, Entra ID, PostgreSQL, Redis and Blob | Planned | Planned | Planned | Azure curriculum and deployment pending. |
| Azure Service Bus, Event Hubs, API Management, Key Vault and Monitor | Planned | Planned | Planned | Add service mapping and comparison ADRs. |
| On-prem Linux, networking, load balancers, storage, certificates, HA and DR | Planned | Planned | Planned | Add reference deployment and runbooks. |
| Terraform and infrastructure as code | Planned | Planned | Planned | Add reusable, reviewable infrastructure definitions. |

## 12. CI/CD and developer workflow

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Git branching, rebase, merge, conflict resolution and review | Learning — partial | Implemented — partial | Planned | [Parallel branch workflow](engineering/PARALLEL_BRANCH_WORKFLOW.md); expand hands-on labs. |
| Maven/Gradle, build reproducibility and dependency management | Planned | Implementation — partial | Planned | Maven build exists; advanced dependency and reproducibility lessons pending. |
| GitHub Actions build/test pipeline | Learning — partial | Implemented — partial | Tested — partial | Java 17 CI exists; add quality/security/artifact/deployment stages. |
| GitLab CI/CD comparison and pipelines | Planned | Planned | Planned | Teach portable pipeline concepts and provider differences. |
| Artifact promotion, release, rollback and deployment strategies | Planned | Planned | Planned | Add staged release workflow. |

## 13. Security, compliance and fraud controls

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| OWASP Top 10 and API Security Top 10 | Planned | Planned | Planned | Add threat models and security test cases. |
| OAuth2, OIDC, JWT, RBAC, ABAC and MFA | Learning — partial | Implementation — partial | Planned | [HTTP security lesson](../learning-academy/spring/lesson-02-http-security-filter-interceptor.md); JWT issuer/audience validation and scope authorization are implemented. MFA, mature RBAC/ABAC, external IdP integration and deployment testing remain pending. |
| TLS/mTLS, encryption, KMS and secret management | Planned | Planned | Planned | Add key lifecycle and certificate rotation exercises. |
| SQL injection, XSS, CSRF, SSRF and unsafe deserialization | Planned | Planned | Planned | Add secure coding and negative tests. |
| SAST, DAST, SCA, container scanning and secret scanning | Planned | Planned | Planned | Add CI security gates. |
| Zero Trust, threat modelling, audit and data protection | Planned | Planned | Planned | Add trust boundaries and audit evidence. |
| AML, KYC, fraud signals, case workflow and compliance governance | Learning — partial | Planned | Planned | BFS KYC lesson and production AML scenario exist; governed executable case workflow pending. |

## 14. Observability, reliability and operations

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Structured logs, correlation IDs and sensitive-data redaction | Learning — partial | Implementation — partial | Planned | [HTTP security lesson](../learning-academy/spring/lesson-02-http-security-filter-interceptor.md); correlation filter and MDC/audit timing interceptor exist. Centralized structured logs and redaction policy remain pending. |
| Micrometer, Prometheus and Grafana metrics/dashboards | Planned | Planned | Planned | Add service and business metrics. |
| OpenTelemetry distributed tracing | Planned | Planned | Planned | Add trace propagation across synchronous/asynchronous flows. |
| SLI, SLO, SLA and error budgets | Planned | Planned | Planned | Define service-level objectives and alert policies. |
| Incident response, RCA, runbooks and change management | Learning — partial | Planned | Planned | Production scenario playbook exists; operational runbooks pending. |
| Resilience, chaos engineering, backup/restore and disaster recovery | Planned | Planned | Planned | Add controlled failure and recovery evidence. |
| Capacity, latency, saturation and cost monitoring | Planned | Planned | Planned | Add load tests and measured capacity reports. |

## 15. Data Structures and Algorithms (Java 17)

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Complexity, arrays, strings, linked lists, stacks and queues | Planned | Planned | Planned | Build sequential Java 17 lessons and tested exercises. |
| Hash maps/sets, sorting and searching | Planned | Planned | Planned | Include internal working and complexity. |
| Trees, heaps, tries and graph representations | Learning — partial | Planned | Planned | BFS and DFS lessons exist; expand structures and use cases. |
| BFS, DFS, shortest paths and graph algorithms | Learning — partial | Planned | Planned | Existing BFS/DFS lessons; add shortest path and weighted graph topics. |
| Recursion, backtracking, greedy and dynamic programming | Planned | Planned | Planned | Add progressively difficult interview problems. |
| Coding practice, optimized solutions, edge cases and tests | Learning — partial | Planned | Planned | [DSA pattern/formula reference](../learning-academy/dsa/coding-patterns-and-formula-reference.md) maps coding tasks 1–36 and expected patterns; executable DSA labs and systematic tests remain pending. |

## 16. Banking and Financial Services

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Banking foundations, ecosystem, products and payment rails | Learning — partial | Planned | Planned | [BFS curriculum](../learning-academy/banking-financial-services/README.md) and foundation lesson. |
| Customer onboarding, KYC/CDD/EDD and compliance workflow | Learning — partial | Planned | Planned | KYC lesson exists; executable workflow pending. |
| Accounts, deposits, lending and repayment | Planned | Planned | Planned | Add product lifecycle and accounting exercises. |
| Payments, settlement, cards, acquiring and BBPS | Learning — partial | Implementation — partial | Planned | Transfer domain foundations exist; payment execution and BBPS simulator pending. |
| Ledger, accounting, treasury and reconciliation | Learning — partial | Implementation — partial | Planned | Double-entry journal and chart-of-accounts domain (`LedgerAccount`, categories, normal balance and lifecycle) added in PR #15; persistence, transactional posting and reconciliation remain pending. |
| Wealth, insurance, pensions and adjacent services | Planned | Planned | Planned | Add BFS lessons and boundaries. |
| Fraud, AML, risk, governance and audit | Learning — partial | Planned | Planned | AML scenario and KYC learning exist; workflows pending. |

## 17. AI engineering and agentic systems

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| LLM fundamentals, inference, context windows and model selection | Planned | Planned | Planned | Add AI engineering foundation. |
| Spring AI integration, prompts, structured output and tool calling | Planned | Planned | Planned | Java/Spring implementation pending. |
| Embeddings, vector databases, retrieval and RAG | Planned | Planned | Planned | Add evaluation-backed knowledge retrieval. |
| MCP, agents, workflows and human approval | Planned | Planned | Planned | Add safe tool boundaries and audited workflows. |
| Document intelligence and banking knowledge base | Planned | Planned | Planned | Use synthetic documents only. |
| Prompt injection, data leakage, evaluation, governance and AI audit | Planned | Planned | Planned | Add threat model, evaluation suite and controls before deployment. |

## 18. Engineering leadership and interview preparation

| Topic | Learning | Application | Operations | Evidence / next scope |
|---|---|---|---|---|
| Design patterns, SOLID, DDD and maintainable architecture | Learning — partial | Implementation — partial | Planned | Existing domain foundation; add pattern selection and trade-offs. |
| ADRs, technical documentation and architecture communication | Learning — partial | Implemented — partial | Planned | Existing ADR and architecture documentation; standardize per feature. |
| Confidence, ownership, accountability and decision-making | Planned | Planned | Planned | Practise defending architecture choices, taking ownership and communicating uncertainty. See [Leadership & Communication track](../learning-academy/engineering-leadership/README.md). |
| Speech clarity, structured explanations and concise technical communication | Learning — partial | Planned | Planned | Lesson 03 authored with PREP/BLUF/SBAR/FACT, audience adaptation, a 60-second production scenario and evaluation rubric; learner practice pending. |
| Voice impact, articulation, pace, pauses and presentation presence | Planned | Planned | Planned | Add recorded presentation drills, meeting facilitation and architecture-review exercises. |
| Focus, prioritisation, stress management and emotional regulation | Planned | Planned | Planned | Practise prioritisation under delivery pressure, incident composure and sustainable execution. |
| Active listening, stakeholder alignment and influencing without authority | Planned | Planned | Planned | Add disagreement, negotiation, dependency and cross-team alignment scenarios. |
| Conflict resolution, mentoring, delegation and coaching | Planned | Planned | Planned | Add feedback, mentoring plans, delegation and difficult-conversation exercises. |
| Production incident leadership and executive updates | Planned | Planned | Planned | Simulate incident command, impact summaries, decision logs, recovery updates and post-incident reviews. |
| Code reviews, mentoring, technical leadership and delivery planning | Planned | Planned | Planned | Add review checklists and engineering decision exercises. |
| Senior/Staff/Principal interview system design and production scenarios | Learning — partial | Planned | Planned | Production scenario playbook exists; add structured design exercises and mock interviews. |

## 19. Full-stack banking application journeys

These are integration outcomes, not standalone technology checkboxes.

| Journey | Required skill composition | Application status |
|---|---|---|
| Login and customer dashboard | React/TypeScript, API, Spring Security, identity, account read model, observability | Planned |
| Account and beneficiary management | React forms, REST, Java domain, SQL constraints, audit | Planned |
| Fund transfer | React → API/security → Java/Spring → PostgreSQL/ledger → idempotency/outbox → Kafka/consumer → safe Redis read cache → traces/metrics | Implementation — partial: transfer request and lifecycle domain only |
| Bill payment (BBPS simulator) | API orchestration, simulated provider, idempotency, UNKNOWN outcomes, reconciliation, webhook/events | Planned |
| Rewards and offers | Rules, points ledger, expiry/reversal, Redis read optimisation, event processing | Planned |
| Catalogue, cart and orders | React, SQL/search, inventory concurrency, payment saga, messaging | Planned |
| AML/fraud case management | Rules/signals, durable cases, audit, access control and human decisions | Planned |
| Operations console | Metrics, tracing, DLQ/replay governance, reconciliation and runbooks | Planned |

## 20. Governance and update rules

1. Add a row for every newly requested skill; do not silently drop requested technologies.
2. Keep Learning, Application and Operations statuses independent.
3. Link each non-Planned status to a real lesson, source file, merged PR, test run or operational evidence.
4. Mark a lesson complete only when its concepts, practical exercise, banking mapping, tests, failure handling, trade-offs and interview questions are covered.
5. Mark application functionality implemented only when code is committed; tested only when tests actually pass.
6. Mark deployable only after runtime/deployment validation; operationally validated only with security, observability and recovery evidence.
7. Record technology selection and alternatives in an ADR; do not add tools merely to demonstrate them.
8. Keep Java 17 as the baseline. Later Java versions may be discussed comparatively without changing the build baseline.
9. Keep BFS as Banking and Financial Services; DSA is a separate track.
10. Update this matrix, the Project Tracker, Project Progress and Academy navigation in the same documentation PR.

## Immediate next implementation priorities

1. Complete PostgreSQL Testcontainers verification of the durable idempotency reservation; then implement transactional transfer persistence.
2. Transactional ledger posting and concurrent overspending protection.
3. Database constraints and append-only ledger enforcement.
4. Transactional outbox/inbox and duplicate event handling.
5. Executable messaging and consumer recovery scenarios.
6. React + TypeScript application foundation after backend API contracts are defined.
7. Redis caching with explicit consistency and failure policy.
8. Complete the curriculum lessons in dependency order, keeping learning separate from implementation status.
