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

## Database ownership and runtime privileges

The Liquibase migration must execute using a dedicated schema-owner role (documented as `banking_schema_owner`), never the application's runtime login. The runtime role must not own the tables: PostgreSQL table owners and superusers can bypass ordinary grants and alter or disable triggers.

The least-privilege role script is `docs/operations/postgresql/ledger-runtime-role.sql`. It grants SELECT/INSERT only, revokes UPDATE/DELETE/TRUNCATE/REFERENCES/TRIGGER, and configures default privileges for future tables created by the migration owner. A DBA/deployment identity must grant the NOLOGIN runtime role to the service's environment-managed LOGIN role. Do not put passwords or credentials in the repository.

Row-level triggers reject UPDATE and DELETE but do not block TRUNCATE. Denying TRUNCATE and keeping the application away from schema-owner/superuser privileges are therefore essential. Schema changes remain restricted to the migration owner and a controlled DBA process.

## Consequences and limitations

- Atomic journal persistence and durable reference/reversal uniqueness.
- PostgreSQL-specific triggers make this migration database-specific.
- Chart-of-accounts records are not yet persisted; ledger-account existence and ACTIVE status are not enforced by a foreign key.
- The database does not independently aggregate and balance lines per currency. Posting must use the validated repository and restricted database credentials.
- Account posting authorization, concurrent debit protection, idempotent posting commands, transactional outbox, balance projections and reconciliation remain pending.
- Legal-entity/tenant scoping of references must be designed before multi-entity deployment.

## Verification

PostgreSQL 16 Testcontainers tests cover header/line persistence, draft rejection, duplicate references, duplicate reversals, transaction rollback when a line insert fails, row mutation rejection, and runtime-role denial of UPDATE/DELETE/TRUNCATE. No real customer data or funds are used.
