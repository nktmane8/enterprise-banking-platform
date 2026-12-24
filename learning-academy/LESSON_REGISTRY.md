# Canonical Academy Lesson Registry

> **Week 2 deliverable · Snapshot: 2026-12-21.** This registry assigns stable concept IDs, identifies one canonical lesson location, records prerequisite edges and distinguishes authored material from placeholders. It is an inventory and dependency contract—not a claim that a lesson has been technically reviewed, studied, implemented or mastered.

## Authority and ownership

- This file is the source of truth for **lesson identity, canonical path, prerequisite IDs and lesson-material state**.
- [Connected Concept Learning Path](CONCEPT_DEPENDENCY_MAP.md) explains the teaching rationale and high-level progression.
- [Sequential curriculum index](curriculum/README.md) is the learner-facing ordered browse view; it does not override IDs or prerequisite edges here.
- Existing authored lessons outside the curriculum remain canonical anchors. Curriculum entries that cover the same concept link to those anchors rather than creating duplicate explanations.
- `docs/TECHNICAL_SKILLS_MATRIX.md` remains the source of truth for skill-family coverage; lesson existence does not change its learning, implementation, verification or operations status.

## Registry rules

1. **IDs are permanent.** Do not recycle or renumber an ID when a title, file name or track changes. Add an alias or supersession note instead.
2. **One concept, one canonical explanation.** A lesson may link to other lessons, but duplicated definitions and competing canonical versions are not allowed.
3. **Prerequisites are explicit.** Every prerequisite must reference an existing ID. Add an edge only when the learner needs that knowledge; do not create arbitrary serial ordering.
4. **No hidden prerequisite gaps.** If a prerequisite lesson is missing, record the gap and keep the dependent lesson blocked from being called learner-ready.
5. **Material state is not mastery.** Authored means content exists; it does not mean technically reviewed, runnable, tested or completed by a learner.
6. **Application evidence is separate.** Add source/test paths only when they exist and have been inspected. Planned or illustrative implementations must be labelled.
7. **Track sequence is not the whole graph.** Cross-track prerequisites are included where the concept chain requires them. The dependency map explains the wider reasoning.

## Material-state vocabulary

- **Placeholder — not authored:** a short curriculum stub; no substantial lesson content exists.
- **Authored — technical review pending:** substantial content exists, but this registry does not certify correctness, source quality, runnable examples or review.
- **Reviewed:** a named technical review has checked claims, version scope, prerequisites, links and examples.
- **Verified:** required examples/tests/commands have been executed and evidence recorded.
- **Learner completed:** a learner has passed the relevant exercises and explanation/design checks.

Do not collapse these states into a single "complete" flag.

## Existing canonical authored lessons

These are the current authored lesson anchors outside the sequential curriculum. They are registered first so future curriculum work can link to them rather than duplicating them. All are marked review-pending until each receives a documented technical review.

| Stable ID | Concept | Direct prerequisites | Canonical path | Material state | Curriculum mapping |
|---|---|---|---|---|---|
| `JAVA-MONEY-01` | Money and currency precision | JAVA-OOP-01 | [lesson](java/lesson-01-money-and-currency.md) | Authored — technical review pending | — |
| `JAVA-ACCOUNT-01` | Account lifecycle | BFS-FOUNDATION-01; JAVA-OOP-01 | [lesson](java/lesson-02-account-lifecycle.md) | Authored — technical review pending | — |
| `JAVA-JVM-01` | JVM runtime memory, class loading and JIT | JAVA-OOP-01 | [lesson](java/lesson-03-jvm-runtime-memory.md) | Reviewed — executable Java 17 lab added; CI pending | — |
| `JAVA-CONFIG-01` | Java configuration fundamentals | JAVA-OOP-01 | [lesson](java/lesson-04-java-configuration-fundamentals.md) | Authored — technical review pending | — |
| `JAVA-OOP-01` | Java 17 OOP fundamentals | — | [lesson](java/lesson-05-java-oop-fundamentals.md) | Authored — technical review pending | — |
| `JAVA-EQUALS-01` | Equals, hashCode and immutability | JAVA-OOP-01 | [lesson](java/lesson-06-equals-hashcode-immutability.md) | Authored — technical review pending | — |
| `JAVA-STRING-01` | Strings, String Pool and Unicode | JAVA-OOP-01 | [lesson](java/lesson-07-strings-string-pool-unicode.md) | Authored — technical review pending | — |
| `JAVA-EXCEPTION-01` | Exceptions and error design | JAVA-OOP-01 | [lesson](java/lesson-08-exceptions-error-design.md) | Authored — technical review pending | CURR-JAVA17-02 |
| `JAVA-COLLECTIONS-01` | Collections Framework internals | JAVA-EQUALS-01; JAVA-GENERICS-01 | [lesson](java/lesson-09-collections-framework-internals.md) | Authored — technical review pending | CURR-JAVA17-01 |
| `JAVA-GENERICS-01` | Generics and type erasure | JAVA-OOP-01 | [lesson](java/lesson-10-generics-type-erasure.md) | Authored — technical review pending | — |
| `JAVA-LAMBDA-01` | Lambdas and functional interfaces | JAVA-GENERICS-01; JAVA-EXCEPTION-01 | [lesson](java/lesson-11-lambdas-functional-interfaces.md) | Authored — technical review pending | CURR-JAVA17-02 |
| `JAVA-STREAMS-01` | Stream API and collectors | JAVA-LAMBDA-01; JAVA-COLLECTIONS-01 | [lesson](java/lesson-12-stream-api-collectors.md) | Authored — technical review pending | CURR-JAVA17-02 |
| `JAVA-OPTIONAL-01` | Optional and null safety | JAVA-EXCEPTION-01; JAVA-GENERICS-01 | [lesson](java/lesson-13-optional-and-null-safety.md) | Authored — technical review pending | CURR-JAVA17-02 |
| `JAVA-RECORDS-01` | Java 17 records, sealed types and instanceof pattern matching | JAVA-OOP-01; JAVA-EQUALS-01; JAVA-GENERICS-01 | [lesson](java/lesson-14-records-sealed-classes-pattern-matching.md) | Authored — technical review pending | GAP-JAVA17-ADVANCED-LANGUAGE-01 |
| `BFS-FOUNDATION-01` | Banking foundations | — | [lesson](banking-financial-services/01-banking-foundations.md) | Authored — technical review pending | CURR-BFS-01 |
| `BFS-KYC-01` | Customer onboarding and KYC | BFS-FOUNDATION-01 | [lesson](banking-financial-services/02-customer-onboarding-and-kyc.md) | Authored — technical review pending | — |
| `BFS-IDEMPOTENCY-01` | Transfer idempotency foundations | BFS-FOUNDATION-01; JAVA-EQUALS-01 | [lesson](banking-financial-services/03-transfer-idempotency-foundations.md) | Authored — technical review pending | — |
| `BFS-LIFECYCLE-01` | Transfer lifecycle and payment outcomes | BFS-IDEMPOTENCY-01 | [lesson](banking-financial-services/04-transfer-lifecycle-and-payment-outcomes.md) | Authored — technical review pending | — |
| `BFS-LEDGER-01` | Chart of accounts and ledger posting | BFS-FOUNDATION-01; JAVA-MONEY-01 | [lesson](banking-financial-services/05-chart-of-accounts-and-ledger-posting.md) | Authored — technical review pending | CURR-SQL-07 |
| `BFS-DURABLE-01` | Durable transfer lifecycle persistence | BFS-LIFECYCLE-01; CURR-SQL-01 | [lesson](banking-financial-services/06-durable-transfer-lifecycle.md) | Authored — technical review pending | CURR-SPRING-04 |
| `BFS-APPEND-ONLY-01` | Append-only ledger persistence | BFS-LEDGER-01; CURR-SQL-01 | [lesson](banking-financial-services/07-append-only-ledger-persistence.md) | Authored — technical review pending | — |
| `BFS-ATOMIC-01` | Atomic internal transfer orchestration | BFS-DURABLE-01; BFS-APPEND-ONLY-01; CURR-SPRING-04 | [lesson](banking-financial-services/08-atomic-transfer-orchestration.md) | Authored — technical review pending | CURR-TEST-08 |
| `BFS-OUTBOX-01` | Outbox, inbox and reconciliation | BFS-ATOMIC-01; CURR-MSG-01 | [lesson](banking-financial-services/09-outbox-inbox-reconciliation.md) | Authored — technical review pending | CURR-SQL-07; CURR-MSG-06 |
| `BFS-REST-API-01` | Internal transfer REST API | BFS-ATOMIC-01; SPRING-HTTP-01 | [lesson](banking-financial-services/10-internal-transfer-rest-api.md) | Authored — technical review pending | — |
| `BFS-LEDGER-TRANSACTIONAL-01` | Transactional append-only ledger posting | BFS-LEDGER-01; BFS-ATOMIC-01 | [lesson](banking-financial-services/11-transactional-ledger-posting.md) | Authored — technical review pending | — |
| `BFS-WEBHOOK-CONTRACTS-01` | Webhook subscriptions and event contracts (display lesson 11B; stable ID unchanged) | BFS-OUTBOX-01; SPRING-WEBHOOK-01 | [lesson](banking-financial-services/11-webhook-subscriptions-and-event-contracts.md) | Authored — technical review pending | — |

