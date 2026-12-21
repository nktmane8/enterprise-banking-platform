# Financial Correctness and Certification Boundaries

**Status:** Proposed assurance design; no real banking, funds or regulatory certification is established.  
**Scope:** Strengthen and evidence correctness of a synthetic banking simulation. This document does not claim legal, regulatory, audit or banking certification.

## 1. What this project can prove

The application can demonstrate selected software invariants using synthetic data and repeatable tests: atomic transfers, idempotency, double-entry journal behaviour, reconciliation, rollback, concurrency control, recovery and auditable state transitions. These are engineering exercises, not evidence that the system is a licensed bank, regulated ledger, compliant service or safe custodian of funds.

## 2. Financial correctness model

### 2.1 Money and currency

- Represent money using decimal/fixed-precision types, never binary floating-point.
- Give every monetary amount and account balance an explicit currency.
- Define scale/rounding rules per currency and operation; reject unsupported scale rather than silently rounding.
- Prevent cross-currency arithmetic without an explicit FX quote, rate source, timestamp, spread/fee and rounding policy.
- Validate overflow/range and deterministic serialization.

### 2.2 Ledger invariants

For each posted journal transaction and currency:
- total debits equal total credits;
- posted entries are immutable;
- corrections use linked compensating/reversal entries;
- balance projections can be rebuilt or reconciled from authoritative journal entries;
- each posting has a stable business/idempotency reference;
- retries and uncertain outcomes cannot create duplicate postings;
- account and ledger transitions are explicit and auditable.

Do not use a mutable balance column as the sole source of truth unless its projection relationship to journal entries is proven and continuously reconciled.

### 2.3 Lifecycle, authorization and reconciliation

Specify allowed transitions for accounts, transfers, holds, postings, reversals and settlement-like states. Enforce actor permissions and resource ownership independently from state machines. Record who/what initiated, approved and executed each synthetic operation.

Reconciliation should compare independently derived views (journal, account projection, transfer lifecycle and outbox/inbox state). It reports discrepancies with stable identifiers and evidence; it must not silently rewrite balances or erase source records. Repairs require explicit corrective entries or rebuild operations.

## 3. Assurance strategy

Build a layered evidence portfolio:

1. Unit/property tests: money arithmetic, rounding, state transitions, journal balancing and validation.
2. Database integration tests: transaction atomicity, isolation, locking, uniqueness, rollback and uncertain commit.
3. Concurrency tests: competing debits, duplicate requests, opposite lock ordering and retry races.
4. Messaging tests: outbox/inbox atomicity, duplicate delivery, lost acknowledgements, DLT and replay.
5. Reconciliation tests: projection drift, missing/duplicate journal entries, partial processing and repeatable snapshots.
6. API/security tests: ownership, permissions, idempotency scope and no side effects for denied requests.
7. Failure injection: database/broker outage, process termination, timeout after commit and recovery.
8. Independent review: domain model, invariants, test assumptions, schema constraints, threat model and operations.

Use mutation testing or targeted fault injection where practical to assess whether tests detect broken invariants.

## 4. Regulatory and certification boundary

These concerns are distinct from code correctness and require qualified external/legal/organizational assessment for any real service:
- jurisdiction-specific licensing and authorization;
- payment, deposit, lending, safeguarding and settlement obligations as applicable;
- AML/CFT, sanctions screening and customer due diligence;
- privacy/data-protection and records-retention obligations;
- security, operational resilience, outsourcing and incident-reporting obligations;
- independent financial audit, controls assurance and penetration testing;
- scheme, network, payment-provider and banking-partner certification;
- formal model/risk governance and accountable management oversight.

Applicability depends on the legal entity, products, jurisdictions, funds flow, customers, providers and operating model. This repository cannot determine or certify applicability. Obtain qualified legal, compliance, risk and audit advice before any real-world financial activity.

## 5. Implementation plan

1. Inventory money types, currency handling, journal schema, posting service, balance projection, transfer state machine and reconciliation.
2. Publish a domain invariant catalogue with a test/evidence link for each invariant.
3. Add missing database constraints and transactional boundaries; ensure migrations preserve synthetic data safely.
4. Add property-based and database-backed tests for rounding, overflow, duplicate posting, rollback, isolation and concurrency.
5. Verify corrections use compensating entries and retain original history.
6. Test reconciliation against deliberately corrupted synthetic fixtures; prove detection without silent repair.
7. Link identity, authorization and messaging controls to relevant financial use cases.
8. Commission independent review of code, tests, threat model and operational procedures; track findings and remediation.
9. Publish an assurance statement listing tested scope, versions, evidence, exclusions and residual risks.

## 6. Learning-project acceptance criteria

- [ ] Every monetary value has explicit currency and documented precision/rounding rule.
- [ ] No binary floating-point is used for financial calculations.
- [ ] Journal debit/credit balance is enforced and tested per currency.
- [ ] Posted journal entries are immutable; corrections use linked reversals/compensations.
- [ ] Balance projections reconcile against authoritative entries.
- [ ] Idempotency and uncertain-commit behaviour is tested across retries.
- [ ] Database-backed concurrency and rollback tests cover declared threat cases.
- [ ] Reconciliation detects seeded discrepancies without silently changing state.
- [ ] Authorization denial cannot create ledger, balance or outbox side effects.
- [ ] Evidence links to exact commits and CI; review findings and residual risks are recorded.
- [ ] Documentation explicitly says the system is synthetic and uncertified.

## 7. What completion does not mean

Even if every learning acceptance criterion passes, do not claim licensed or regulated banking capability, real-money safety, regulatory compliance/certification, an independent audit opinion, payment-network approval or production operational resilience. Those require external authorities, qualified independent reviewers, real organizational controls and evidence beyond this repository.
