# BFS 04 — Transfer lifecycle and payment outcomes

## Learning outcomes

Explain why a transfer needs explicit lifecycle states, distinguish a timeout from a confirmed failure, model pending and unknown outcomes, identify legal state transitions, and explain how ledger reversals differ from changing a transfer status.

## 1. Why a lifecycle is necessary

A bank cannot safely represent a payment with only a boolean such as successful=true/false. A request can be accepted but still processing; a provider can be unavailable; the network can time out after the provider has processed the payment; a later status inquiry can establish the final outcome.

A timeout means the outcome is unknown until evidence is obtained. It must not trigger a blind new debit or an unqualified retry.

## 2. Transfer states

| State | Meaning |
|---|---|
| INITIATED | Bank accepted the command for initial validation/orchestration. |
| PROCESSING | Internal or external processing is underway. |
| PENDING | Processing continues asynchronously; final outcome is not yet available. |
| UNKNOWN | Available evidence cannot establish whether the external operation completed. |
| SUCCEEDED | Authoritative evidence confirms successful completion. |
| FAILED | Authoritative evidence confirms a definitive failure. |
| REVERSED | A compensating financial operation has been successfully posted. |

## 3. State transition rules

- INITIATED → PROCESSING or FAILED
- PROCESSING → PENDING, UNKNOWN, SUCCEEDED or FAILED
- PENDING → PROCESSING, UNKNOWN, SUCCEEDED or FAILED
- UNKNOWN → PENDING, SUCCEEDED or FAILED
- SUCCEEDED → REVERSED
- FAILED and REVERSED are terminal in this initial model.

The model rejects backwards timestamps and requires a failure code for FAILED.

## 4. Unknown outcome example

1. Customer submits ₹5,000.
2. The bank sends the instruction to a simulated payment provider.
3. The provider processes the request.
4. The response is lost.
5. The bank records UNKNOWN and retains the original transfer reference.
6. A status inquiry or reconciliation later confirms success or definitive failure.
7. The original transfer is resolved; the bank does not create a second transfer merely because the first response was lost.

## 5. Reversal is not deletion

A reversal is a new compensating accounting operation. The original posted journal remains in the ledger. Only after the compensating journal is successfully posted should the transfer lifecycle move to REVERSED.

A transfer status transition does not itself debit, credit or reverse money.

## 6. Practical exercises

- Draw the state machine and explain each transition.
- Explain why UNKNOWN cannot be treated as FAILED.
- Explain why FAILED and REVERSED are terminal in this initial model.
- Explain why reversal requires a compensating journal.
- Describe how optimistic locking will prevent two workers from overwriting a newer state.

## 7. Senior interview questions

- Why is a payment timeout an unknown outcome?
- When can a PENDING transfer become PROCESSING again?
- What evidence is sufficient to resolve UNKNOWN?
- Why should a reversal be a compensating journal rather than editing the original journal?
- How do you persist and concurrency-protect lifecycle transitions across multiple pods?
- How do you coordinate transfer state, idempotency completion and ledger posting?

## Completion checklist

- [ ] Explain every transfer state.
- [ ] Draw and defend all legal transitions.
- [ ] Explain the timeout/unknown scenario.
- [ ] Explain reversal versus failure.
- [ ] Identify the persistence and concurrency guarantees still required.

### Suggested answers

1. A timeout leaves the remote effect uncertain; record UNKNOWN and resolve it with authoritative evidence instead of treating it as failure.
2. A PENDING operation can be claimed for another attempt or status enquiry when its durable retry policy says it is due and no valid worker lease owns it. Reuse the same operation identity and make the attempt idempotent.
3. Use an authoritative provider status response, authenticated callback or settlement/reconciliation record tied to the original reference. A timeout, client retry or uncorrelated log is not enough.
4. A compensating journal preserves the original audit trail and records the correction as a new financial event. Editing history would erase evidence and undermine reconciliation.
5. Persist state and a version in the database; use a conditional version update/optimistic lock or row lock in a transaction so only one worker applies a transition. Add durable idempotency and outbox controls where effects cross boundaries.
6. Commit local state, idempotency and ledger changes atomically where they share a database. Coordinate remote steps with a durable workflow/outbox and reconciliation; no ordinary database transaction spans an independent provider.