| `DSA-BFS-01` | Breadth-first search | JAVA-OOP-01 | [lesson](dsa/lesson-01-breadth-first-search.md) | Authored — technical review pending | — |
| `DSA-DFS-01` | Depth-first search | DSA-BFS-01 | [lesson](dsa/lesson-02-depth-first-search.md) | Authored — technical review pending | — |
| `MSG-KAFKA-01` | Kafka outbox, inbox and integration | BFS-OUTBOX-01; JAVA-EXCEPTION-01 | [lesson](messaging/lesson-01-kafka-outbox-inbox-integration.md) | Authored — technical review pending | CURR-MSG-01 |
| `OBS-SLO-01` | Observability, metrics, logs, traces and SLOs | BFS-LIFECYCLE-01; SPRING-HTTP-01 | [lesson](production-engineering/lesson-observability-slos.md) | Authored — technical review pending | CURR-OBS-01 |
| `SPRING-WEBHOOK-01` | Webhooks: design and delivery | BFS-OUTBOX-01; SPRING-HTTP-01 | [lesson](spring/lesson-01-webhooks.md) | Authored — technical review pending | — |
| `SPRING-HTTP-01` | HTTP security, filters, interceptors and JWT resource servers | JAVA-EXCEPTION-01; JAVA-OOP-01 | [lesson](spring/lesson-02-http-security-filter-interceptor.md) | Authored — technical review pending | CURR-SECURITY-01 |
| `AWS-LAMBDA-01` | AWS Lambda and serverless engineering | JAVA-CONFIG-01; OPS-CONFIG-01 | [lesson](aws/lesson-01-lambda-serverless.md) | Authored — technical review pending | — |

## Supporting references (not counted as authored lessons)

These documents support prerequisites and engineering practice but are not counted as standalone technical lessons in the baseline inventory.

| Stable reference ID | Subject | Direct prerequisites | Canonical path | Material state | Curriculum mapping |
|---|---|---|---|---|---|
| `OPS-CONFIG-01` | Deployment and operations: configuration and secrets | JAVA-CONFIG-01; CURR-SECURITY-01 | [supporting guide](deployment-operations/01-configuration-and-secrets.md) | Supporting reference — not a lesson | — |

## Sequential curriculum registry

The snapshot contains **108 curriculum lesson files**: **5 authored lesson files** and **103 placeholders**. The five authored curriculum lessons are in the Engineering Leadership track; the other entries are short placeholders. Counts are based on the current repository tree, not on a previous snapshot.

