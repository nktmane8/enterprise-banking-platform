package com.enterprisebanking.security;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class PostgresRuntimeRoleScriptsTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Test
    void provisionsRolesBeforeMigrationsAndAppliesLeastPrivilegeAfterMigrations() throws Exception {
        Path bootstrap = scriptPath("docs/operations/postgresql/ledger-runtime-role.sql");
        executeScript(bootstrap, "/tmp/ledger-runtime-role.sql");
        executeScript(bootstrap, "/tmp/ledger-runtime-role-repeat.sql");

        grantRoleMembershipToContainerLogin();
        applyLiquibaseAsSchemaOwner();

        Path grants = scriptPath("docs/operations/postgresql/banking-app-runtime-grants.sql");
        executeScript(grants, "/tmp/banking-app-runtime-grants.sql");
        executeScript(grants, "/tmp/banking-app-runtime-grants-repeat.sql");

        assertSchemaOwnerOwnsJournalTables();
        verifyDefaultPrivilegesForFutureTables();
        verifyRuntimeJournalPrivilegesAndDenials();
    }

    private void grantRoleMembershipToContainerLogin() throws SQLException {
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.execute("GRANT banking_schema_owner TO " + POSTGRES.getUsername());
            statement.execute("GRANT banking_app_runtime TO " + POSTGRES.getUsername());
        }
    }

    private void applyLiquibaseAsSchemaOwner() throws Exception {
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET ROLE banking_schema_owner");
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.yaml",
                    new ClassLoaderResourceAccessor(Thread.currentThread().getContextClassLoader()),
                    database);
            try {
                liquibase.update(new Contexts(), new LabelExpression());
            } finally {
                liquibase.close();
            }
        }
    }

    private void assertSchemaOwnerOwnsJournalTables() throws SQLException {
        try (Connection connection = connection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("""
                     select pg_get_userbyid(relowner)
                     from pg_class
                     where relname = 'journal_entry' and relkind = 'r'
                     """)) {
            assertTrue(result.next());
            assertEquals("banking_schema_owner", result.getString(1));
        }
    }

    private void verifyDefaultPrivilegesForFutureTables() throws SQLException {
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET ROLE banking_schema_owner");
            statement.execute("""
                    CREATE TABLE role_default_privilege_test (
                        id integer PRIMARY KEY,
                        value varchar(40) NOT NULL
                    )
                    """);
            statement.execute("RESET ROLE");
            statement.execute("SET ROLE banking_app_runtime");
            statement.execute("""
                    INSERT INTO role_default_privilege_test(id, value)
                    VALUES (1, 'runtime-insert')
                    """);
            try (ResultSet result = statement.executeQuery(
                    "SELECT value FROM role_default_privilege_test WHERE id = 1")) {
                assertTrue(result.next());
                assertEquals("runtime-insert", result.getString(1));
            }
            statement.execute("RESET ROLE");
        }
    }

    private void verifyRuntimeJournalPrivilegesAndDenials() throws SQLException {
        UUID journalId = UUID.randomUUID();
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            assertFalse(hasSchemaPrivilege(statement, "banking_app_runtime", "CREATE"));
            assertTrue(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "SELECT"));
            assertTrue(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "INSERT"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "UPDATE"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "DELETE"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "TRUNCATE"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "TRIGGER"));

            statement.execute("SET ROLE banking_app_runtime");
            try (PreparedStatement insert = connection.prepareStatement("""
                    INSERT INTO journal_entry(id, reference, description, status, created_at, reversal_of)
                    VALUES (?, ?, ?, 'POSTED', ?, NULL)
                    """)) {
                insert.setObject(1, journalId);
                insert.setString(2, "ROLE-TEST-" + journalId);
                insert.setString(3, "Runtime insert privilege verification");
                insert.setTimestamp(4, Timestamp.from(Instant.parse("2026-12-19T00:00:00Z")));
                assertEquals(1, insert.executeUpdate());
            }
            try (ResultSet result = statement.executeQuery(
                    "SELECT id FROM journal_entry WHERE id = '" + journalId + "'")) {
                assertTrue(result.next());
            }

            assertPermissionDenied(statement,
                    "UPDATE journal_entry SET description = 'tampered' WHERE id = '" + journalId + "'");
            assertPermissionDenied(statement,
                    "DELETE FROM journal_entry WHERE id = '" + journalId + "'");
            assertPermissionDenied(statement, "TRUNCATE TABLE journal_entry");
            assertPermissionDenied(statement, "CREATE TABLE runtime_must_not_create(id integer)");
            statement.execute("RESET ROLE");
        }
    }

    private void executeScript(Path script, String containerPath) throws Exception {
        POSTGRES.copyFileToContainer(MountableFile.forHostPath(script), containerPath);
        String jdbcUri = "postgresql://" + POSTGRES.getUsername() + ":" + POSTGRES.getPassword()
                + "@127.0.0.1:5432/" + POSTGRES.getDatabaseName();
        var result = POSTGRES.execInContainer(
                "psql", "-v", "ON_ERROR_STOP=1", jdbcUri, "-f", containerPath);
        assertEquals(0, result.getExitCode(),
                "SQL script failed: " + script + "\nstdout: " + result.getStdout()
                        + "\nstderr: " + result.getStderr());
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection(
                POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    private static Path scriptPath(String repositoryRelativePath) {
        Path fromModule = Path.of("..", repositoryRelativePath);
        Path fromRepository = Path.of(repositoryRelativePath);
        if (Files.isRegularFile(fromModule)) {
            return fromModule;
        }
        if (Files.isRegularFile(fromRepository)) {
            return fromRepository;
        }
        throw new IllegalStateException("Cannot locate repository SQL script: " + repositoryRelativePath);
    }

    private static boolean hasSchemaPrivilege(
            Statement statement, String role, String privilege) throws SQLException {
        try (ResultSet result = statement.executeQuery(
                "SELECT has_schema_privilege('" + role + "', 'public', '" + privilege + "')")) {
            result.next();
            return result.getBoolean(1);
        }
    }

    private static boolean hasTablePrivilege(
            Statement statement, String role, String table, String privilege) throws SQLException {
        try (ResultSet result = statement.executeQuery(
                "SELECT has_table_privilege('" + role + "', '" + table + "', '" + privilege + "')")) {
            result.next();
            return result.getBoolean(1);
        }
    }

    private static void assertPermissionDenied(Statement statement, String sql) {
        try {
            statement.execute(sql);
            throw new AssertionError("Expected runtime role permission denial for: " + sql);
        } catch (SQLException expected) {
            assertEquals("42501", expected.getSQLState(),
                    "Expected insufficient_privilege for: " + sql);
        }
    }
}
