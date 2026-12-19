-- Run as a DBA after all Liquibase migrations have created the application tables.
-- The application login must be a member of banking_app_runtime, not banking_schema_owner.

REVOKE ALL PRIVILEGES ON bank_account, ledger_account, transfer_idempotency,
    transfer_lifecycle, journal_entry, journal_line, outbox_event FROM PUBLIC;
REVOKE ALL PRIVILEGES ON bank_account, ledger_account, transfer_idempotency,
    transfer_lifecycle, journal_entry, journal_line, outbox_event FROM banking_app_runtime;

GRANT USAGE ON SCHEMA public TO banking_app_runtime;
GRANT SELECT ON ledger_account TO banking_app_runtime;
GRANT SELECT ON bank_account TO banking_app_runtime;
GRANT UPDATE (available_balance, version) ON bank_account TO banking_app_runtime;

GRANT SELECT, INSERT ON transfer_idempotency, transfer_lifecycle TO banking_app_runtime;
GRANT UPDATE (status, version, updated_at) ON transfer_idempotency TO banking_app_runtime;
GRANT UPDATE (status, failure_code, version, updated_at) ON transfer_lifecycle TO banking_app_runtime;

GRANT SELECT, INSERT ON journal_entry, journal_line, outbox_event TO banking_app_runtime;

REVOKE UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON journal_entry, journal_line FROM banking_app_runtime;
REVOKE DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON bank_account, ledger_account, transfer_idempotency, transfer_lifecycle, outbox_event
    FROM banking_app_runtime;

-- Account opening/closure and chart-of-accounts maintenance use a separate administration role.
