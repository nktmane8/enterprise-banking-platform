# AWS Lambda and Serverless Engineering — Java 17 Production Track

> Track: Cloud / AWS / Event-Driven Architecture  
> Application context: simulated digital banking workloads; no live funds, customer data or production credentials.

## 1. Learning outcomes

You will learn to select, design, implement, secure, test, deploy and operate AWS Lambda workloads. The goal is not to turn every microservice into a function. It is to understand where event-driven functions are a good fit and where a long-running Spring Boot service on ECS/EKS is more appropriate.

## 2. Serverless and Lambda fundamentals

AWS Lambda is a managed compute service that runs code in response to events. AWS manages the underlying server fleet and much of the execution infrastructure; the application team still owns code, permissions, networking, data, capacity behaviour, retries, observability, security and cost.

Core concepts:
- Function: deployable unit with handler, runtime, configuration and permissions.
- Runtime: managed language runtime or custom runtime. This track uses Java 17 where supported by the current AWS runtime catalogue.
- Handler: entry point invoked by the runtime.
- Execution environment: isolated environment reused for multiple invocations when available; reuse is an optimization, not a correctness guarantee.
- Init phase: runtime and static initialization before invocation.
- Invoke phase: event handling.
- Shutdown phase: environment retirement and extensions cleanup.
- Deployment package: ZIP with dependencies/layers or a container image.
- Version and alias: immutable published version and movable alias such as `dev`, `stage`, `prod`.
- Configuration: memory, timeout, ephemeral storage, environment variables, architecture, VPC configuration and concurrency.

## 3. Invocation models

| Model | Typical use | Caller behaviour |
|---|---|---|
| Synchronous | API Gateway or direct request/response | Caller receives function response/error |
| Asynchronous | S3, EventBridge and supported service events | Lambda queues the event and invokes later; retry and destination policies apply |
| Event source mapping | SQS, Kinesis, DynamoDB Streams and Kafka sources | Lambda polls the source and invokes batches |

Do not assume all triggers have the same delivery or retry semantics. Read the source-specific contract. A function can process an event more than once.

## 4. Java 17 execution and performance

- Static initialization occurs during environment initialization. Keep it lightweight and safe.
- Reuse thread-safe SDK clients and connection pools across invocations where appropriate.
- Never store per-customer or per-request mutable state in static fields.
- Avoid assuming the same execution environment handles the next event.
- Configure memory based on measured latency and cost; CPU allocation scales with memory.
- Set timeout below upstream/downstream deadlines and leave time for cleanup.
- Use ephemeral `/tmp` storage only for temporary files; it is not durable storage.
- Understand cold starts, classpath size, dependency initialization, VPC networking and JVM startup.
- Evaluate SnapStart for supported Java runtimes and workloads; validate snapshot/restore hooks and uniqueness of state after restore. Check current runtime/region support before selecting it.
- Use ARM64 or x86_64 only after dependency compatibility and benchmark evaluation.

For Java, compare plain handlers with Spring Cloud Function or a Spring Boot-based approach. Framework convenience can increase initialization time and package size. Do not force a full Spring application context into a tiny event transformer without measuring it.

## 5. Concurrency, scaling and throttling

- Account concurrency quota limits simultaneous executions.
- Reserved concurrency reserves capacity for a function and can also cap its maximum concurrency.
- Provisioned concurrency pre-initializes execution environments to reduce cold-start latency for predictable demand.
- Account-level and function-level throttles can cause retries or upstream backpressure.
- Event source mapping batch size, batching window and maximum concurrency control ingestion behaviour.
- SQS visibility timeout must be configured with function timeout and retry behaviour in mind.
- For FIFO queues, message group IDs control ordering and parallelism; one hot group limits concurrency.
- For stream sources, shard/partition topology and checkpointing influence throughput and ordering.

Capacity planning must include downstream database connection limits. A burst of Lambda concurrency can overwhelm PostgreSQL or an external provider even when Lambda itself scales successfully. Use connection reuse, RDS Proxy where appropriate, bounded concurrency and queue-based smoothing.

## 6. Event source mappings and batch processing

For SQS, Kinesis, DynamoDB Streams and Kafka:
- Lambda polls records and invokes the function with a batch.
- A failed batch may be retried according to source-specific semantics.
- Enable partial batch failure reporting where supported so successful records are not needlessly retried.
- Make each record idempotent; a batch can be delivered again.
- Configure batch size, batching window, retry age/count, bisect behaviour where supported, and failure destination/DLQ.
- Monitor iterator age for streams and age of oldest message for SQS.
- Poison records need bounded retries and a quarantine/redrive process.

