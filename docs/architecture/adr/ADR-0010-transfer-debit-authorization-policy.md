# ADR-0010: Initial available-funds authorization policy

- **Status:** Accepted for the domain-policy learning slice
- **Date:** 2026-12-19
- **Scope:** Pure Java 17 domain validation for same-currency internal transfer debits

## Context

The transfer request validates account identity, amount positivity and currency consistency, but the platform has no complete transfer execution workflow. In particular, a request must not be treated as authorized merely because its payload is valid. The next domain boundary needs an explicit rule comparing the requested debit with available funds.

## Decision

- Introduce an immutable `AvailableFunds` value that accepts zero but rejects negative amounts, unsupported currency precision and values exceeding the platform's current monetary persistence precision.
- Introduce a pure `TransferDebitAuthorization` policy that requires matching currencies and authorizes only when requested amount is less than or equal to the supplied available-funds value.
- Reject insufficient funds with a domain-specific exception whose message does not expose amounts or account identifiers.
- Treat this as an initial no-overdraft policy. Product-specific overdraft facilities, holds, liens, uncleared funds and account-specific limits are not modelled by this slice.
- Keep the policy independent of persistence and external services.

## Concurrency and financial-integrity boundary

This policy compares two values; it does not reserve or lock funds. Two concurrent requests can both pass against the same stale balance snapshot. Therefore this class is not evidence of no-overspend safety.

Before the policy is wired into a transfer application service, a separate design must define the authoritative available-balance projection and an atomic per-account debit reservation/serialization strategy. That strategy must coordinate durable transfer idempotency, transfer lifecycle, journal posting and outbox creation in one database transaction, or explicitly document a different consistency boundary with reconciliation. A cache or an in-memory balance must not be the authority.

## Alternatives considered

- **Allow overdraft implicitly:** rejected because the project has no product-level overdraft configuration or limit model.
- **Read a balance and debit in separate transactions:** rejected because concurrent requests can overspend.
- **Use an in-memory lock:** rejected because it does not coordinate multiple application instances or survive restarts.
- **Add a database balance projection in this slice:** deferred until the projection's ledger derivation, update protocol and recovery/rebuild rules are designed.

## Consequences

The policy gives deterministic, testable feedback for a single authorization decision and makes the no-overdraft assumption explicit. It does not implement a balance source, a debit reservation, transfer orchestration, ledger integration, persistence, retry, reversal or reconciliation. Those remain separate work and must not be marked complete based on these domain tests.

## Verification

JUnit tests cover exact funds, excess funds, insufficient funds, zero funds, currency mismatch, invalid available-funds precision and null inputs. Passing these tests validates only the pure domain policy, not concurrent debit protection or end-to-end financial correctness.
