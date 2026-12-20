# Kafka Dead-Letter Recovery and Controlled Replay

**Status:** Proposed solution design; automatic DLT replay is not implemented. Existing DLT handling and broker-backed tests must be re-inspected before implementation.  
**Scope:** Safe, observable, bounded recovery of synthetic events; no claim of exactly-once end-to-end processing.

## 1. Problem and risk analysis

A DLT prevents endless retry loops but does not restore business processing. Manual replay without safeguards can duplicate ledger effects, reorder dependent events, bypass validation, repeatedly poison a partition or destroy the evidence needed to explain the failure.

Assume at-least-once delivery. Duplicate delivery is normal; producer idempotence alone does not make a database update plus Kafka publish exactly once.

## 2. Design principles

- Replay is a new controlled attempt, not erasure of history.
- Preserve original event identity and sanitized failure metadata.
- Re-enter the normal consumer validation and application path.
- Never bypass authorization, schema validation, domain rules or idempotency.
- Bound replay volume, rate and attempts; make it auditable and stoppable.
- Define per-event ordering and replay eligibility.

## 3. Recommended architecture

### 3.1 DLT envelope

Preserve original key/value/headers where safe, plus:
- original topic, partition and offset;
- stable event ID and schema version;
- first-seen and dead-letter timestamps;
- correlation/trace ID;
- sanitized exception category and summary;
- retry count and consumer/handler identity;
- replay count and prior replay references.

Do not store secrets, bearer tokens or unredacted personal/financial data in headers. Apply retention and access controls to DLT topics.

### 3.2 Replay control plane

Add an administrative replay use case with:
- dedicated permission, not ordinary customer access;
- inspect/dry-run mode showing event identity, schema and eligibility;
- selection by event ID or bounded time/partition range;
- mandatory operator identity and reason/ticket reference;
- maximum batch size and replay rate;
- approval for high-impact event classes;
- pause, cancel and resumable job state;
- durable audit of selection, approval, attempts and outcomes.

Do not expose an endpoint accepting arbitrary serialized payloads. Select existing DLT records by stable identifier and republish through a controlled adapter.

### 3.3 Idempotency and financial safety

Every business event needs a stable event ID. The consumer should persist processing identity in an inbox/deduplication table in the same database transaction as business side effects where possible. A replay of an already-applied event must be acknowledged without repeating the effect.

For non-transactional external effects, use an outbox/inbox or explicit effect state machine and reconciliation. For order-dependent streams, preserve partition key and sequence semantics. A historical event may no longer be valid after later aggregate events; define repair, compensation or rebuild instead of blindly inserting it into a live topic.

### 3.4 Replay state machine

Suggested job states:

REQUESTED -> VALIDATED -> APPROVED -> RUNNING -> COMPLETED / PARTIALLY_FAILED / CANCELLED

Record-level outcomes include REPUBLISHED, ALREADY_PROCESSED, REJECTED_SCHEMA, REJECTED_POLICY, FAILED_PUBLISH and FAILED_PROCESSING. Bound retries; a replayed failure returns to a designated DLT with lineage metadata, not an infinite loop.

Use unique replay job/attempt IDs and fencing or optimistic locking so two workers cannot run the same job concurrently.

## 4. Recovery workflow

1. Inspect the DLT record and sanitized failure reason.
2. Confirm the defect is fixed and schema compatibility is understood.
3. Run dry-run eligibility and duplicate checks.
4. Obtain required approval and record reason/ticket.
5. Replay a small bounded batch, preserving key and lineage.
6. Observe consumer lag, failures, duplicate suppression and domain invariants.
7. Pause on error thresholds or unexpected side-effect signals.
8. Reconcile affected aggregate state before widening the batch.
9. Close the job with outcomes and retained audit evidence.

## 5. Alternatives

| Option | Assessment |
|---|---|
| Manual copy of DLT messages | Emergency fallback only; weak repeatability and auditability. |
| Blind automatic replay of all DLT records | Reject; risks poison loops, duplicate effects and reordering. |
| Controlled replay service | Recommended; bounded, observable and auditable. |
| Separate repair topic/consumer | Useful for transformation or rebuild, but requires explicit versioning and reconciliation. |

## 6. Implementation plan

1. Inventory topics, DLT naming, retry policy, error handler, envelope, event IDs and operator procedure.
2. Define replayability and ordering rules per event type with domain owners.
3. Add durable inbox/deduplication state atomic with database side effects.
4. Implement replay job persistence, authorization, dry-run, approval and audit.
5. Implement bounded publisher with original key, event ID and replay lineage.
6. Add fencing, pause/cancel, retry caps and failure circuit breaker.
7. Add broker-backed tests for success, duplicates, publish failure, consumer failure, poison loops, concurrent requests and restart.
8. Document runbook, ACLs, retention, monitoring and emergency fallback.

## 7. Acceptance criteria

- [ ] DLT records retain stable identity and sanitized failure lineage.
- [ ] Replay is authorized and attributable to an operator/service identity.
- [ ] Dry-run reports eligibility and duplicates without publishing.
- [ ] Batches, rates and retries are bounded.
- [ ] Concurrent attempts cannot run the same replay job without fencing.
- [ ] Replayed events pass normal consumer validation and authorization.
- [ ] Already-applied events do not repeat financial/non-idempotent effects.
- [ ] Key/partitioning intent and ordering policy are preserved or explicitly repaired.
- [ ] Failed replay is visible and cannot loop indefinitely.
- [ ] Restart, broker outage, publish-ack uncertainty and partial batch failure are tested.
- [ ] Audit, alerts, lag monitoring and operator runbook are complete.

## 8. Residual risk

Some historical events become semantically invalid after later state changes and need domain-specific repair, compensation or rebuild. Automatic replay should be enabled only for explicitly classified event types with proven idempotency and ordering rules.