Never acknowledge a record before its durable business effect is committed.

## 7. Core AWS event and integration services

### API Gateway
Managed API front door for REST/HTTP and WebSocket APIs. Learn routes, stages, custom domains, throttling, authorizers, JWT/IAM/Lambda authorization, request validation, access logs, mapping, CORS and private integrations. Decide between API Gateway and an ALB based on protocol, feature, traffic and cost needs.

### SQS
Durable queue for decoupling and buffering. Learn Standard versus FIFO, visibility timeout, long polling, retention, redrive/DLQ, message groups, deduplication window, encryption and access policies. FIFO deduplication is not a substitute for application idempotency.

### SNS
Pub/sub fan-out to multiple subscribers such as SQS, Lambda and HTTPS endpoints. Learn topic policies, filtering, retries, subscription confirmation and delivery status. Use SQS subscriptions when durable buffering and independent consumer recovery matter.

### EventBridge
Event bus for event routing across services/accounts and SaaS integrations. Learn event patterns, rules, targets, archives/replay, schema registry, cross-account buses and Scheduler. EventBridge is useful for routing and integration, not as the financial ledger.

### Step Functions
Durable workflow orchestration. Learn Standard versus Express workflows, state machines, task tokens, retries/catches, timeouts, parallel/map states, service integrations, compensation and execution history. A payment or onboarding saga may fit Step Functions when durable orchestration is justified; persist authoritative business state in the domain database.

### S3
Object storage for documents, exports, statements and data-lake objects. Learn buckets, object versioning, lifecycle, encryption, events, presigned URLs, access points, replication, retention and event notification duplication. Treat S3 event delivery as potentially duplicated.

### DynamoDB
Managed NoSQL key-value/document database. Learn partition/sort keys, access-pattern-first design, GSIs/LSIs, conditional writes, transactions, TTL, streams, on-demand/provisioned capacity, hot partitions, consistency and global tables. Do not choose it merely because Lambda is used.

### Kinesis and MSK
Kinesis Data Streams for managed streaming; Amazon MSK for managed Apache Kafka. Learn partition/shard scaling, ordering within partition/shard, consumer groups, retention, replay, checkpointing, lag and delivery semantics. Compare with SQS and EventBridge based on replay, throughput and ordering needs.

### Other foundational services
- IAM and STS: roles, trust policies, identity/resource policies, temporary credentials and least privilege.
- VPC: subnets, route tables, security groups, NACLs, NAT, endpoints, DNS and private connectivity.
- KMS and Secrets Manager: encryption keys, grants, rotation and secret retrieval.
- CloudWatch: logs, metrics, alarms, dashboards and Logs Insights.
- X-Ray / distributed tracing: trace propagation and service maps; verify current tracing integration options.
- ECR: container image registry and image scanning.
- Systems Manager Parameter Store: configuration and secure parameter storage.
- CloudTrail: account/API activity audit.
- WAF and Shield: edge and application protection.
- Route 53 and CloudFront: DNS, routing and content delivery.
- RDS/Aurora and RDS Proxy: relational persistence and connection management.
- ElastiCache: managed Redis caching.
- AWS Backup and cross-region replication: recovery building blocks.

## 8. Lambda security

- Use an execution role with least-privilege actions and resource ARNs.
- Separate deployment permissions from runtime permissions.
- Use resource-based policies for invocation permissions where required.
- Restrict function URL/API Gateway exposure; authenticate and authorize callers.
- Keep secrets out of source code, container images and plaintext logs.
- Encrypt environment variables and data using KMS as appropriate.
- Use private subnets only when private resource access is needed; understand NAT and VPC endpoint costs.
- Validate event payloads and treat all event fields as untrusted input.
- Apply dependency scanning, code scanning, image scanning and signed deployment artefacts.
- Restrict outbound network access when possible.
- Avoid logging account numbers, credentials, PAN, CVV, PIN or unnecessary PII.

## 9. Reliability and failure handling

- Design handlers to be idempotent using durable keys and conditional writes.
- Distinguish invocation retry from business retry.
- Use DLQs or failure destinations for asynchronous invocation where supported.
- Configure event-source-specific retry and record-age policies.
- Use bounded retries with backoff; avoid retry storms.
- Use reserved concurrency as a safety control for downstream systems.
- Use SQS buffering to absorb bursts and smooth database writes.
- Define poison-message quarantine and audited redrive.
- Use timeouts and circuit breakers for external dependencies.
- For financial operations, an invocation timeout is an unknown outcome until durable state is checked. Never blindly issue a second debit.
- Keep durable workflow state outside the execution environment.

