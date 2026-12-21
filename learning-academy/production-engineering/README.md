# Production Engineering Scenario Playbook

This track turns real-world production incidents and scale challenges into repeatable engineering exercises. Every scenario covers symptoms, business impact, detection, containment, diagnosis, recovery, prevention, tests, observability and an interview-ready explanation.

**Operating rule:** protect customer funds and data first. Preserve evidence. Prefer safe degradation over uncontrolled retries. A timed-out financial operation is an unknown outcome, not proof of failure. Use synthetic data and simulated providers only.

## Scenario catalogue

| ID | Production scenario | Core engineering themes |
|---|---|---|
| P01 | A microservice becomes slow | Latency budgets, profiling, dependency isolation, thread and connection pools |
| P02 | Millions of transactions arrive during a peak | Capacity modelling, partitioning, batching, backpressure and admission control |
| P03 | A Kafka/RabbitMQ consumer is down | Durability, redelivery, lag, replay and idempotent processing |
| P04 | Duplicate payment or event delivery | Idempotency keys, unique constraints, inbox/outbox and atomicity |
| P05 | AML alert and suspicious-activity workflow | Risk signals, case management, audit, privacy and human review |
| P06 | Payment provider times out after accepting a request | Unknown outcome, status enquiry and reconciliation |
| P07 | Database latency, lock contention or pool exhaustion | Query plans, transaction scope, indexes and isolation |
| P08 | Redis is unavailable or serves stale data | Cache fallback, source of truth and safe degradation |
| P09 | Kafka consumer lag grows continuously | Throughput, partition keys, hot partitions and processing bottlenecks |
| P10 | Poison message blocks progress | Retry classification, bounded retry, DLQ, quarantine and replay |
| P11 | A downstream service is unavailable | Timeouts, circuit breaker, bulkhead and fallback |
| P12 | A deployment introduces a defect | Canary/blue-green, health checks, rollback and compatibility |
| P13 | A transfer is debited but the response is lost | Durable workflow, ledger invariants and reconciliation |
| P14 | Two transfers compete for the same balance | Concurrency control, conditional updates and locking |
| P15 | Outbox publisher crashes between publish and mark-sent | At-least-once delivery and duplicate handling |
| P16 | Fraud/AML rules produce excessive false positives | Precision/recall, explainability, governance and review |
| P17 | A scheduled batch misses its SLA | Checkpointing, restartability and idempotent chunks |
| P18 | A region or availability zone fails | Failover, RTO/RPO, consistency and DR exercises |
| P19 | Credentials or customer data appear in logs | Containment, rotation, masking and access audit |
| P20 | API traffic spikes or abusive clients overload a service | Rate limits, quotas, WAF, tenant fairness and admission control |

## P01 — A microservice becomes slow

### Incident brief
Payment API p95 latency rises from its baseline to several seconds; p99 is worse. CPU may be high or low. Requests time out and callers retry, amplifying load.

### Triage sequence
1. Establish blast radius: one endpoint, instance, dependency, zone or all traffic?
2. Compare RED metrics: request rate, error rate and duration. Inspect p50/p95/p99, not averages alone.
3. Follow distributed traces across gateway, Payment, Account, Ledger, database and provider adapter.
4. Check saturation: CPU, heap, GC pauses, thread pools, queues, DB connections, locks, network and file descriptors.
5. Compare dependency latency/error rates and inspect deployments, config and traffic shifts.
6. Capture thread dumps/JFR where appropriate; inspect blocked threads, lock contention, hot methods and allocation pressure.
7. Check query plans, slow queries, row-lock waits, N+1 queries and transaction duration.

### Containment and recovery
- Apply bounded timeouts and propagate deadlines; do not wait indefinitely.
- Use circuit breakers and bulkheads to isolate failing dependencies.
- Reject or queue excess work with explicit capacity limits; never create unbounded queues.
- Disable non-critical enrichment only when a documented safe fallback exists.
- Reduce retries; use exponential backoff with jitter and retry budgets.
- Scale only after identifying the bottleneck and confirming downstream capacity.
- Fix the measured bottleneck, deploy progressively, compare p95/p99 and verify financial correctness.

**Interview challenge:** Why can adding Payment instances make an overloaded database even slower?

**Suggested answer:** Each added instance can increase concurrent requests and database connections, raising lock contention, I/O and queueing at the actual bottleneck. Scale only within bounded connection/concurrency budgets; measure the database and downstream capacity before adding application replicas.

## P02 — Millions of transactions during a peak

Assume a synthetic peak of 5 million payment requests in a defined business window. This is an exercise assumption, not a claim about current platform capacity.

