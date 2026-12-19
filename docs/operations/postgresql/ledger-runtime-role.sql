-- Run as a database administrator before the first Liquibase migration.
-- Both roles are NOLOGIN. The migration runner must be granted membership in
-- banking_schema_owner and execute SET ROLE banking_schema_owner before Liquibase.
-- The application login must only be a member of banking_app_runtime.

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'banking_schema_owner') THEN
        CREATE ROLE banking_schema_owner NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'banking_app_runtime') THEN
        CREATE ROLE banking_app_runtime NOLOGIN;
    END IF;
END
$$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
REVOKE CREATE ON SCHEMA public FROM banking_app_runtime;
GRANT USAGE, CREATE ON SCHEMA public TO banking_schema_owner;
GRANT USAGE ON SCHEMA public TO banking_app_runtime;

ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    REVOKE ALL PRIVILEGES ON TABLES FROM PUBLIC;
ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    GRANT SELECT, INSERT ON TABLES TO banking_app_runtime;

-- Grant the NOLOGIN roles to environment-managed LOGIN identities.
-- Example:
-- GRANT banking_schema_owner TO banking_migration_login;
-- GRANT banking_app_runtime TO banking_service_login;