## 10. Observability and operations

Measure:
- Invocations, errors, throttles, duration and concurrent executions.
- Cold-start/init duration where observable.
- Async event age, dropped events and destination failures.
- SQS visible/in-flight messages and age of oldest message.
- Kinesis iterator age / consumer lag.
- Downstream DB connections, pool wait, query latency and throttling.
- Business metrics such as payment workflow age and reconciliation mismatch count.

Use structured logs with correlation ID, event ID, function version and safe business reference. Propagate trace context across API Gateway, queues and downstream services where supported. Define dashboards, actionable alarms, runbooks and deployment rollback procedures.

## 11. Deployment and infrastructure as code

Learn:
- AWS SAM for serverless application modelling and local build/deploy workflows.
- AWS CDK for infrastructure expressed in a programming language.
- CloudFormation as the underlying declarative stack engine.
- Terraform as a multi-cloud IaC option.
- Separate accounts/environments and least-privilege CI deployment roles.
- Parameterize region, environment, memory, timeout and concurrency.
- Publish immutable versions and promote aliases between environments.
- Use canary/linear traffic shifting and automatic rollback based on alarms.
- Manage schema changes and backward-compatible event contracts.
- Keep secrets and environment-specific values out of Git.

## 12. Testing strategy

### Unit tests first
- Handler mapping and validation.
- Idempotency and duplicate records.
- Partial batch response construction.
- Retryable versus terminal errors.
- Timeout and malformed-event handling.
- Domain logic independent of AWS SDK.

### Integration tests second, after unit-test exit criteria pass
- Testcontainers/local service doubles for database and queues where appropriate.
- AWS SDK client behaviour using controlled mocks or a dedicated AWS test account.
- IAM policy and resource permission checks.
- Event source mapping batch and DLQ behaviour in a non-production environment.
- Contract tests for event schemas.

### Further tests
- Black-box invocation contract tests.
- Load and burst tests for concurrency and downstream protection.
- Failure injection: throttles, dependency timeout, poison message and region dependency outage.
- Security tests for privilege escalation, secret exposure, injection and untrusted event payloads.
- Deployment and rollback verification.

Local emulators are useful for fast feedback but are not proof of parity with AWS IAM, networking, event-source mappings or service limits.

## 13. Cost and architecture trade-offs

Cost drivers include requests, duration, allocated memory, provisioned concurrency, data transfer, NAT gateways, API Gateway, logs/traces, queue/event services and downstream database capacity.

Choose Lambda when:
- Work is event-driven, bursty or short-lived.
- Independent scaling and managed execution reduce operational burden.
- The function can be made stateless and idempotent.
- The event source and retry semantics fit the workload.

Prefer a container or long-running service when:
- Work is long-running or needs stable in-memory state.
- Startup/latency constraints cannot be met economically.
- Workload is steady and a service is operationally simpler.
- Specialized runtime, networking or connection management is required.

Hybrid is normal: Spring Boot services own domain APIs and transactions; Lambda handles focused event reactions, scheduled jobs, document processing or integration adapters.

## 14. Banking platform labs

1. API Gateway → Lambda: expose a read-only synthetic transaction-status endpoint.
2. S3 → Lambda: validate a synthetic statement upload and emit metadata.
3. SQS → Lambda: process notification jobs with partial batch failures.
4. EventBridge → Lambda: create a simulated scheduled reconciliation trigger.
5. SNS → SQS → Lambda: fan out a payment-status event to isolated consumers.
6. Step Functions: orchestrate a simulated onboarding workflow with timeout and compensation.
7. DynamoDB conditional write: demonstrate an idempotency record; compare with PostgreSQL uniqueness.
8. RDS Proxy: examine connection pressure from bursty function concurrency.
9. DLQ replay: recover a poison event without duplicating business effects.
10. CloudWatch alarm: alert on queue age and Lambda error rate.

For every lab, document the event schema, IAM policy, retry semantics, idempotency key, failure mode, cost driver, tests and runbook.

## 15. Senior interview questions

