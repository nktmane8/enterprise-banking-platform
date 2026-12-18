# Lesson 02 — Bank Account Lifecycle

## Learning outcome

Model an account's identity and lifecycle without mixing account metadata with financial balances.

## 1. Business problem

A bank account can be active, frozen or closed. These states affect whether banking operations may proceed. A closed account must not silently become active again, and a repeated or invalid state transition must be rejected.

## 2. Separate identity from personal data

The application uses opaque UUID-backed identifiers:
- `CustomerId` identifies the customer inside the platform.
- `AccountId` identifies the account inside the platform.

Names, email addresses and government identifiers are attributes, not internal primary identities. Sensitive government identifiers should not be used as public account IDs.

## 3. What is an aggregate?

An aggregate is a domain object that protects a set of business invariants through controlled operations. Callers request a business action such as `freeze()`; they do not directly assign an arbitrary status.

## 4. Account lifecycle

Allowed transitions in this first model:

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: open
    ACTIVE --> FROZEN: freeze
    FROZEN --> ACTIVE: unfreeze
    ACTIVE --> CLOSED: close
    FROZEN --> CLOSED: close
    CLOSED --> [*]
```

A closed account is terminal. Invalid transitions throw `IllegalStateException`.

## 5. Why does the account not contain a balance?

A mutable balance field creates a second source of truth if the ledger also records financial movements. The ledger will own posted debits and credits. Account balance views will be derived from ledger entries or a controlled, rebuildable projection.

This separation is important for reconciliation, audit and recovery after failures.

## 6. Inspect and test

- `BankAccount.java`
- `BankAccountTest.java`
- `AccountId.java`
- `CustomerId.java`

Run all unit tests:

```bash
mvn -f banking-platform/pom.xml test
```

## 7. Senior engineering discussion

1. Should a frozen account be allowed to receive credits? Why is that a policy decision rather than an assumption inside this lifecycle aggregate?
2. What checks are needed before closing an account with a non-zero ledger balance?
3. How would optimistic locking prevent concurrent state transitions from overwriting each other after persistence is introduced?
4. Why is a balance projection rebuildable and not the financial system of record?

## Completion checklist

- [ ] Explain aggregate invariants.
- [ ] Explain the account state machine.
- [ ] Explain why account identity is separate from PII.
- [ ] Explain why the account aggregate does not own the ledger balance.
- [ ] Run unit tests and record the actual result.