### Capacity model
- Average arrival rate = total requests / duration. Peak arrival rate must be measured or explicitly modelled.
- Estimate payload size, read/write ratio, downstream calls, DB writes, event fan-out and retry amplification.
- Include skew: hot accounts or merchants can dominate a partition or database key.
- Measure sustainable throughput at the target latency and error budget for every component.
- Include failure headroom and dependency capacity. The slowest constrained dependency limits system throughput.

### Architecture controls
- API Gateway: authentication, quotas, per-client rate limits and admission control.
- Payment: stateless horizontal scale, bounded concurrency and durable workflow state.
- Ledger: transactional strongly consistent posting with DB-enforced invariants; cache is never debit authority.
- Database: workload-aligned indexes, short transactions, connection-pool limits; partition only when evidence supports it.
- Kafka: partition keys selected for ordering and distribution; monitor hot partitions and consumer lag.
- Consumers: bounded concurrency, batch size and poll/processing time; commit offsets only after durable processing.
- Cache: accelerate eligible reads only; define staleness and invalidation policy.
- Operations: capacity headroom, queue-depth alerts and tested overload behaviour.

Do not claim Kafka, Redis or Kubernetes automatically makes a system scalable. Partition count, key distribution, disk, network, DB write capacity and consumer processing all matter.

### Exercise
Run steady, burst, ramp-up, hot-key, and dependency-slowdown profiles. Record throughput, p95/p99, error rate, queue lag, DB saturation, GC and backlog drain time. Test graceful rejection.

## P03 — A message consumer is down

### Incident brief
A Kafka or RabbitMQ consumer group has no healthy worker. Messages accumulate; loss and duplicate financial effects are unacceptable.

### Immediate response
1. Determine whether broker and durable storage are healthy.
2. Check consumer health, crash loops, deployment, credentials, network and schema compatibility.
3. Measure backlog/lag, oldest message age, partition ownership, retry queues and DLQ rate.
4. Identify whether failure occurred before processing, during processing, or after business commit.
5. Restore a compatible consumer; do not blindly reset offsets or purge queues.

### Correct processing model
- Persist business state and an inbox/deduplication record in one local DB transaction where possible.
- Acknowledge/commit only after durable business processing.
- Crash after DB commit but before broker acknowledgement causes redelivery; inbox makes it safe.
- Use bounded retries with backoff/jitter for transient errors.
- Route poison or non-retryable messages to controlled DLQ/quarantine with alerting and ownership.
- Replay only after root cause is understood, with idempotency and rate controls.

Kafka offset commits and RabbitMQ acknowledgements have different mechanics. Respect the selected broker's delivery and ordering model.

### Recovery
Estimate drain time from backlog and sustainable excess throughput. Restore capacity gradually to avoid overwhelming the DB or downstream services. Monitor age of oldest message, not queue count alone.

## P04 — Idempotency: duplicate requests and event delivery

### Business requirement
A client retries a transfer because its response was lost. The same logical command must not create a second debit, journal or payment.

### API pattern
- Client sends an idempotency key scoped to authenticated customer/tenant and operation.
- Persist key, request fingerprint, state, resource/result reference and expiry policy.
- Enforce uniqueness in the database; in-memory maps are insufficient across replicas or restarts.
- Same key + same request returns original result or current operation state.
- Same key + different request returns conflict; never silently reuse it.
- Concurrent requests for the same key serialize through a unique constraint or equivalent atomic claim.

### Event-consumer pattern
Use an inbox table with a unique constraint on stable event identity (and consumer identity where appropriate). Insert inbox marker and apply business state change in the same local transaction. Duplicate event becomes a no-op with an observable duplicate metric.

### Boundaries
- Idempotency is not exactly-once delivery.
- Broker deduplication alone does not guarantee exactly-once business effects.
- A cache lock alone is not durable financial correctness.
- Define retention based on retry windows, replay policy and business/legal requirements.
- Correlation ID and causation ID are not idempotency keys.

### Required tests
Sequential duplicate, concurrent duplicate, same key/different payload, crash before commit, crash after DB commit before acknowledgement, retry after deployment, and replay after retention expiry.

## P05 — AML: suspicious-activity and case-management workflow

### Purpose and boundary
Anti-Money Laundering (AML) controls help institutions identify, assess and handle potentially suspicious activity under applicable laws, regulations and approved compliance programmes. A rule hit is not proof of wrongdoing. Software supports governed workflows; qualified compliance staff own policy and decisions.

