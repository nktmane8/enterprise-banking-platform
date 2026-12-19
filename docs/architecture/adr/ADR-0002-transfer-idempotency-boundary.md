# ADR-0002: Transfer request idempotency boundary

- **Status:** Accepted for the initial domain slice
- **Date:** 2026-12-19
- **Scope:** Transfer request identity and canonical payload fingerprinting

## Context

Financial transfer APIs may be retried because clients time out, connections fail or responses are lost. A retry must not create a second financial movement. Reusing one idempotency key with a different payload must not silently return or execute an unrelated transfer.

## Decision

The initial transfer domain introduces an opaque, bounded idempotency key, a validated transfer request carrying the initiating customer, source/destination accounts, currencies and positive amount, and a deterministic SHA-256 fingerprint over the business-significant request fields.

A version marker (transfer-request:v1) is part of the fingerprint input so future canonicalization changes can be versioned.

The idempotency key is intentionally excluded from the fingerprint. It identifies the logical operation; the fingerprint verifies that a repeated key represents the same business request.

Equivalent decimal representations such as 100.0 and 100.00 produce the same fingerprint. The amount's currency and account/customer identities are included.

Cross-currency transfers are rejected until an explicit FX quote, rate, rounding and settlement workflow is designed.

## Required persistence contract — not implemented

The future PostgreSQL implementation must provide an atomic uniqueness boundary scoped to the initiating customer, such as a unique constraint on (initiating_customer_id, idempotency_key). It must store the fingerprint, transfer identity, processing state and final response/result reference.

Expected behaviour:

1. First request atomically reserves the key and starts processing.
2. Same customer + same key + same fingerprint returns the existing operation/result; if still processing, return its current state rather than execute again.
3. Same customer + same key + different fingerprint returns a conflict.
4. Concurrent first submissions race on the database uniqueness constraint; only one reservation wins.
5. The transfer state, ledger posting and idempotency completion must be coordinated in a single database transaction where they share a database.
6. External payment side effects require an outbox/workflow and reconciliation; a local DB transaction cannot atomically commit a remote provider action.

## Security and operational considerations

- Scope keys to the authenticated customer or another explicitly authorized client identity; do not trust a caller-supplied customer ID as authorization.
- Do not log raw idempotency keys or sensitive request payloads.
- Retain records for a documented retry window and define expiry policy before implementation.
- Use a stable fingerprint algorithm and version it when semantics change.
- SHA-256 here is a payload identity digest, not a signature, authorization control or tamper-proof audit mechanism.

## Consequences

The current code validates transfer request shape and computes a stable fingerprint. It does not yet prevent duplicate transfers across threads, processes, restarts or hosts. No durable idempotency guarantee exists until the persistence adapter, unique constraint and transactional workflow are implemented and tested.
