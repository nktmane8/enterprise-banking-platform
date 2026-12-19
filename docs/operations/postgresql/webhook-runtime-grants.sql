-- Apply as a DBA after Liquibase migration 006 has created webhook tables.
-- The application login must be a member of banking_app_runtime.
-- This grants no secret material access: secret_reference is only a pointer.

REVOKE ALL PRIVILEGES ON webhook_subscription,
    webhook_subscription_event_type, webhook_event FROM PUBLIC;
REVOKE ALL PRIVILEGES ON webhook_subscription,
    webhook_subscription_event_type, webhook_event FROM banking_app_runtime;

GRANT USAGE ON SCHEMA public TO banking_app_runtime;

GRANT SELECT, INSERT ON webhook_subscription TO banking_app_runtime;
GRANT UPDATE (status, updated_at, version)
    ON webhook_subscription TO banking_app_runtime;

GRANT SELECT, INSERT ON webhook_subscription_event_type TO banking_app_runtime;
GRANT SELECT, INSERT ON webhook_event TO banking_app_runtime;

REVOKE UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON webhook_event FROM banking_app_runtime;
REVOKE DELETE, TRUNCATE, REFERENCES, TRIGGER
    ON webhook_subscription_event_type, webhook_subscription
    FROM banking_app_runtime;
