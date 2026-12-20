# Microservices and Distributed Systems — Interview Questions and Model Answers

**Repository boundary:** the current banking-platform is a modular monolith, not a set of independently deployed microservices. This guide explains general distributed-system patterns and hypothetical service boundaries; it does not claim that the platform has already deployed these patterns as separate production services.

## REST/gRPC versus Kafka/RabbitMQ

REST and gRPC are commonly used for request/response interactions where the caller needs a result now. REST uses resource-oriented HTTP semantics and broad tooling compatibility. gRPC uses typed service contracts and Protocol Buffers over HTTP/2, with efficient binary encoding and streaming support; it requires compatible client/server tooling and network policy.

Kafka and RabbitMQ decouple producer and consumer in time. Kafka is a replicated partitioned append-only log designed for durable event streams, replay and high-throughput consumer groups. RabbitMQ is a broker with exchanges, bindings, queues and acknowledgements, useful for routing and work-queue patterns. The choice depends on replay, routing, ordering, latency, throughput, retention, delivery semantics and operational skills.

Use synchronous calls for bounded queries or commands requiring an immediate response. Use messaging for asynchronous workflows, fan-out, buffering and resilience to temporary consumer unavailability. Avoid turning every interaction into an event; asynchronous systems add eventual consistency, duplicate handling, tracing and operational complexity.


**Further question: Why is retry unsafe for a non-idempotent payment request?**

The first attempt may have committed even though its response was lost. A retry can create a second debit unless the service stores a durable idempotency key and returns the original result for the same logical command. The key must be scoped, persisted atomically with the business effect, and retained for the required retry horizon.



## What is the difference between a monolith and microservices?

A monolith packages an application as one deployable unit, often with modules inside a shared process and database. Microservices split capabilities into independently deployable services that communicate over network boundaries and may own separate data. A modular monolith can preserve clear domain boundaries without introducing distributed calls, independent deployments and operational overhead.

Microservices can help when teams need independent release cadence, scaling, fault isolation or technology ownership. They add network failure, latency, distributed tracing, data consistency, deployment coordination and operational burden. Choose service boundaries around cohesive business capabilities and data ownership, not simply around technical layers or classes.

**Further question: When is a modular monolith the better choice?**

When one team or a small number of teams can deploy together, the domain boundaries are still evolving, or independent scaling/release is not yet valuable. A modular monolith allows strong internal boundaries and simpler transactions while preserving a future extraction path.

**Further question: What must be in place before extracting a microservice?**

Clear ownership and data boundaries, stable API/event contracts, independent build/deploy/rollback, observability, secrets/network controls, on-call ownership, capacity planning and tested failure handling. Without these, a service split may add operational risk without meaningful autonomy.

## REST versus SOAP

REST is an architectural style commonly implemented with HTTP resources, representations and standard methods/status codes; it is not itself a wire protocol. SOAP is a formal XML messaging protocol with an envelope, header/body and fault model, often used with WS-* standards such as WS-Security. REST/JSON is common for web/mobile APIs; SOAP can remain appropriate where formal contracts, legacy interoperability or WS-* capabilities are required.


**Further question: What is the operational difference between Kafka's log model and RabbitMQ's queue model?**

Kafka retains an ordered log per partition and consumers track offsets, allowing replay within retention. RabbitMQ routes messages to queues where acknowledgements and queue semantics govern delivery/removal. Their ordering, retention, replay, routing and operational models differ; choose based on workload semantics, not a simplistic throughput claim.


## What is an API Gateway?

An API Gateway is a managed entry point that routes external/client requests to backend services and can enforce cross-cutting policies such as TLS termination, authentication, coarse authorization, rate limits, request-size limits, version routing, correlation IDs and observability. It reduces clients' knowledge of internal service topology.

Do not move domain workflows into the gateway or treat gateway authorization as the only authorization check. Services must still enforce resource-level permissions and domain invariants. Run multiple gateway instances, define timeout/retry policies carefully and avoid making a gateway a single point of failure.


**Further question: What logic should not be placed in an API Gateway?**

Avoid domain workflows, ledger decisions and long-lived business orchestration. Keep the gateway focused on routing and cross-cutting edge concerns such as TLS termination, authentication integration, rate limits and request shaping; domain authorization and invariants remain in the owning service.


## Service discovery and load balancing

Service discovery maps logical service names to healthy instances. It may be client-side (client obtains instance list and balances) or server-side (load balancer/proxy selects a target). Kubernetes Services provide stable virtual endpoints and route to ready pods; other platforms use registries or service meshes.

Load balancing can use round-robin, least connections, weighted routing, consistent hashing or locality-aware policies. Health checks must reflect readiness to serve traffic, not merely process liveness. Avoid sticky sessions unless necessary; stateless services and shared durable state simplify failover. Retries across load-balanced instances can amplify overload if not bounded.


**Further question: What is the difference between client-side and server-side load balancing?**

