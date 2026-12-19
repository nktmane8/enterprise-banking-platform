# Messaging and Kafka — Interview Questions and Model Answers

This is a general-purpose technical interview reference. Questions are technology-focused; answers explain mechanisms, design choices, edge cases and operational implications. Examples use neutral domain terminology and synthetic data.

## How to answer technical questions

1. State the core concept precisely.
2. Explain the internal mechanism, not just the definition.
3. Give a small implementation or production example.
4. Cover complexity, correctness and important edge cases.
5. Explain trade-offs and when another approach is preferable.
6. Close with operational considerations where relevant.

Do not claim a tool, framework feature or production experience unless you can explain and substantiate it.

---

## How do you make Kafka consumers idempotent?

**Model answer**

Use a stable event ID and persist it under a unique constraint in the same database transaction as the business effect. If the ID already exists, skip the duplicate safely. Commit offsets only after durable processing. Design for a crash after database commit but before offset commit.

---

## At-least-once versus exactly-once delivery?

**Model answer**

At-least-once permits redelivery, so consumers must be idempotent. Kafka transactions can provide exactly-once semantics within Kafka read-process-write workflows, but do not make arbitrary database or external payment side effects exactly once. Use outbox/inbox, idempotency keys and durable state transitions for end-to-end business correctness.
