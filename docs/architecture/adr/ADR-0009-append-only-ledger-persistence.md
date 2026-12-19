# ADR-0009: Durable append-only journal persistence

- Status: Proposed for review
- Date: 2026-12-19
- Scope: PostgreSQL persistence of validated, posted journal entries

## Decision

Persist only domain-validated POSTED journal entries. Store each journal header and its ordered lines in PostgreSQL within one Spring-managed transaction.

- Journal references are globally unique in this initial single-ledger schema.
- A reversal references its original journal; a unique index permits at most one reversal per original.
- Journal lines have stable identities and unique line numbers within an entry.
- Database constraints reject invalid sides, non-positive amounts and malformed currency codes.
- PostgreSQL triggers reject UPDATE and DELETE operations on posted journal headers and lines.
- The domain aggregate validates debit/credit equality independently for each currency before persistence.
- The repository writes the header and all lines in one transaction; any line failure rolls back the header.

## Consequences and limitations

- Atomic journal persistence and durable reference/reversal uniqueness.
- PostgreSQL-specific triggers make this migration database-specific.
- Row-level triggers do not block TRUNCATE. The runtime application role must not own these tables and must not receive TRUNCATE, ALTER, trigger-management or schema-owner privileges. Only a separately controlled migration role should own the schema.
- Chart-of-accounts records are not yet persisted; ledger-account existence and ACTIVE status are not enforced by a foreign key.
- The database does not independently aggregate and balance lines per currency. Posting must use the validated repository and restricted database credentials.
- Account posting authorization, concurrent debit protection, idempotent posting commands, transactional outbox, balance projections and reconciliation remain pending.
- Legal-entity/tenant scoping of references must be designed before multi-entity deployment.

## Verification

PostgreSQL 16 Testcontainers tests cover header/line persistence, draft rejection, duplicate references, duplicate reversals and rejection of updates/deletes. No real customer data or funds are used.
