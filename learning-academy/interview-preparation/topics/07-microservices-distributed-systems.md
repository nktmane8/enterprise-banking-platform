# Microservices and Distributed Systems — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## Answer quality

Substantial answers should naturally explain the concept, internal mechanism, practical implementation, correctness/performance and edge cases, alternatives, and relevant production operations. Tailor depth to the topic and include useful Senior/Staff/Architect-level follow-up questions. Do not expose this editorial guidance as a formula in the answer itself.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.
---

## REST/gRPC versus Kafka/RabbitMQ?

**Model answer**

REST is broadly interoperable request/response; gRPC provides typed contracts and efficient HTTP/2 transport. Kafka is a durable partitioned event log suited to replay and high-throughput streams. RabbitMQ provides flexible broker routing and queue semantics. Choose based on latency, ordering, replay, coupling and operational needs.

---

## REST versus SOAP?

**Model answer**

REST is an architectural style commonly using HTTP resources; it is not a wire protocol. SOAP is a formal XML messaging protocol with envelopes and fault structure plus WS-* standards. REST often suits web APIs; SOAP can fit strict legacy enterprise contracts and WS-Security requirements.

---

## Explain Circuit Breaker states.

**Model answer**

Closed permits calls and records outcomes. Open rejects calls quickly after thresholds are crossed. Half-Open allows a limited number of probes to test recovery. Configure failure/slow-call windows and wait duration based on workload; pair with timeouts and bulkheads.

---

## Saga choreography versus orchestration?

**Model answer**

A Saga coordinates local transactions and compensating actions. Choreography has services react to events; orchestration uses a coordinator to direct steps. Choreography reduces central control but can be harder to trace; orchestration improves visibility but adds coordinator ownership and availability concerns.

---

## Two-Phase Commit versus Saga?

**Model answer**

2PC coordinates prepare/commit and can hold resources while waiting, making it difficult across independently operated services. Saga uses local commits and compensations, accepting eventual consistency. Choose based on infrastructure support, workflow duration and business semantics.

---

## Optimistic versus pessimistic locking?

**Model answer**

Optimistic locking uses a version column and detects conflicting writes at update/commit; it suits low-conflict workloads. Pessimistic locking acquires database locks earlier and can block other transactions. Keep transactions short and handle conflicts/deadlocks explicitly.

---

## How do you stop multiple instances running the same scheduled job?

**Model answer**

Use a database lease/lock or a vetted distributed scheduler mechanism. Define owner, lease expiry, fencing token and crash recovery. Make the job idempotent because duplicate execution can still occur around lease expiry or partitions.

---

## How do you prevent thread exhaustion when a downstream service slows down?

**Model answer**

Set strict connect/read/request deadlines, bounded pools and queues, concurrency limits, bulkheads and circuit breakers. Avoid unbounded retries. Move non-interactive work to durable messaging. Monitor active threads, queue depth, pool saturation, timeouts and downstream latency.
