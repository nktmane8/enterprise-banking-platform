-- Run as a DBA after all Liquibase migrations have created the application tables.
-- The application login must be a member of banking_app_runtime, not banking_schema_owner.

REVOKE ALL PRIVILEGES ON bank_account, ledger_account, transfer_idempotency,
    transfer_lifecycle, journal_entry, journal_line, outbox_event,
    inbox_message, reconciliation_run, reconciliation_exception FROM PUBLIC;
REVOKE ALL PRIVILEGES ON bank_account, ledger_account, transfer_idempotency,
    transfer_lifecycle, journal_entry, journal_line, outbox_event,
    inbox_message, reconciliation_run, reconciliation_exception FROM banking_app_runtime;

GRANT USAGE ON SCHEMA public TO banking_app_runtime;
GRANT SELECT ON ledger_account TO banking_app_runtime;
GRANT SELECT ON bank_account TO banking_app_runtime;
GRANT UPDATE (available_balance, version) ON bank_account TO banking_app_runtime;

GRANT SELECT, INSERT ON transfer_idempotency, transfer_lifecycle TO banking_app_runtime;
GRANT UPDATE (status, version, updated_at) ON transfer_idempotency TO banking_app_runtime;
GRANT UPDATE (status, failure_code, version, updated_at) ON transfer_lifecycle TO banking_app_runtime;

GRANT SELECT, INSERT ON journal_entry, journal_line TO banking_app_runtime;
REVOKE UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON journal_entry, journal_line FROM banking_app_runtime;
-- Posting requires exactly one controlled DRAFT -> POSTED status transition.
-- Column-level permission does not grant updates to reference/description/other fields.
GRANT UPDATE (status) ON journal_entry TO banking_app_runtime;
GRANT EXECUTE ON FUNCTION public.assert_active_ledger_account_for_posting(uuid)
    TO banking_app_runtime;

GRANT SELECT, INSERT ON outbox_event TO banking_app_runtime;
GRANT UPDATE (status, attempt_count, next_attempt_at, published_at,
              lock_owner, locked_until, last_error)
    ON outbox_event TO banking_app_runtime;

GRANT SELECT, INSERT ON inbox_message TO banking_app_runtime;
GRANT UPDATE (status, processed_at) ON inbox_message TO banking_app_runtime;

GRANT SELECT, INSERT, UPDATE (status, completed_at, account_count, discrepancy_count)
    ON reconciliation_run TO banking_app_runtime;
GRANT SELECT, INSERT ON reconciliation_exception TO banking_app_runtime;

REVOKE DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON bank_account, ledger_account, transfer_idempotency, transfer_lifecycle,
       outbox_event, inbox_message, reconciliation_run, reconciliation_exception
    FROM banking_app_runtime;

-- Account opening/closure and chart-of-accounts maintenance use a separate administration role.
