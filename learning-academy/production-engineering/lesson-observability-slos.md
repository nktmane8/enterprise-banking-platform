# Lesson — Production Observability: Metrics, Logs, Traces and SLOs

## Learning objectives

By the end of this lesson, you should be able to:
- distinguish monitoring, observability, telemetry and alerting;
- use RED and USE methods to localize a slow service;
- design useful metrics, structured logs and distributed traces;
- define SLIs, SLOs and error budgets for a banking API;
- correlate technical health with business outcomes without leaking sensitive data;
- investigate a multi-service latency incident and communicate the response.

## 1. Why observability matters

Monitoring tells us whether known failure conditions are occurring. Observability helps infer internal system state from emitted telemetry when the failure mode is not known in advance. Production systems need all three primary signals:

- **Metrics:** numeric time series used for trends, alerting and capacity analysis.
- **Logs:** timestamped event records with context for an individual operation.
- **Traces:** causal spans showing where a distributed request spent time.

No single signal is sufficient. A metric can reveal rising latency, a trace can identify a slow dependency, and correlated logs can explain the application decision or error.

## 2. RED and USE

For every request-driven service, track RED:

| Signal | Meaning | Example |
|---|---|---|
| Rate | Requests per unit time | transfer API requests/second |
| Errors | Failed requests or operations | HTTP 5xx and business failures, separately |
| Duration | Request latency distribution | p50, p95 and p99 |

For infrastructure and resources, use USE:

| Signal | Meaning | Example |
|---|---|---|
| Utilization | How busy a resource is | CPU, heap, connection-pool usage |
| Saturation | Work waiting for the resource | executor queue, pending DB connections |
| Errors | Resource-level failures | connection timeouts, disk/network errors |

Do not use averages alone. A healthy average can hide a severe p99 regression. Compare percentiles over consistent windows and segment by endpoint or dependency where cardinality permits.

## 3. Metrics design and cardinality

Useful service metrics include:
- request count, duration histogram and response/error count;
- active requests, rejected requests and executor queue depth;
- DB pool active/idle/pending connections, query latency and lock waits;
- Kafka consumer lag and age of oldest unprocessed record;
- JVM heap, allocation rate, GC pause and thread count;
- business outcomes such as transfer accepted, posted, rejected, pending and reconciled.

Use bounded labels such as service, environment, route template, method, status class and dependency. Never use customer IDs, account numbers, transaction IDs, raw URLs, email addresses or arbitrary exception messages as metric labels. Unbounded cardinality increases memory, storage and query cost and can make monitoring unusable.

A request counter should not mix technical HTTP success with business success. For example, an HTTP 200 may mean a transfer was accepted for asynchronous processing, not that money movement is complete.

## 4. Structured logging

Emit machine-readable events with a stable schema:
- timestamp and severity;
- service, environment and version;
- trace ID and correlation ID;
- route/operation and outcome code;
- duration and dependency name where relevant.

Use allowlists rather than logging complete request/response objects. Mask or omit PAN, CVV, Aadhaar, credentials, access tokens, full account numbers and sensitive AML case data. Keep correlation identifiers distinct from idempotency keys: correlation is for diagnosis; idempotency controls duplicate business effects.

Logs should explain state transitions and decisions without becoming the source of financial truth. The ledger and durable workflow records remain authoritative.

## 5. Distributed tracing

A trace represents one end-to-end operation. Each service contributes spans for meaningful work: API handling, authorization, database access, broker publish/consume and provider calls.

Propagate trace context across HTTP and messaging boundaries. For asynchronous processing, preserve trace/correlation context in message headers while also recording causation and event identity. A trace may be sampled or expire; durable business audit records must not depend on trace retention.

Look for:
- time spent waiting versus executing;
- repeated calls and retry amplification;
- slow DB or downstream spans;
- missing spans caused by uninstrumented boundaries;
- queue wait time between publish and consume.

Avoid high-cardinality or sensitive span attributes. Sampling policies should preserve enough error and high-latency traces for diagnosis without overwhelming telemetry storage.

## 6. SLIs, SLOs and error budgets

An **SLI** is a measured indicator of service behaviour. An **SLO** is a target for that indicator over a defined window. An **SLA** is an external commitment with business/legal implications; an internal SLO is not automatically an SLA.

Example for a synthetic transfer-status read API:
- SLI availability: eligible requests completed successfully / eligible requests.
- SLI latency: eligible requests completed within the agreed latency threshold.
- SLO example: 99.9% availability over a rolling 30-day window.

This is an illustrative target, not a production commitment. Define exclusions carefully, avoid hiding customer-visible failures, and separate read availability from financial posting correctness. A transfer-posting SLO must include durable outcome correctness and reconciliation, not merely HTTP response time.

An error budget is the permitted unreliability implied by the SLO. When consumed too quickly, reduce risky releases and prioritize reliability work. Do not use an error budget to justify violating ledger invariants or security controls.

