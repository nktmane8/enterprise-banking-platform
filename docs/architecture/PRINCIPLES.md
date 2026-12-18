# Architecture Principles

## Financial correctness

- The ledger is the source of truth for posted financial movements.
- Every posted journal balances: total debits equal total credits for each currency.
- Posted ledger entries are immutable. Correct mistakes with compensating entries.
- Never authorize a debit using a cache value alone.
- Use decimal arithmetic and explicit currency precision; never use floating-point types for money.
- A timeout from a payment provider is an unknown outcome until status inquiry or reconciliation establishes the result.

## Distributed workflows

- Critical commands require idempotency keys backed by durable uniqueness constraints.
- Use transactional outbox/inbox patterns where database state and message publication/consumption must be coordinated.
- Assume messages may be redelivered. Consumers must be idempotent.
- Persist workflow state for long-running operations; retries and compensations must be observable.
- Do not claim universal exactly-once processing.

## Service boundaries

Start with a modular application and explicit domain boundaries. Extract independently deployable services only when scaling, ownership, isolation or release requirements justify the operational cost.

## Data ownership

Each bounded context owns its writes. Cross-context reads use explicit APIs or asynchronous projections. Avoid shared-table writes across modules.

## Security and privacy

Use synthetic data only. Keep secrets outside source control. Apply least privilege, input validation, auditability, encryption in transit and appropriate protection for sensitive data.

## Testing order

1. Unit tests
2. Integration tests
3. Black-box tests
4. White-box tests
5. API tests
6. UI component tests
7. UI automation / end-to-end tests
8. Regression tests
9. Performance tests
10. Security tests