Client-side balancing lets the caller discover instances and choose a target; server-side balancing sends requests to a stable endpoint that distributes traffic. The choice affects client complexity, health propagation, connection reuse and failure handling. Both need timeouts and meaningful health checks.



## How do you identify a good microservice boundary?

Start from business capabilities, domain language, consistency requirements and ownership of data. A service should own a cohesive set of rules and the data needed to enforce them; avoid boundaries that require synchronous calls for every small step or shared writes to the same tables. Use domain events and explicit APIs for cross-boundary interaction.

Look for change patterns: capabilities that change for different reasons, need different scaling, or have distinct security and operational ownership may justify separation. A bounded context is a design signal, not an automatic command to create a deployable service. Validate boundaries through dependency maps, change history and failure scenarios.

**Further question: Why is sharing one database across independently deployed services risky?**

It couples their schemas and release cycles, allows one service to bypass another service's invariants and makes ownership unclear. Prefer service-owned data with APIs/events; if a shared database is temporarily necessary, enforce explicit schema ownership and migration contracts as a transition state.

**Further question: Should each microservice have its own database server?**

Not necessarily. The important boundary is ownership and independent control of data/schema, not one physical server per service. Multiple services can use separate databases or schemas on shared infrastructure when isolation, permissions, scaling and operational requirements are satisfied.

## Circuit Breaker states

Closed permits calls while recording outcomes. When configured failure/slow-call thresholds are crossed, Open rejects calls quickly for a wait period. Half-Open permits a limited number of probes; successful probes close the breaker, failures reopen it.

A breaker protects a caller from repeatedly waiting on a failing dependency. It does not replace timeouts, bulkheads or fallback design. Configure rolling windows, minimum call volume, slow-call duration and half-open permits from actual latency/error objectives. Avoid counting expected business rejections as dependency failures. A fallback must be semantically safe; returning a fake success can corrupt business state.


**Further question: Why should a circuit breaker not replace a timeout?**

A breaker reacts to observed failure rates and temporarily blocks calls, but an individual in-flight call can still hang without a deadline. Set bounded timeouts first; use the breaker to prevent repeated calls to an unhealthy dependency and define a safe fallback.


## Retry, timeout and backoff

Set an end-to-end deadline and allocate smaller budgets to each downstream call. Retry only failures likely to be transient, only when the operation is idempotent or protected by an idempotency key, and only within the remaining deadline. Use exponential backoff with jitter to prevent synchronized retry storms. Bound attempts and total retry time.

Do not retry validation errors, authorization failures or deterministic business rejections. A timeout does not prove the remote operation failed; it may have completed after the caller stopped waiting. For commands, persist a stable request identity and expose status/reconciliation for unknown outcomes.


**Further question: How do you distinguish a timeout from a definite command failure?**

A timeout means the caller did not receive a result within its deadline; the remote operation may have committed. Treat it as an unknown outcome until queried by a stable command/idempotency reference. A validated business rejection is a definite outcome; a transport timeout is not.


## Bulkhead and backpressure

Bulkheads isolate resource pools or concurrency budgets so one slow dependency does not consume all application capacity. Use separate bounded executors, semaphores or client connection pools for independent dependencies. Backpressure propagates overload to producers or rejects work before queues become unbounded.

Monitor active calls, pending queue depth, rejected tasks, pool wait, timeouts and per-dependency latency. A queue only delays overload if arrival rate remains above service rate; size it against latency and memory budgets, not as an unlimited buffer.


**Further question: How would you stop a single slow downstream from exhausting all request capacity?**

Give that dependency a bounded concurrency bulkhead, short deadline, bounded queue and circuit breaker; propagate cancellation where possible and return a controlled overload response. Keep separate capacity for unrelated dependencies and observe queue wait, in-flight calls, timeouts and rejection rates.


## Saga choreography versus orchestration

A Saga is a sequence of local transactions with compensating actions for business steps that cannot be rolled back atomically across services. In choreography, services react to events and emit subsequent events. In orchestration, a coordinator directs the workflow and records state.

Choreography reduces central workflow control but can make end-to-end flow harder to visualize, evolve and debug. Orchestration improves explicit state/timeout/retry management but introduces coordinator ownership and availability requirements. Compensation is a new business action, not a time reversal: a refund does not erase the original payment event.

Define durable workflow state, idempotent commands/consumers, timeout handling, retry policy, compensation semantics, unknown outcomes and reconciliation. Never assume event order across unrelated Kafka partitions.


**Further question: How do you choose Saga compensation semantics for a partially completed transfer?**

Define each step's durable state and whether its effect is reversible, compensatable or requires manual repair. A compensation is a new business action, not time travel; for financial postings it is usually a linked reversal/adjustment rather than deletion. Persist progress and make each step and compensation idempotent.


## Two-Phase Commit versus Saga