## 7. Incident exercise — payment service p99 rises

**Scenario:** Payment API p99 latency rises sharply; some callers time out and retry.

1. Establish impact: affected routes, tenants/channels, regions and time window.
2. Check RED metrics and compare p50/p95/p99 with baseline.
3. Follow representative traces across gateway, payment, account, ledger, database and provider adapter.
4. Check USE signals: CPU, heap/GC, thread pools, queue depth, DB pool saturation, lock waits and network.
5. Inspect deployment/configuration changes and dependency error/latency.
6. Contain with bounded deadlines, admission control and bulkheads. Retry only operations proven safe to retry.
7. For a financial operation with an uncertain provider outcome, record UNKNOWN and reconcile; do not infer FAILED from a timeout.
8. Recover gradually and verify backlog drain, business totals and ledger invariants.

## 8. Alerting principles

- Alert on user impact and actionable symptoms, not every noisy metric.
- Prefer multi-window burn-rate alerts for important SLOs.
- Include service, symptom, impact, dashboard, runbook and owner in each alert.
- Separate page-now incidents from tickets and capacity warnings.
- Avoid alerts on every individual exception or transient spike.
- Test alert delivery and runbook steps; an alert that nobody can action is not operational coverage.

## 9. Java 17 / Spring Boot implementation mapping

For this platform, use Spring Boot Actuator and Micrometer for application metrics, and OpenTelemetry-compatible instrumentation/export for traces. Keep instrumentation configuration externalized. Instrument the HTTP server/client, database and messaging boundaries; add business counters only where their meaning is precise.

Illustrative Micrometer counter:

```java
@Component
public class TransferOutcomeMetrics {
    private final Counter posted;

    public TransferOutcomeMetrics(MeterRegistry registry) {
        this.posted = Counter.builder("banking.transfer.outcomes")
                .description("Number of transfers reaching the posted outcome")
                .tag("outcome", "posted")
                .register(registry);
    }

    public void recordPosted() {
        posted.increment();
    }
}
```

This is a small instrumentation example, not a complete production metrics design. Do not add customer, account, transfer or idempotency identifiers as tags. Ensure counters are incremented at the correct durable business transition and are not double-counted on message redelivery.

## 10. Test checklist

- Verify metrics are emitted for success, validation failure and dependency failure.
- Verify metric labels are bounded and contain no personal or financial identifiers.
- Verify trace context propagates through synchronous and asynchronous boundaries.
- Verify logs redact secrets and sensitive fields.
- Verify a simulated slow dependency is visible in latency histograms and traces.
- Verify an alert fires for sustained SLO burn and includes a usable runbook.
- Verify telemetry exporter failure does not break the banking request path.
- Verify business metrics reflect durable state transitions, not merely HTTP responses.

## Senior interview questions

1. How would you diagnose high p99 latency when CPU utilization is low?
2. Why can adding a customer ID label to a Prometheus metric destabilize monitoring?
3. How do you preserve trace context across Kafka while keeping business audit independent?
4. What is the difference between an SLI, SLO and SLA?
5. Why is HTTP 200 insufficient as a transfer-success metric?
6. How would you alert on a service that is consuming its error budget too quickly?
7. How do you make telemetry failure non-fatal to a financial transaction?

### Suggested answers

1. Low CPU with high p99 often points to waiting: database locks/pool exhaustion, network or downstream latency, thread-pool starvation or queueing. Trace slow requests and compare dependency latency, pool/queue saturation and thread states before changing capacity.
2. A customer ID label creates a time series per customer and can multiply cardinality, memory, storage and query cost. Keep metric labels bounded; put identifiers in access-controlled logs/traces when justified.
3. Propagate trace context in Kafka headers and create producer/consumer spans, while sampling and redacting appropriately. Keep the financial audit record as a separate durable business record with its own retention, access and completeness guarantees.
4. An SLI is a measured indicator of service behaviour; an SLO is the target for that indicator over a window; an SLA is an external commitment that may carry remedies or consequences.
5. HTTP 200 can mean only that a request was accepted or a status query succeeded. Transfer success must reflect the durable business outcome, including required ledger posting and reconciliation state.
6. Use multi-window burn-rate alerts against the defined SLO so fast, sustained error-budget consumption pages promptly while slower burns route actionable work. Include impact, dashboard, runbook and owner; do not alert on an isolated noisy sample.
7. Keep export asynchronous and bounded so exporter/network failure cannot block or roll back the financial transaction. Drop or buffer telemetry within limits and report exporter health separately; never make audit or ledger durability depend on a metrics backend.

## References

- [OpenTelemetry documentation](https://opentelemetry.io/docs/)
- [Micrometer documentation](https://docs.micrometer.io/)
- [Spring Boot Actuator documentation](https://docs.spring.io/spring-boot/reference/actuator/)
- [Google SRE Workbook — Implementing SLOs](https://sre.google/workbook/implementing-slos/)