### Illustrative synthetic signals
- Transaction velocity or value unusual relative to an approved customer risk profile.
- Rapid movement through multiple accounts or instruments.
- Structuring-like patterns warranting review under applicable policy.
- Unusual geography, counterparties or channel patterns.
- Sanctions/PEP screening matches requiring controlled resolution.
- Behaviour inconsistent with known customer activity.

These examples are not sufficient to determine suspicion. Rules, thresholds, typologies, reporting obligations and timelines must be owned by qualified compliance teams and checked against current applicable requirements.

### Reference workflow
1. Ingest permitted transaction and customer-risk signals.
2. Apply versioned rules and/or approved models.
3. Create an alert with rule/model version, evidence references, reason codes and traceability.
4. Deduplicate correlated alerts and prioritize under approved risk policy.
5. Assign a case to an authorized analyst.
6. Record investigation notes, evidence, decisions, approvals and timestamps.
7. Escalate under maker-checker / segregation-of-duties controls where required.
8. Where legally required and authorized, support reporting to the competent authority through a controlled process.
9. Retain records under approved retention and access policies; monitor rule/model outcomes.

### Architecture
- Event ingestion from transaction and customer domains using governed data contracts.
- Feature computation with event-time and late-arrival handling, lineage and provenance.
- Rules/model service isolated from ledger posting.
- Alert and case-management service with durable state.
- Restricted analyst UI with RBAC/ABAC, MFA, access logging and field-level masking.
- Audit trail for rule version, evidence, reviewer actions and decisions.
- Secure reporting adapter; no uncontrolled external submission directly from a model.
- Data lineage, retention, encryption and tightly restricted exports.

### Safety, privacy and governance
- Minimize sensitive data and restrict access on a need-to-know basis.
- Do not expose case existence, investigation status or reporting decisions to unauthorized parties; follow applicable confidentiality and anti-tipping-off requirements.
- Preserve explainable reasons and evidence provenance; avoid unreviewable adverse decisions from black-box scores.
- Govern false positives, false negatives, drift, bias and rule changes.
- Keep AML alerting separate from automatic account blocking unless a separately approved legal/policy control authorizes that action.
- Use synthetic data only. Never commit real SARs, customer identities, account numbers or investigation notes.

### AML test scenarios
- Rule triggers and creates one alert.
- Duplicate event does not create duplicate case work.
- Late-arriving event is evaluated under versioned policy.
- False-positive disposition requires authorized reason.
- Unauthorized analyst cannot view or export restricted case data.
- Rule/model version and evidence references remain reproducible.
- Reporting requires approval and leaves an audit record.
- Service outage queues events durably without silent drops.

**Regulatory entry points:** current RBI KYC Direction and amendments, FIU-IND official guidance, applicable Prevention of Money-laundering Act/Rules and institution compliance/legal interpretation. Verify applicability for the specific regulated entity and use case.

## Additional scenarios P06–P20

### P06 — Payment provider timeout after accepting request
Treat outcome as UNKNOWN. Query provider status using stable reference; do not blindly retry a potentially accepted payment. Keep durable state, reconcile later and transition only on verified evidence.

### P07 — Database latency, lock contention or pool exhaustion
Inspect pool pending/active counts, query plans, lock waits, transaction duration, slow SQL and connection leaks. Bound concurrency and transaction scope. More application replicas can worsen pool exhaustion.

### P08 — Redis unavailable or stale
Use explicit cache-aside fallback only for safe reads. Protect DB with rate limits, request coalescing and bounded concurrency. Never authorize debits from stale cached balances.

### P09 — Consumer lag grows continuously
Compare ingress and processing rates; inspect partition skew, hot keys, slow dependencies, batch sizes, poll interval and rebalance churn. Add consumers only up to useful partition parallelism and downstream capacity.

### P10 — Poison message
Classify transient vs permanent errors. Apply bounded retry; quarantine malformed or unsupported messages with payload protection, reason, owner and replay procedure. DLQ is not a graveyard.

### P11 — Downstream unavailable
Use deadline propagation, circuit breaker, bulkhead and safe fallback. Define which operations may queue and which must fail fast. Reopen gradually and observe recovery.

### P12 — Defective deployment
Use readiness/liveness correctly, progressive traffic shifting, backward-compatible schema changes and rollback. Do not roll back blindly if a migration or event schema is not backward compatible.

### P13 — Debit succeeded but response lost
Return/recover the same operation by idempotency key. Reconcile payment state and ledger postings. Never create a second debit to make the UI appear successful.

### P14 — Concurrent transfers compete for balance
Enforce the available-balance invariant in the database transaction using appropriate locking or conditional updates. Test two simultaneous debits and verify no overspend.

