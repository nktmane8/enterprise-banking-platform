# BFS 03 — Transfer requests and idempotency foundations

## Learning outcomes

By the end of this lesson, you should be able to explain why payment clients retry requests, why a timeout does not prove that a transfer failed, the difference between an idempotency key and a request fingerprint, why the same key with a different payload must be rejected, why an in-memory map is not a production idempotency solution, and how a database uniqueness constraint coordinates concurrent requests.

## 1. The production problem

A customer submits a transfer request. The bank processes it, but the network connection breaks before the response reaches the mobile application. The application cannot know whether the bank completed the transfer.

If the customer retries and the bank treats the retry as a new command, the customer may be debited twice.

The correct response is not to blindly retry the financial movement. The system must identify whether the retry represents the same logical command and return or resume the original operation.

## 2. Idempotency key versus fingerprint

- Idempotency key: client-provided identifier for one logical operation, scoped to the authenticated customer/client.
- Request fingerprint: deterministic digest of the business-significant request fields.
- Transfer ID: server-generated identity of the accepted transfer operation.

The key answers: "Have I seen this logical operation before?"
The fingerprint answers: "Is this retry carrying the same business instruction?"

Expected outcomes:

| Situation | Expected behaviour |
|---|---|
| New key | Reserve and process a new transfer |
| Same key, same payload, completed | Return the original result |
| Same key, same payload, still processing | Return the existing processing state |
| Same key, different payload | Reject with a conflict |
| Concurrent first submissions | One durable reservation wins |

## 3. Why fingerprint canonicalization matters

JSON bodies can represent equivalent values differently. For example, 100.0 and 100.00 are the same monetary value when currency precision rules allow both.

The platform canonicalizes the decimal value before hashing. It includes the customer, source and destination accounts, currencies and amount. It does not include the idempotency key itself.

A version marker is part of the canonical input so future changes can be introduced deliberately.

## 4. What the Java domain currently validates

The transfer request domain currently:
- Requires customer, key, source/destination account IDs, currencies and amount.
- Rejects the same source and destination account.
- Rejects cross-currency requests until an FX workflow exists.
- Requires the amount currency to match the source currency.
- Computes a deterministic SHA-256 request fingerprint.

This is request-domain validation only. It does not debit accounts, post ledger entries or persist idempotency state.

## 5. Why a ConcurrentHashMap is not enough

An in-memory map disappears on process restart and is not shared by multiple application instances. Even a thread-safe local map cannot coordinate two pods.

The production design needs a durable uniqueness boundary, normally a database unique constraint scoped by authenticated customer/client and idempotency key. The insert/claim must be atomic. A concurrent duplicate must observe the existing reservation rather than run the transfer again.

The idempotency record, transfer state and ledger posting need carefully designed transaction boundaries. Remote provider calls need an outbox/workflow and reconciliation because a database transaction cannot include a remote system.

## 6. Practical exercise

1. Submit the same ₹500 transfer twice with the same key.
2. Change only the amount but reuse the key.
3. Submit the same amount with a different key.
4. Explain what should happen if the first request is still processing.
5. Explain what changes when two application pods receive the same key simultaneously.

## 7. Senior interview questions

- Why is an idempotency key not sufficient without a request fingerprint?
- Why should the key be scoped to the authenticated customer or client?
- How does a unique constraint resolve concurrent first requests?
- What should the API return for an in-progress duplicate?
- Why is a payment timeout an unknown outcome?
- How do you coordinate ledger posting and idempotency completion?
- Why can you not promise exactly-once processing across a remote provider?

## Completion checklist

- [ ] Explain key, fingerprint and transfer ID separately.
- [ ] Explain same-key/same-payload and same-key/different-payload behaviour.
- [ ] Explain why a local in-memory map fails across pods and restarts.
- [ ] Trace a timed-out ₹500 transfer retry.
- [ ] Review the implementation and unit tests before moving to durable persistence.

### Suggested answers

1. The key identifies a logical attempt, but not its contents. A fingerprint binds the key to the business-significant payload so a changed amount or beneficiary is rejected rather than mistaken for a retry.
2. Scope the key to the authenticated customer/client so tenants cannot collide or discover one another's operations. Derive scope from trusted identity, not an untrusted request field.
3. A database unique constraint makes reservation atomic: one concurrent insert wins. Losers load the existing record and return its state instead of performing a second transfer.
4. Return the existing operation and its current status, optionally with retry guidance. Do not start another debit; the exact HTTP representation is an API contract.
5. A timeout only means the response was not observed; the transfer may have completed. Preserve its reference and resolve it through status enquiry or reconciliation.
6. Commit the idempotency state, transfer lifecycle and local ledger posting under a clearly defined transaction boundary. Use an outbox/workflow for remote effects and mark completion only when the durable outcome is known.
7. A crash can happen after the provider performs an effect but before the caller records the response. Use stable operation IDs, provider/receiver deduplication where supported, retries and reconciliation; a local database cannot guarantee atomic exactly-once effects across an independent remote system.
