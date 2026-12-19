-- Run as a database administrator after Liquibase creates the ledger tables.
-- The Liquibase migration owner must be a separate role named banking_schema_owner.
-- Grant this NOLOGIN role to the service's LOGIN role through your deployment/IAM process.
-- Do not run the application using the schema-owner or database-superuser credentials.

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'banking_app_runtime') THEN
        CREATE ROLE banking_app_runtime NOLOGIN;
    END IF;
END
$$;

GRANT USAGE ON SCHEMA public TO banking_app_runtime;
REVOKE ALL PRIVILEGES ON journal_entry, journal_line FROM PUBLIC;
GRANT SELECT, INSERT ON journal_entry, journal_line TO banking_app_runtime;
REVOKE UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON journal_entry, journal_line FROM banking_app_runtime;

-- Preserve the least-privilege policy for future tables created by the migration owner.
ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    REVOKE ALL PRIVILEGES ON TABLES FROM PUBLIC;
ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    GRANT SELECT, INSERT ON TABLES TO banking_app_runtime;

-- The deployment administrator must grant banking_app_runtime to the service LOGIN role.
-- Example (replace with the actual, environment-managed LOGIN role):
-- GRANT banking_app_runtime TO banking_service_login;