1. Explain Lambda init, invoke and execution-environment reuse.
2. How do reserved and provisioned concurrency differ?
3. How can Lambda scaling exhaust a relational database?
4. How do retries differ for synchronous, asynchronous and event-source mapping invocations?
5. How do you handle partial batch failures from SQS?
6. Why is an SQS DLQ not a complete recovery strategy?
7. When would you choose EventBridge over SNS or SQS?
8. When would you choose Step Functions over a Spring Boot saga orchestrator?
9. How do you implement idempotency for a payment event?
10. How do you deploy a Java Lambda with safe traffic shifting?
11. How do you reduce Java cold-start latency without compromising maintainability?
12. What changes when Lambda is attached to a VPC?
13. How would you secure cross-account event delivery?
14. What happens when a function times out after committing a database transaction?
15. When should a workload remain a Spring Boot service on ECS/EKS?

## 16. Official documentation

- AWS Lambda Developer Guide: https://docs.aws.amazon.com/lambda/latest/dg/welcome.html
- Lambda Java programming model: https://docs.aws.amazon.com/lambda/latest/dg/java-handler.html
- Lambda best practices: https://docs.aws.amazon.com/lambda/latest/dg/best-practices.html
- Lambda concurrency: https://docs.aws.amazon.com/lambda/latest/dg/lambda-concurrency.html
- Lambda event source mappings: https://docs.aws.amazon.com/lambda/latest/dg/invocation-eventsourcemapping.html
- AWS Serverless Application Model: https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/what-is-sam.html
- API Gateway: https://docs.aws.amazon.com/apigateway/
- SQS: https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html
- EventBridge: https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html
- Step Functions: https://docs.aws.amazon.com/step-functions/latest/dg/welcome.html

AWS features, runtime availability, quotas and regional support change. Verify the current official documentation and target-region support before implementation or deployment.

### Suggested answers

1. Init loads code and initializes the runtime/handler; invoke processes an event. Lambda may reuse an execution environment, so reusable clients can live across invocations, but reuse is not guaranteed and request-specific state must not leak.
2. Reserved concurrency caps a function's simultaneous executions and reserves account capacity for it. Provisioned concurrency keeps execution environments initialized to reduce startup latency and is separately billed; neither removes downstream capacity limits.
3. A burst can create many concurrent environments and database connections faster than the database can serve them. Bound function and pool concurrency, use suitable connection management such as RDS Proxy where appropriate, and apply backpressure.
4. Synchronous invocation returns the function result/error to the caller, which controls retries. Asynchronous invocation queues events and applies service retry/destination behavior. Event-source mappings poll a source and retry according to source-specific visibility, checkpoint and batching semantics; consult the current source contract rather than assuming one retry policy.
5. Enable partial batch failure reporting and return identifiers only for failed records so successful records need not be retried. For FIFO queues, preserve ordering by stopping after a failure and reporting that and later unprocessed records as failed.
6. A DLQ retains failed messages but does not diagnose, correct or safely replay them. Add ownership, alarms, retention, investigation tooling, replay rate limits and idempotent handlers.
7. EventBridge is useful for rule-based routing, filtering and scheduled events; SNS provides pub/sub fan-out; SQS provides durable buffering and competing-consumer work queues. Select based on routing, ordering, buffering and retry requirements.
8. Step Functions offers managed durable orchestration, waits, retries and integrations for long-running workflows. A Spring saga may fit when workflow ownership and domain logic belong within the service. In either case, remote steps need idempotency and compensation/reconciliation, not a fictional global transaction.
9. Persist an inbox/idempotency key with the business effect in one transaction and enforce uniqueness; bind it to a payload fingerprint and authenticated scope. Use provider idempotency where available and reconcile uncertain outcomes.
10. Publish an immutable version, route traffic through an alias with gradual/canary shifting, monitor business and technical alarms, and roll back on defined thresholds. Keep event/API schema changes backward compatible.
11. Measure cold-start contributors first. Reduce artifact/dependency and initialization work, reuse safe clients, defer nonessential setup, and evaluate supported runtime features such as SnapStart where suitable; retain clear code and verify end-to-end latency.
12. VPC attachment gives access to configured private subnets/resources but does not automatically provide public internet access. Plan subnet/security-group rules, egress via approved NAT/endpoints, address capacity and connection limits; test the actual network path.
13. Use narrowly scoped resource policies or assumed roles with least privilege, restrict allowed source accounts/resources, encrypt in transit/at rest as required, validate schemas and monitor/audit delivery. Avoid broad cross-account principals.
14. The database effect is durable but the caller may see a timeout and retry. Make processing idempotent with a unique business key/inbox transaction, return the recorded result on retry and reconcile ambiguous external effects.
15. Prefer a long-lived service when traffic is steady, low latency/persistent connections or runtime control matter, or per-invocation execution and cold starts add unnecessary cost/complexity. Decide from measured workload and operating needs, not a blanket rule.