| Stable ID | Concept / topic | Direct prerequisites | Curriculum path | Material state | Existing canonical material |
|---|---|---|---|---|---|
| `CURR-AI-01` | LLM Fundamentals Inference Context Windows And Model Selection | JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-01-llm-fundamentals-inference-context-windows-and-model-selection.md) | Placeholder — not authored | — |
| `CURR-AI-02` | Spring AI Integration Prompts Structured Output And Tool Calling | CURR-AI-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-02-spring-ai-integration-prompts-structured-output-and-tool-calling.md) | Placeholder — not authored | — |
| `CURR-AI-03` | Embeddings Vector Databases Retrieval And RAG | CURR-AI-02; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-03-embeddings-vector-databases-retrieval-and-rag.md) | Placeholder — not authored | — |
| `CURR-AI-04` | MCP Agents Workflows And Human Approval | CURR-AI-03; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-04-mcp-agents-workflows-and-human-approval.md) | Placeholder — not authored | — |
| `CURR-AI-05` | Document Intelligence And Banking Knowledge Base | CURR-AI-04; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-05-document-intelligence-and-banking-knowledge-base.md) | Placeholder — not authored | — |
| `CURR-AI-06` | Prompt Injection Data Leakage Evaluation Governance And AI Audit | CURR-AI-05; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/ai-engineering-and-agentic-systems/lesson-06-prompt-injection-data-leakage-evaluation-governance-and-ai-audit.md) | Placeholder — not authored | — |
| `CURR-BFS-01` | Accounts Deposits Lending And Repayment | BFS-FOUNDATION-01 | [curriculum file](curriculum/banking-and-financial-services/lesson-01-accounts-deposits-lending-and-repayment.md) | Placeholder — not authored | — |
| `CURR-BFS-02` | Wealth Insurance Pensions And Adjacent Services | CURR-BFS-01; BFS-FOUNDATION-01 | [curriculum file](curriculum/banking-and-financial-services/lesson-02-wealth-insurance-pensions-and-adjacent-services.md) | Placeholder — not authored | — |
| `CURR-CICD-01` | Maven Gradle Build Reproducibility And Dependency Management | JAVA-CONFIG-01 | [curriculum file](curriculum/ci-cd-and-developer-workflow/lesson-01-maven-gradle-build-reproducibility-and-dependency-management.md) | Placeholder — not authored | — |
| `CURR-CICD-02` | Gitlab CI CD Comparison And Pipelines | CURR-CICD-01; JAVA-CONFIG-01 | [curriculum file](curriculum/ci-cd-and-developer-workflow/lesson-02-gitlab-ci-cd-comparison-and-pipelines.md) | Placeholder — not authored | — |
| `CURR-CICD-03` | Artifact Promotion Release Rollback And Deployment Strategies | CURR-CICD-02; JAVA-CONFIG-01 | [curriculum file](curriculum/ci-cd-and-developer-workflow/lesson-03-artifact-promotion-release-rollback-and-deployment-strategies.md) | Placeholder — not authored | — |
| `CURR-CLOUD-01` | Azure AKS ACR VNet Entra Id Postgresql Redis And Blob | OPS-CONFIG-01 | [curriculum file](curriculum/cloud-on-prem-and-infrastructure-as-code/lesson-01-azure-aks-acr-vnet-entra-id-postgresql-redis-and-blob.md) | Placeholder — not authored | — |
| `CURR-CLOUD-02` | Azure Service Bus Event Hubs API Management Key Vault And Monitor | CURR-CLOUD-01; OPS-CONFIG-01 | [curriculum file](curriculum/cloud-on-prem-and-infrastructure-as-code/lesson-02-azure-service-bus-event-hubs-api-management-key-vault-and-monitor.md) | Placeholder — not authored | — |
| `CURR-CLOUD-03` | On Prem Linux Networking Load Balancers Storage Certificates HA And DR | CURR-CLOUD-02; OPS-CONFIG-01 | [curriculum file](curriculum/cloud-on-prem-and-infrastructure-as-code/lesson-03-on-prem-linux-networking-load-balancers-storage-certificates-ha-and-dr.md) | Placeholder — not authored | — |
| `CURR-CLOUD-04` | Terraform And Infrastructure As Code | CURR-CLOUD-03; OPS-CONFIG-01 | [curriculum file](curriculum/cloud-on-prem-and-infrastructure-as-code/lesson-04-terraform-and-infrastructure-as-code.md) | Placeholder — not authored | — |
| `CURR-DSA-01` | Complexity Arrays Strings Linked Lists Stacks And Queues | JAVA-OOP-01 | [curriculum file](curriculum/data-structures-and-algorithms-java-17/lesson-01-complexity-arrays-strings-linked-lists-stacks-and-queues.md) | Placeholder — not authored | — |
| `CURR-DSA-02` | Hash Maps Sets Sorting And Searching | CURR-DSA-01; JAVA-OOP-01 | [curriculum file](curriculum/data-structures-and-algorithms-java-17/lesson-02-hash-maps-sets-sorting-and-searching.md) | Placeholder — not authored | — |
| `CURR-DSA-03` | Recursion Backtracking Greedy And Dynamic Programming | CURR-DSA-02; JAVA-OOP-01 | [curriculum file](curriculum/data-structures-and-algorithms-java-17/lesson-03-recursion-backtracking-greedy-and-dynamic-programming.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-01` | Dockerfiles Images Containers Multi Stage Builds Volumes Networks And Compose | OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-01-dockerfiles-images-containers-multi-stage-builds-volumes-networks-and-compose.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-02` | Health Checks Non Root Runtime And Image Security | CURR-PLATFORM-01; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-02-health-checks-non-root-runtime-and-image-security.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-03` | Kubernetes Pods Deployments Services Ingress And Gateway API | CURR-PLATFORM-02; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-03-kubernetes-pods-deployments-services-ingress-and-gateway-api.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-04` | Configmaps Secrets Rbac Probes Resources HPA And PDB | CURR-PLATFORM-03; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-04-configmaps-secrets-rbac-probes-resources-hpa-and-pdb.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-05` | Statefulsets Jobs Storage Networking And Policies | CURR-PLATFORM-04; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-05-statefulsets-jobs-storage-networking-and-policies.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-06` | Helm Rollout Rollback And Troubleshooting | CURR-PLATFORM-05; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-06-helm-rollout-rollback-and-troubleshooting.md) | Placeholder — not authored | — |
| `CURR-PLATFORM-07` | Linux Shell Networking Certificates And Troubleshooting | CURR-PLATFORM-06; OPS-CONFIG-01 | [curriculum file](curriculum/docker-kubernetes-and-platform-engineering/lesson-07-linux-shell-networking-certificates-and-troubleshooting.md) | Placeholder — not authored | — |
| `CURR-LEAD-01` | Code Reviews Mentoring Technical Leadership And Delivery Planning | JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-01-code-reviews-mentoring-technical-leadership-and-delivery-planning.md) | Placeholder — not authored | — |
| `CURR-LEAD-02` | Confidence Ownership Focus And Stress Management | CURR-LEAD-01; JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-02-confidence-ownership-focus-and-stress-management.md) | Authored — technical review pending | — |
| `CURR-LEAD-03` | Speech Clarity And Structured Technical Communication | CURR-LEAD-02; JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-03-speech-clarity-and-structured-technical-communication.md) | Authored — technical review pending | — |
| `CURR-LEAD-04` | Voice Impact Executive Presence And Presentations | CURR-LEAD-03; JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-04-voice-impact-executive-presence-and-presentations.md) | Authored — technical review pending | — |
| `CURR-LEAD-05` | Stakeholder Communication Active Listening And Influencing Without Authority | CURR-LEAD-04; JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-05-stakeholder-communication-active-listening-and-influencing-without-authority.md) | Authored — technical review pending | — |
| `CURR-LEAD-06` | Conflict Resolution Decision Making And Production Incident Leadership | CURR-LEAD-05; JAVA-OOP-01 | [curriculum file](curriculum/engineering-leadership-and-interview-preparation/lesson-06-conflict-resolution-decision-making-and-production-incident-leadership.md) | Authored — technical review pending | — |
| `CURR-ARCH-01` | Functional Non Functional Requirements And API Domain Modelling | BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-01-functional-non-functional-requirements-and-api-domain-modelling.md) | Placeholder — not authored | — |
| `CURR-ARCH-02` | TPS QPS Storage Bandwidth Concurrency And Capacity Estimation | CURR-ARCH-01; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-02-tps-qps-storage-bandwidth-concurrency-and-capacity-estimation.md) | Placeholder — not authored | — |
| `CURR-ARCH-03` | Load Balancers Gateways Database Selection Partitioning Sharding And Replication | CURR-ARCH-02; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-03-load-balancers-gateways-database-selection-partitioning-sharding-and-replication.md) | Placeholder — not authored | — |
| `CURR-ARCH-04` | Caching Sync Async Communication CAP And PACELC | CURR-ARCH-03; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-04-caching-sync-async-communication-cap-and-pacelc.md) | Placeholder — not authored | — |
| `CURR-ARCH-05` | Distributed Locks Leader Election And Consensus Fundamentals | CURR-ARCH-04; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-05-distributed-locks-leader-election-and-consensus-fundamentals.md) | Placeholder — not authored | — |
| `CURR-ARCH-06` | Rate Limiting Admission Control Multi Region DR RTO And RPO | CURR-ARCH-05; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-06-rate-limiting-admission-control-multi-region-dr-rto-and-rpo.md) | Placeholder — not authored | — |
| `CURR-ARCH-07` | Design Exercises Payments Upi Like Transfers Ledger Notifications Rewards And Commerce | CURR-ARCH-06; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/hld-lld-and-system-design/lesson-07-design-exercises-payments-upi-like-transfers-ledger-notifications-rewards-and-commerce.md) | Placeholder — not authored | — |
| `CURR-JAVA17-01` | Collections Hashmap Internals Concurrenthashmap Lists Sets Maps Queues Sorting | JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-01-collections-hashmap-internals-concurrenthashmap-lists-sets-maps-queues-sorting.md) | Placeholder — not authored | — |
| `CURR-JAVA17-02` | Exceptions Streams Optional NIO And Large File Processing | CURR-JAVA17-01; JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-02-exceptions-streams-optional-nio-and-large-file-processing.md) | Placeholder — not authored | — |
| `CURR-JAVA17-03` | Threads Synchronization Locks AQS CAS Atomics Deadlocks And Race Conditions | CURR-JAVA17-02; JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-03-threads-synchronization-locks-aqs-cas-atomics-deadlocks-and-race-conditions.md) | Placeholder — not authored | — |
| `CURR-JAVA17-04` | JMM Happens Before Visibility Volatile Safe Publication And Memory Barriers | CURR-JAVA17-03; JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-04-jmm-happens-before-visibility-volatile-safe-publication-and-memory-barriers.md) | Placeholder — not authored | — |
| `CURR-JAVA17-05` | Executorservice Future Completablefuture Forkjoinpool And Virtual Thread Comparison | CURR-JAVA17-04; JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-05-executorservice-future-completablefuture-forkjoinpool-and-virtual-thread-comparison.md) | Placeholder — not authored | — |
| `CURR-JAVA17-06` | JFR JMH Profiling Allocation Analysis Thread Heap Dumps And GC Tuning | CURR-JAVA17-05; JAVA-OOP-01; JAVA-EQUALS-01 | [curriculum file](curriculum/java-17-jvm-and-performance/lesson-06-jfr-jmh-profiling-allocation-analysis-thread-heap-dumps-and-gc-tuning.md) | Placeholder — not authored | — |
| `CURR-MSG-01` | Kafka Topics Partitions Offsets Groups Rebalancing Ordering And Retention | BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-01-kafka-topics-partitions-offsets-groups-rebalancing-ordering-and-retention.md) | Placeholder — not authored | — |
| `CURR-MSG-02` | Rabbitmq Exchanges Queues Bindings Routing Acknowledgements And DLQ | CURR-MSG-01; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-02-rabbitmq-exchanges-queues-bindings-routing-acknowledgements-and-dlq.md) | Placeholder — not authored | — |
| `CURR-MSG-03` | Jms API Destinations Sessions Producers Consumers And Transactions | CURR-MSG-02; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-03-jms-api-destinations-sessions-producers-consumers-and-transactions.md) | Placeholder — not authored | — |
| `CURR-MSG-04` | gRPC Protobuf Unary Streaming Deadlines And Interceptors | CURR-MSG-03; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-04-grpc-protobuf-unary-streaming-deadlines-and-interceptors.md) | Placeholder — not authored | — |
| `CURR-MSG-05` | Soap WSDL XSD Envelopes Faults And Ws Security | CURR-MSG-04; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-05-soap-wsdl-xsd-envelopes-faults-and-ws-security.md) | Placeholder — not authored | — |
| `CURR-MSG-06` | Outbox Inbox CDC Debezium Saga And Delivery Semantics | CURR-MSG-05; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-06-outbox-inbox-cdc-debezium-saga-and-delivery-semantics.md) | Placeholder — not authored | — |
| `CURR-MSG-07` | Schema Registry Backpressure Retries DLQ And Replay | CURR-MSG-06; BFS-IDEMPOTENCY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/messaging-and-communication/lesson-07-schema-registry-backpressure-retries-dlq-and-replay.md) | Placeholder — not authored | — |
| `CURR-MS-01` | Monolith Modular Monolith Soa Microservices And Service Boundaries | BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-01-monolith-modular-monolith-soa-microservices-and-service-boundaries.md) | Placeholder — not authored | — |
| `CURR-MS-02` | DDD Bounded Contexts Aggregates Domain Events And Context Mapping | CURR-MS-01; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-02-ddd-bounded-contexts-aggregates-domain-events-and-context-mapping.md) | Placeholder — not authored | — |
| `CURR-MS-03` | REST gRPC And Asynchronous Service Communication | CURR-MS-02; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-03-rest-grpc-and-asynchronous-service-communication.md) | Placeholder — not authored | — |
| `CURR-MS-04` | API Gateway Service Discovery Load Balancing And Service Mesh | CURR-MS-03; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-04-api-gateway-service-discovery-load-balancing-and-service-mesh.md) | Placeholder — not authored | — |
| `CURR-MS-05` | Saga Outbox Inbox Eventual Consistency And Distributed Transactions | CURR-MS-04; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-05-saga-outbox-inbox-eventual-consistency-and-distributed-transactions.md) | Placeholder — not authored | — |
| `CURR-MS-06` | Database Per Service CQRS Event Sourcing And Schema Evolution | CURR-MS-05; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-06-database-per-service-cqrs-event-sourcing-and-schema-evolution.md) | Placeholder — not authored | — |
| `CURR-MS-07` | Service To Service Identity OAuth2 mTLS And Zero Trust | CURR-MS-06; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-07-service-to-service-identity-oauth2-mtls-and-zero-trust.md) | Placeholder — not authored | — |
| `CURR-MS-08` | Tracing Service Health Deployment Scaling And Backward Compatibility | CURR-MS-07; BFS-FOUNDATION-01; JAVA-OOP-01; SPRING-HTTP-01 | [curriculum file](curriculum/microservices-and-distributed-architecture/lesson-08-tracing-service-health-deployment-scaling-and-backward-compatibility.md) | Placeholder — not authored | — |
| `CURR-OBS-01` | Micrometer Prometheus And Grafana Metrics Dashboards | SPRING-HTTP-01; BFS-LIFECYCLE-01 | [curriculum file](curriculum/observability-reliability-and-operations/lesson-01-micrometer-prometheus-and-grafana-metrics-dashboards.md) | Placeholder — not authored | — |
| `CURR-OBS-02` | Opentelemetry Distributed Tracing | CURR-OBS-01; SPRING-HTTP-01; BFS-LIFECYCLE-01 | [curriculum file](curriculum/observability-reliability-and-operations/lesson-02-opentelemetry-distributed-tracing.md) | Placeholder — not authored | — |
| `CURR-OBS-03` | SLI SLO SLA And Error Budgets | CURR-OBS-02; SPRING-HTTP-01; BFS-LIFECYCLE-01 | [curriculum file](curriculum/observability-reliability-and-operations/lesson-03-sli-slo-sla-and-error-budgets.md) | Placeholder — not authored | — |
| `CURR-OBS-04` | Resilience Chaos Engineering Backup Restore And Disaster Recovery | CURR-OBS-03; SPRING-HTTP-01; BFS-LIFECYCLE-01 | [curriculum file](curriculum/observability-reliability-and-operations/lesson-04-resilience-chaos-engineering-backup-restore-and-disaster-recovery.md) | Placeholder — not authored | — |
| `CURR-OBS-05` | Capacity Latency Saturation And Cost Monitoring | CURR-OBS-04; SPRING-HTTP-01; BFS-LIFECYCLE-01 | [curriculum file](curriculum/observability-reliability-and-operations/lesson-05-capacity-latency-saturation-and-cost-monitoring.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-01` | Html Css Javascript And Typescript | SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-01-html-css-javascript-and-typescript.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-02` | React Components Jsx Props State And Hooks | CURR-FRONTEND-01; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-02-react-components-jsx-props-state-and-hooks.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-03` | Context State Management React Router And Component Architecture | CURR-FRONTEND-02; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-03-context-state-management-react-router-and-component-architecture.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-04` | Forms Validation And API Integration | CURR-FRONTEND-03; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-04-forms-validation-and-api-integration.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-05` | Authentication Authorization And Token Handling | CURR-FRONTEND-04; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-05-authentication-authorization-and-token-handling.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-06` | Loading Error Empty States Responsive Design And Accessibility | CURR-FRONTEND-05; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-06-loading-error-empty-states-responsive-design-and-accessibility.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-07` | Performance Lazy Loading And Design Systems | CURR-FRONTEND-06; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-07-performance-lazy-loading-and-design-systems.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-08` | XSS CSRF CSP And CORS | CURR-FRONTEND-07; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-08-xss-csrf-csp-and-cors.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-09` | React Testing Library And Playwright | CURR-FRONTEND-08; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-09-react-testing-library-and-playwright.md) | Placeholder — not authored | — |
| `CURR-FRONTEND-10` | Banking Ui Login Dashboard Accounts Transfers History Bbps Cards Rewards And Orders | CURR-FRONTEND-09; SPRING-HTTP-01 | [curriculum file](curriculum/react-and-frontend-engineering/lesson-10-banking-ui-login-dashboard-accounts-transfers-history-bbps-cards-rewards-and-orders.md) | Placeholder — not authored | — |
| `CURR-REDIS-01` | Redis Architecture And Strings Hashes Lists Sets Sorted Sets And Streams | JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-01-redis-architecture-and-strings-hashes-lists-sets-sorted-sets-and-streams.md) | Placeholder — not authored | — |
| `CURR-REDIS-02` | Cache Aside Read Through Write Through And Write Behind | CURR-REDIS-01; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-02-cache-aside-read-through-write-through-and-write-behind.md) | Placeholder — not authored | — |
| `CURR-REDIS-03` | Ttl Eviction Memory And Invalidation Consistency | CURR-REDIS-02; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-03-ttl-eviction-memory-and-invalidation-consistency.md) | Placeholder — not authored | — |
| `CURR-REDIS-04` | Stampede Penetration Avalanche And Hot Keys | CURR-REDIS-03; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-04-stampede-penetration-avalanche-and-hot-keys.md) | Placeholder — not authored | — |
| `CURR-REDIS-05` | Partitioning Sentinel Cluster Replication And Persistence | CURR-REDIS-04; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-05-partitioning-sentinel-cluster-replication-and-persistence.md) | Placeholder — not authored | — |
| `CURR-REDIS-06` | Distributed Locks Leases And Fencing Tokens | CURR-REDIS-05; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-06-distributed-locks-leases-and-fencing-tokens.md) | Placeholder — not authored | — |
| `CURR-REDIS-07` | Rate Limiting Counters Fallback And Redis Outage Behaviour | CURR-REDIS-06; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-07-rate-limiting-counters-fallback-and-redis-outage-behaviour.md) | Placeholder — not authored | — |
| `CURR-REDIS-08` | Caffeine Versus Redis And Cache Observability | CURR-REDIS-07; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-08-caffeine-versus-redis-and-cache-observability.md) | Placeholder — not authored | — |
| `CURR-REDIS-09` | Banking Cache Use Cases And Financial Safety | CURR-REDIS-08; JAVA-OOP-01; BFS-ATOMIC-01 | [curriculum file](curriculum/redis-and-caching/lesson-09-banking-cache-use-cases-and-financial-safety.md) | Placeholder — not authored | — |
| `CURR-SECURITY-01` | OWASP Top 10 And API Security Top 10 | SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/security-compliance-and-fraud-controls/lesson-01-owasp-top-10-and-api-security-top-10.md) | Placeholder — not authored | — |
| `CURR-SECURITY-02` | TLS mTLS Encryption KMS And Secret Management | CURR-SECURITY-01; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/security-compliance-and-fraud-controls/lesson-02-tls-mtls-encryption-kms-and-secret-management.md) | Placeholder — not authored | — |
| `CURR-SECURITY-03` | SQL Injection XSS CSRF Ssrf And Unsafe Deserialization | CURR-SECURITY-02; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/security-compliance-and-fraud-controls/lesson-03-sql-injection-xss-csrf-ssrf-and-unsafe-deserialization.md) | Placeholder — not authored | — |
| `CURR-SECURITY-04` | Sast Dast Sca Container Scanning And Secret Scanning | CURR-SECURITY-03; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/security-compliance-and-fraud-controls/lesson-04-sast-dast-sca-container-scanning-and-secret-scanning.md) | Placeholder — not authored | — |
| `CURR-SECURITY-05` | Zero Trust Threat Modelling Audit And Data Protection | CURR-SECURITY-04; SPRING-HTTP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/security-compliance-and-fraud-controls/lesson-05-zero-trust-threat-modelling-audit-and-data-protection.md) | Placeholder — not authored | — |
| `CURR-SPRING-01` | Spring Core Ioc Di Beanfactory Applicationcontext Lifecycle Scopes And Post Processors | JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/spring-ecosystem/lesson-01-spring-core-ioc-di-beanfactory-applicationcontext-lifecycle-scopes-and-post-processors.md) | Placeholder — not authored | — |
| `CURR-SPRING-02` | Boot Auto Configuration Starters Profiles And External Configuration | CURR-SPRING-01; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/spring-ecosystem/lesson-02-boot-auto-configuration-starters-profiles-and-external-configuration.md) | Placeholder — not authored | — |
| `CURR-SPRING-03` | Aop JDK Proxies Cglib And Self Invocation | CURR-SPRING-02; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/spring-ecosystem/lesson-03-aop-jdk-proxies-cglib-and-self-invocation.md) | Placeholder — not authored | — |
| `CURR-SPRING-04` | Transactions Validation Exception Handling Spring JDBC And Spring Data | CURR-SPRING-03; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/spring-ecosystem/lesson-04-transactions-validation-exception-handling-spring-jdbc-and-spring-data.md) | Placeholder — not authored | — |
| `CURR-SPRING-05` | Spring AI (legacy alias) | `CURR-AI-02` | [alias note](curriculum/spring-ecosystem/lesson-05-spring-ai.md) | Alias — use `CURR-AI-02` | Canonical content lives in the AI engineering track |
| `CURR-SQL-01` | SQL Joins Ctes Window Functions Subqueries And Aggregation | BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-01-sql-joins-ctes-window-functions-subqueries-and-aggregation.md) | Placeholder — not authored | — |
| `CURR-SQL-02` | Partitioning Replication Connection Pools And Query Tuning | CURR-SQL-01; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-02-partitioning-replication-connection-pools-and-query-tuning.md) | Placeholder — not authored | — |
| `CURR-SQL-03` | JPA Specification Entity Lifecycle Persistence Context Dirty Checking And Flush | CURR-SQL-02; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-03-jpa-specification-entity-lifecycle-persistence-context-dirty-checking-and-flush.md) | Placeholder — not authored | — |
| `CURR-SQL-04` | Hibernate Fetching N 1 Batching And L1 L2 Cache | CURR-SQL-03; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-04-hibernate-fetching-n-1-batching-and-l1-l2-cache.md) | Placeholder — not authored | — |
| `CURR-SQL-05` | Jooq Type Safe SQL And Complex Queries | CURR-SQL-04; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-05-jooq-type-safe-sql-and-complex-queries.md) | Placeholder — not authored | — |
| `CURR-SQL-06` | Mongodb Dynamodb Opensearch And Postgresql Full Text Search | CURR-SQL-05; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-06-mongodb-dynamodb-opensearch-and-postgresql-full-text-search.md) | Placeholder — not authored | — |
| `CURR-SQL-07` | Banking Data Integrity Concurrent Debits Ledger Reconciliation And History | CURR-SQL-06; BFS-FOUNDATION-01; JAVA-OOP-01 | [curriculum file](curriculum/sql-and-database-engineering/lesson-07-banking-data-integrity-concurrent-debits-ledger-reconciliation-and-history.md) | Placeholder — not authored | — |
| `CURR-TEST-01` | Black Box And White Box Testing | JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-01-black-box-and-white-box-testing.md) | Placeholder — not authored | — |
| `CURR-TEST-02` | API Testing With REST Assured And Mockmvc | CURR-TEST-01; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-02-api-testing-with-rest-assured-and-mockmvc.md) | Placeholder — not authored | — |
| `CURR-TEST-03` | React Component Tests And Playwright Ui E2e | CURR-TEST-02; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-03-react-component-tests-and-playwright-ui-e2e.md) | Placeholder — not authored | — |
| `CURR-TEST-04` | Regression And Contract Testing | CURR-TEST-03; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-04-regression-and-contract-testing.md) | Placeholder — not authored | — |
| `CURR-TEST-05` | Performance Testing With K6 And Gatling | CURR-TEST-04; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-05-performance-testing-with-k6-and-gatling.md) | Placeholder — not authored | — |
| `CURR-TEST-06` | Security Testing With OWASP Zap And Dependency Scanning | CURR-TEST-05; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-06-security-testing-with-owasp-zap-and-dependency-scanning.md) | Placeholder — not authored | — |
| `CURR-TEST-07` | Jacoco Sonarqube Mutation Testing And Test Pyramid | CURR-TEST-06; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-07-jacoco-sonarqube-mutation-testing-and-test-pyramid.md) | Placeholder — not authored | — |
| `CURR-TEST-08` | Concurrency Rollback Duplicate Delivery And Financial Invariant Testing | CURR-TEST-07; JAVA-OOP-01; JAVA-EXCEPTION-01 | [curriculum file](curriculum/testing-and-quality-engineering/lesson-08-concurrency-rollback-duplicate-delivery-and-financial-invariant-testing.md) | Placeholder — not authored | — |

## Canonical aliases

| Alias ID | Canonical ID | Rationale |
|---|---|---|
| `CURR-SPRING-05` | `CURR-AI-02` | Both represent Spring AI. Keep the Spring track link as a navigation alias; author and maintain one canonical integration lesson in the AI engineering track. |

## Track-level dependency notes

- **Java / JVM:** start from OOP, object contracts, generics and exception semantics; then collections and functional APIs; then concurrency/JMM; then JVM diagnostics and performance. Do not jump directly to tuning.
- **Spring:** Java object and exception semantics precede IoC/DI; proxy/AOP mechanics precede declarative transactions; SQL/ACID knowledge is required before transaction abstraction.
- **SQL / database engineering:** relational modelling and constraints precede isolation/MVCC, locks, deadlocks, persistence frameworks and tuning.
- **Banking:** domain and money semantics precede idempotency and lifecycle; ledger invariants precede durable persistence and atomic orchestration; outbox/inbox and reconciliation follow the transaction boundary.
- **Messaging:** HTTP timeouts and unknown outcomes plus idempotency precede Kafka delivery semantics; outbox/inbox precede Saga and eventual consistency; DLT/replay follows failure classification and delivery semantics.
- **Microservices:** the eight dedicated microservices curriculum lessons form a first-class track. Begin with modular monolith and service-boundary trade-offs, then DDD, communication, gateways, Saga/outbox, data ownership, service identity and operations. The current application is a modular monolith; these lessons are not evidence that microservices are implemented.
- **Security, testing and observability:** these are cross-cutting concerns. Revisit them at each trust boundary, persistence boundary and failure mode rather than treating them as final optional tracks.
- **Platform/cloud:** build reproducibility and Linux/networking precede containers; containers precede Kubernetes; Kubernetes and infrastructure fundamentals precede cloud-specific managed services.
- **Leadership / architecture:** technical judgement is built on code, tests, operational evidence and trade-off reasoning—not on interview answers alone.

## Explicit canonical-lesson gaps

These are known missing or insufficiently separated foundation concepts. They are registered as gaps rather than silently treating an advanced or adjacent lesson as equivalent.

| Gap ID | Missing concept | Prerequisites | Required action | Owner | Status |
|---|---|---|---|---|---|
| `GAP-JAVA-FOUNDATIONS-01` | Learner-first Java foundations: source files, compile/run, primitive and reference types, variables, expressions, operators, control flow, methods, constructors and packages | — | Author a coherent Java 17 sequence before advanced collections, concurrency and framework material | Academy curriculum | Gap — not authored |
| `GAP-JAVA-OBJECT-SEMANTICS-01` | Object references, identity vs value equality, aliasing, stack/heap mental models and safe mutation | `GAP-JAVA-FOUNDATIONS-01` | Add a canonical lesson and connect it to OOP, equals/hashCode, immutability and collections | Academy curriculum | Gap — not authored as a standalone foundation |
| `GAP-SQL-FOUNDATIONS-01` | Relational modelling, primary/foreign keys, constraints, normalization, indexes, basic SQL and JDBC transaction mechanics | `BFS-FOUNDATION-01`; `JAVA-OOP-01` | Author database-first foundations before advanced query tuning, ORM and distributed data topics | Academy curriculum | Gap — not authored as a coherent sequence |
| `GAP-HTTP-FOUNDATIONS-01` | HTTP request/response semantics, methods, status codes, headers, content negotiation, JSON and REST resource modelling | `JAVA-OOP-01`; `JAVA-EXCEPTION-01` | Author protocol/API foundations before advanced Spring Security and service communication | Academy curriculum | Gap — not authored as a standalone foundation |
| `GAP-JAVA17-ADVANCED-LANGUAGE-01` | Advanced Java 17 language coverage: records, sealed classes, pattern matching boundaries and SOLID principles | `JAVA-OOP-01` | Add focused Java 17 lessons and tests; preserve Java 17 as baseline. | Academy curriculum | Gap — not authored |
| `GAP-SPRING-CLIENTS-01` | Spring Actuator health, Micrometer instrumentation and WebClient/REST client behaviour | `CURR-SPRING-02` | Add lifecycle, timeout, error and observability examples with version-pinned dependencies. | Academy curriculum | Gap — not authored |
| `GAP-ARCH-DIAGRAMS-01` | Architecture diagramming: context, container, component, deployment, sequence, state and ER diagrams | `CURR-ARCH-01` | Add diagram-first lessons with source-backed links to current architecture diagrams. | Academy curriculum | Gap — not authored |
| `GAP-POSTGRES-ENGINE-01` | PostgreSQL engine internals: ACID, MVCC, WAL, indexes, EXPLAIN plans and vacuum | `GAP-SQL-FOUNDATIONS-01` | Add PostgreSQL 16-specific lesson and disposable Testcontainers labs. | Academy curriculum | Gap — not authored |
| `GAP-DB-MIGRATIONS-01` | Liquibase migration authoring, rollback, expand/contract and backward-compatible schema evolution | `GAP-SQL-FOUNDATIONS-01` | Add migration exercises and compatibility tests against PostgreSQL 16. | Academy curriculum | Gap — not authored |
| `GAP-AWS-MESSAGING-01` | AWS messaging: SQS standard/FIFO, SNS, EventBridge, MSK and Step Functions | `CURR-CICD-01` | Add AWS service semantics, IAM, retry/DLQ and cost/failure exercises. | Academy curriculum | Gap — not authored |
| `GAP-UNIT-TESTING-01` | JUnit 5 and Mockito unit-testing design, test doubles, assertions and deterministic tests | `JAVA-OOP-01` | Add Java 17 examples and tests; distinguish unit from slice/integration tests. | Academy curriculum | Gap — not authored |
| `GAP-TEST-INTEGRATION-01` | Spring Boot Test and Testcontainers integration testing with disposable PostgreSQL/Kafka | `GAP-UNIT-TESTING-01` | Add deterministic integration tests, lifecycle, isolation, cleanup and CI evidence. | Academy curriculum | Gap — not authored |
| `GAP-AWS-COMPUTE-01` | AWS compute and ingress: EC2, ECS, EKS, Fargate, API Gateway and ALB/NLB | `CURR-CLOUD-04` | Add architecture and failure-mode lessons; no production account deployment. | Academy curriculum | Gap — not authored |
| `GAP-AWS-INFRA-01` | AWS infrastructure foundations: VPC, IAM, S3, RDS/Aurora, DynamoDB and ElastiCache | `GAP-AWS-COMPUTE-01` | Add network, identity, data durability and cost exercises using diagrams/synthetic examples. | Academy curriculum | Gap — not authored |
| `GAP-AWS-SECOPS-01` | AWS security and operations: KMS, Secrets Manager, CloudWatch, X-Ray and CloudTrail | `CURR-SECURITY-02` | Add least-privilege, key lifecycle, telemetry and audit examples. | Academy curriculum | Gap — not authored |
| `GAP-GIT-WORKFLOW-01` | Git branching, fetch/pull, rebase, merge, conflict resolution, review and safe cleanup | `CURR-CICD-01` | Create reproducible Git labs and recovery exercises; never require force-push to shared branches. | Academy curriculum | Gap — not authored |
| `GAP-GITHUB-ACTIONS-01` | GitHub Actions workflow design, permissions, caches, artifacts, concurrency and required checks | `CURR-CICD-01` | Add a GitHub Actions lesson distinct from GitLab CI/CD. | Academy curriculum | Gap — not authored |
| `GAP-DSA-TREES-GRAPHS-01` | Trees, heaps, tries and graph representations with Java 17 implementations | `CURR-DSA-02` | Add structural invariants, traversal and complexity exercises. | Academy curriculum | Gap — not authored |
| `GAP-DSA-GRAPH-ALGORITHMS-01` | BFS, DFS, shortest paths and graph algorithms beyond the current two introductory lessons | `GAP-DSA-TREES-GRAPHS-01` | Extend DSA track with weighted/unweighted paths, cycles and complexity. | Academy curriculum | Gap — not authored |
| `GAP-DSA-PRACTICE-01` | Coding practice workflow: problem constraints, optimized solutions, edge cases, tests and complexity | `CURR-DSA-01` | Add a problem catalogue and verified Java 17 solution/test pairs. | Academy curriculum | Gap — not authored |
| `GAP-BFS-PAYMENTS-01` | Payments, settlement, card acquiring and BBPS domain lifecycle and controls | `BFS-FOUNDATION-01` | Author payment-rail and card/BBPS lessons with primary regulator/network references. | Academy curriculum | Gap — not authored |
| `GAP-BFS-FRAUD-01` | Fraud typologies, AML monitoring, risk signals, case workflows and compliance governance | `BFS-KYC-01` | Author risk/fraud lessons with regulator and standards sources; no real customer data. | Academy curriculum | Gap — not authored |
| `GAP-ARCH-DESIGN-PATTERNS-01` | Design patterns, SOLID and maintainable architecture with Java 17 examples | `JAVA-OOP-01` | Add pattern selection/trade-off lessons; avoid pattern-driven refactoring. | Academy curriculum | Gap — not authored |
| `GAP-ARCH-ADR-01` | Architecture Decision Records, technical documentation and architecture communication | `CURR-ARCH-01` | Add ADR authoring/review examples and link actual decisions in docs/architecture/adr. | Academy curriculum | Gap — not authored |


The curriculum has entries for many of these areas, but a short placeholder is not a canonical lesson. A gap is closed only when a canonical path, stable ID, prerequisites, substantive lesson, examples and verification plan exist.

## Coverage reconciliation status

The first complete row-level crosswalk is [SKILLS_MATRIX_CROSSWALK.csv](SKILLS_MATRIX_CROSSWALK.csv): all 149 topic rows in `docs/TECHNICAL_SKILLS_MATRIX.md` map to one canonical registry ID/path or an explicit gap. The crosswalk preserves Learning, Application and Operations as separate status dimensions. A mapping is not evidence that a placeholder is authored, a lesson is reviewed, an application capability is implemented or an operational control is validated. Run `python scripts/academy/validate_academy_registry.py` to validate topic coverage, IDs, paths, prerequisite references, cycles, aliases and duplicate mappings.

The registry now contains 108 curriculum entries, 32 authored lesson anchors, one supporting reference, the original four foundation gaps and 20 additional explicit gaps surfaced by the full matrix reconciliation. These counts describe inventory, not completed lessons.

## Reconciled inventory decisions

1. **BFS lesson-number collision:** the two legacy files retain their stable paths and IDs. Their learner-facing sequence labels are now **11A — Transactional ledger posting** (`BFS-LEDGER-TRANSACTIONAL-01`) and **11B — Webhook subscriptions and event contracts** (`BFS-WEBHOOK-CONTRACTS-01`). This resolves the display-order collision without renumbering stable IDs or moving files.
2. **Overpacked curriculum stubs:** [OVERPACKED_PLACEHOLDER_REVIEW.md](curriculum/OVERPACKED_PLACEHOLDER_REVIEW.md) records the compound placeholders, proposed concept decomposition, prerequisite considerations and a no-silent-renumbering decision. Existing parent IDs remain stable until child lessons are actually authored.
3. **Existing content needs review:** authored does not mean correct or complete. Review Java 17 compatibility, official sources, code, tests, examples and links before marking any lesson Reviewed or Verified.
4. **Missing foundations:** learner-first Java syntax, object semantics, relational SQL/JDBC and HTTP fundamentals remain explicit gap IDs. They are not silently treated as covered by advanced lessons.
5. **Implementation cross-links:** [IMPLEMENTATION_EVIDENCE_MAP.md](IMPLEMENTATION_EVIDENCE_MAP.md) records inspected source, migration, API, test and ADR paths. Planned and illustrative concepts are explicitly marked as having no application implementation.
6. **Microservices gap:** the curriculum has eight planned lessons but no dedicated authored microservices lesson anchor yet. The current application remains a modular monolith.
7. **Spring AI alias:** `CURR-SPRING-05` is a legacy alias of canonical `CURR-AI-02`; do not author duplicate Spring AI content in both tracks.
8. **Version and source scope:** use [REFERENCES_AND_VERSION_BASELINE.md](REFERENCES_AND_VERSION_BASELINE.md); do not infer transitive dependency versions from the Spring Boot parent version.

## Change procedure

For every new or revised lesson:
1. Search this registry for an existing concept before creating a new ID.
2. Choose or preserve a stable ID and identify the single canonical path.
3. Add prerequisites and next-concept edges; validate that all referenced IDs exist and the graph has no cycles.
4. Link related existing material instead of copying it.
5. Record the lesson's material, review, verification and learner-completion states separately.
6. Add exact code/test/ADR links only after inspection.
7. Update this registry, the relevant track index, the Academy README and `docs/TECHNICAL_SKILLS_MATRIX.md` where coverage genuinely changes.
8. Record review evidence and current delivery status in `docs/progress.md` without marking planned learning complete.
