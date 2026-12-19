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

GRANT USAGE, CREATE ON SCHEMA public TO banking_schema_owner;
GRANT USAGE ON SCHEMA public TO banking_app_runtime;

ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    REVOKE ALL PRIVILEGES ON TABLES FROM PUBLIC;
ALTER DEFAULT PRIVILEGES FOR ROLE banking_schema_owner IN SCHEMA public
    GRANT SELECT, INSERT ON TABLES TO banking_app_runtime;

-- Grant banking_app_runtime to the environment-managed service LOGIN role after setup.
-- Example: GRANT banking_app_runtime TO banking_service_login;