### P15 — Outbox publisher crash
Publish may have succeeded even if sent-marker update did not. Expect duplicate publication; consumers must be idempotent. Monitor oldest unpublished row and publisher retries.

### P16 — False-positive AML/fraud spike
Measure precision, recall, alert volumes, case backlog and segment drift. Version rules/models, use analyst feedback with governance, and do not silently relax controls to reduce workload.

### P17 — Batch misses SLA
Use checkpoints, restartable chunks, idempotent writes, bounded parallelism and reconciliation totals. Define restart and partial-completion semantics.

### P18 — Zone/region failure
Exercise failover, RTO/RPO, replication lag, DNS/routing, secrets and dependencies. Verify consistency and duplicate protection after failover; backups alone do not prove DR readiness.

### P19 — Sensitive data in logs
Restrict access, preserve incident evidence, remove exposure, rotate affected secrets, assess data scope and follow incident/legal notification procedures. Add structured logging allowlists and automated tests.

### P20 — API abuse or traffic spike
Apply authentication, per-client quotas, rate limits, WAF/bot controls, fair scheduling and admission control. Return explicit retry guidance; protect critical banking operations from noisy neighbours.

## Cross-cutting observability

Every critical flow should expose:
- RED: rate, errors and duration (p50/p95/p99).
- USE: utilization, saturation and errors for infrastructure.
- Queue depth, consumer lag and oldest message age.
- DB pool active/idle/pending, query latency, lock waits and deadlocks.
- JVM heap, allocation rate, GC pause, thread count and blocked threads.
- Distributed traces with trace ID, correlation ID and causation ID.
- Business metrics: accepted, posted, rejected, pending, reversed and reconciled amounts/counts.

Never put PAN, Aadhaar, credentials, CVV, access tokens, full account numbers or sensitive AML case content in logs, traces or metric labels.

## Resilience controls and trade-offs

| Control | Protects against | Limitation |
|---|---|---|
| Timeout + deadline propagation | Hung dependency calls | Timeout does not prove remote operation failed |
| Circuit breaker | Repeated calls to unhealthy dependency | Does not queue or recover work |
| Bulkhead | One workload consuming all resources | Needs sizing and isolation |
| Retry with backoff/jitter | Transient faults | Can amplify overload; only retry safe operations |
| Rate limit/admission control | Overload and unfairness | Rejected work needs clear client semantics |
| Durable queue | Temporary consumer outage | Backlog still needs capacity and age monitoring |
| Outbox/inbox | DB-to-message dual-write and duplicate processing | Needs cleanup, monitoring and replay strategy |
| DLQ/quarantine | Poison message isolation | Must have ownership and replay policy |
| Reconciliation | Unknown or inconsistent outcomes | Must be a first-class workflow |
| Autoscaling | Variable load | Can amplify downstream saturation |

## Incident communication template
- Impact: affected journeys, aggregate customer impact, money movement and time window.
- Detection: alert, SLO and first observed signal.
- Current state: known, unknown and still being verified.
- Containment: actions taken and their risks.
- Recovery: evidence processing is safe and backlog is draining.
- Reconciliation: unmatched, pending and duplicate outcomes.
- Root cause: technical and contributing factors.
- Prevention: code, capacity, alerting, tests and operational changes.
- Follow-up owner and due date.

## Learning and implementation sequence
For every scenario:
1. Understand business impact and invariants.
2. Draw sequence and failure-state diagrams.
3. Define SLOs, capacity assumptions and measurable acceptance criteria.
4. Implement a controlled failure simulation.
5. Write unit tests first for domain invariants and retry/idempotency decisions.
6. Add integration tests only after unit-test gate passes.
7. Continue black-box, white-box, API, UI and E2E testing in the project testing order.
8. Run controlled load, chaos and recovery experiments in an isolated environment.
9. Document dashboards, alerts, runbooks and rollback steps.
10. Defend the design in a senior/staff/architect interview.

## Definition of done for each scenario
Each scenario must include an incident brief, architecture/sequence diagram, runbook, unit/integration/contract/load/chaos/security test cases, SLO and dashboard definitions, and implementation only when selected in the application roadmap. Mark work accurately as planned, simulated, implemented, tested or operationally validated.

## Registry and traceability

See the [149-row skills-matrix crosswalk](../SKILLS_MATRIX_CROSSWALK.csv), [canonical lesson registry](../LESSON_REGISTRY.md) and [authoritative references/version baseline](../REFERENCES_AND_VERSION_BASELINE.md). This index is navigation only; consult the matrix's independent Learning, Application and Operations statuses before treating a topic as complete.