Two-Phase Commit coordinates participants through prepare and commit phases. It can provide atomic commit across enlisted transactional resources but may hold locks/resources while participants are prepared and requires compatible coordinator/resource support. It is rarely a practical default across independently deployed microservices.

Saga commits local transactions and uses compensations, improving autonomy and long-running workflow support at the cost of eventual consistency and more complex business state. Choose based on atomicity requirements, infrastructure support, duration and business semantics. Do not describe compensation as guaranteed rollback.


**Further question: When is two-phase commit appropriate?**

Use it only when all participants support a compatible transaction coordinator and the blocking/availability trade-offs are acceptable. Across independently operated services, a Saga with durable steps and compensations is often more practical, though it does not provide one global ACID transaction.


## How do you protect shared state across multiple service replicas?

A Java monitor or ReentrantLock coordinates threads only inside one JVM; it cannot protect a resource accessed by several service instances. For database-owned state, prefer database-enforced invariants such as unique constraints, version columns, row locks or atomic conditional updates. These remain authoritative even when requests arrive at different replicas.

A distributed lease can coordinate work that is not naturally protected by one database transaction, but it must handle expiry, pauses, network partitions and stale owners. Use fencing tokens validated by the protected resource, stable idempotency keys and reconciliation. Avoid introducing a distributed lock when a database constraint or atomic update expresses the invariant more simply.

**Further question: Why is a database constraint often stronger than an application-level distributed lock?**

The database constraint is enforced by the resource that owns the data and applies to every writer, including other services and maintenance jobs. A distributed lock only coordinates clients that obey the lock protocol; it cannot prevent a rogue or stale writer unless the database validates a fencing/version condition.

**Further question: When is a distributed lease appropriate?**

Use one when coordinating work across processes that cannot be protected by a single database transaction, such as scheduling a singleton maintenance task. The lease must expire safely, renew under a deadline and issue monotonically increasing fencing tokens; the protected resource must reject stale tokens.


## Distributed scheduler lock and leases

A distributed job lock can use a database lease row, advisory lock or vetted scheduler. Define owner identity, lease expiry, renewal, crash recovery and a monotonically increasing fencing token. A lease alone is insufficient: a paused worker may resume after its lease expired and another worker took ownership. Downstream writes should reject stale fencing tokens where possible.

Jobs must be idempotent because duplicate execution can occur around process pauses, network partitions and lease expiry. Monitor missed schedules, lease renewals, run duration and overlapping executions.


**Further question: What does a fencing token protect that a lease alone does not?**

A lease can expire while an old worker is paused; that worker may later resume and still attempt a write. A monotonically increasing fencing token lets the protected resource reject operations from stale lease holders. The resource must validate the token; a lock service alone cannot fence an external database or API.


## Prevent downstream slowness from exhausting request threads

Use strict connect/read/overall deadlines, bounded concurrency, bulkheads, bounded queues, circuit breakers and load shedding. Do not block servlet request threads indefinitely or retry without a budget. For non-interactive work, accept a durable command and process asynchronously. In Java 21, virtual threads reduce the cost of blocking concurrency but do not remove database/remote capacity limits.


**Further question: Why are unbounded queues dangerous?**

They convert overload into growing latency and memory pressure rather than rejecting work promptly. Bound queues and concurrency, apply deadlines and backpressure, and shed load with a controlled response before the process becomes unstable.


## Transactional outbox and eventual consistency

The dual-write problem occurs when a service commits a database change but fails before publishing its event, or publishes before the database transaction rolls back. A transactional outbox writes the business change and an outbox record in the same local database transaction. A separate dispatcher publishes records and marks/leases them for delivery.

Delivery is typically at-least-once: a crash after broker publish but before acknowledgement can publish again. Consumers must be idempotent using stable event IDs and durable deduplication. Monitor oldest pending event age, retry counts, lease expiry, poison records and publish failures. Outbox does not make the database and broker one atomic transaction; it makes intent durable and recoverable.


**Further question: Why can an outbox publisher send the same event more than once?**

A publisher can send successfully and crash before recording delivery, so it may send again after restart. Consumers must be idempotent using a stable event identity; outbox provides atomic recording with the database change, not exactly-once delivery to every consumer.


## CQRS and eventual consistency

CQRS separates command handling (state changes and invariant enforcement) from query models optimized for reads. It can improve independent scaling and read shape but adds projection lag, replay/versioning and operational complexity. Do not adopt it merely to create more services.

Eventual consistency means replicas/projections may converge after a delay. APIs should expose meaningful status, version or freshness metadata where needed. Reconciliation detects divergence; it is not a substitute for correct command-side invariants.


**Further question: When is CQRS unnecessary complexity?**

If read and write models are similar and scale independently without difficulty, a single model is simpler. CQRS is useful when read patterns, performance, security or domain semantics differ substantially; it introduces projection lag, rebuilds, schema evolution and reconciliation work.

