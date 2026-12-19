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
        UUID debitAccountId = UUID.randomUUID();
        UUID creditAccountId = UUID.randomUUID();
        UUID ledgerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Instant createdAt = Instant.parse("2026-12-19T00:00:00Z");

        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            insertRuntimeLedgerAccount(connection, debitAccountId, ledgerId,
                    "RUNTIME-DEBIT-" + journalId.toString().toUpperCase(java.util.Locale.ROOT), "ASSET", createdAt);
            insertRuntimeLedgerAccount(connection, creditAccountId, ledgerId,
                    "RUNTIME-CREDIT-" + journalId.toString().toUpperCase(java.util.Locale.ROOT), "LIABILITY", createdAt);

            assertFalse(hasSchemaPrivilege(statement, "banking_app_runtime", "CREATE"));
            assertTrue(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "SELECT"));
            assertTrue(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "INSERT"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "UPDATE"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "DELETE"));
            assertFalse(hasTablePrivilege(statement, "banking_app_runtime", "journal_entry", "TRUNCATE"));
            assertTrue(hasColumnPrivilege(
                    statement, "banking_app_runtime", "journal_entry", "status", "UPDATE"));
            assertFalse(hasColumnPrivilege(
                    statement, "banking_app_runtime", "journal_entry", "description", "UPDATE"));

            connection.setAutoCommit(false);
            statement.execute("SET ROLE banking_app_runtime");
            try {
                try (PreparedStatement insert = connection.prepareStatement("""
                        INSERT INTO journal_entry(id, reference, description, status, created_at, reversal_of)
                        VALUES (?, ?, ?, 'DRAFT', ?, NULL)
                        """)) {
                    insert.setObject(1, journalId);
                    insert.setString(2, "ROLE-TEST-" + journalId);
                    insert.setString(3, "Runtime insert privilege verification");
                    insert.setTimestamp(4, Timestamp.from(createdAt));
                    assertEquals(1, insert.executeUpdate());
                }

                try (PreparedStatement insertLine = connection.prepareStatement("""
                        INSERT INTO journal_line (
                            id, journal_entry_id, line_number, ledger_account_id, side, amount, currency
                        ) VALUES (?, ?, ?, ?, ?, 10.00, 'INR')
                        """)) {
                    insertLine.setObject(1, UUID.randomUUID());
                    insertLine.setObject(2, journalId);
                    insertLine.setInt(3, 1);
                    insertLine.setObject(4, debitAccountId);
                    insertLine.setString(5, "DEBIT");
                    assertEquals(1, insertLine.executeUpdate());

                    insertLine.setObject(1, UUID.randomUUID());
                    insertLine.setInt(3, 2);
                    insertLine.setObject(4, creditAccountId);
                    insertLine.setString(5, "CREDIT");
                    assertEquals(1, insertLine.executeUpdate());
                }

                try (PreparedStatement post = connection.prepareStatement(
                        "UPDATE journal_entry SET status = 'POSTED' WHERE id = ?")) {
                    post.setObject(1, journalId);
                    assertEquals(1, post.executeUpdate());
                }
                connection.commit();

                try (ResultSet result = statement.executeQuery(
                        "SELECT id FROM journal_entry WHERE id = '" + journalId + "'")) {
                    assertTrue(result.next());
                }

                assertPermissionDenied(connection, statement,
                        "UPDATE journal_entry SET description = 'tampered' WHERE id = '" + journalId + "'");
                assertSqlState(connection, statement,
                        "UPDATE journal_entry SET status = 'DRAFT' WHERE id = '" + journalId + "'",
                        "55000");
                assertPermissionDenied(connection, statement,
                        "DELETE FROM journal_entry WHERE id = '" + journalId + "'");
                assertPermissionDenied(connection, statement, "TRUNCATE TABLE journal_entry");
                assertPermissionDenied(connection, statement,
                        "CREATE TABLE runtime_must_not_create(id integer)");
            } finally {
                connection.rollback();
                statement.execute("RESET ROLE");
                connection.commit();
                connection.setAutoCommit(true);
            }
        }
    }

    private void insertRuntimeLedgerAccount(
            Connection connection, UUID accountId, UUID ledgerId,
            String code, String category, Instant openedAt) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO ledger_account (
                    id, ledger_id, code, name, category, status, opened_at, closed_at
                ) VALUES (?, ?, ?, 'Runtime role test account', ?, 'ACTIVE', ?, NULL)
                """)) {
            insert.setObject(1, accountId);
            insert.setObject(2, ledgerId);
            insert.setString(3, code);
            insert.setString(4, category);
            insert.setTimestamp(5, Timestamp.from(openedAt));
            assertEquals(1, insert.executeUpdate());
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

    private static boolean hasColumnPrivilege(
            Statement statement, String role, String table, String column, String privilege)
            throws SQLException {
        try (ResultSet result = statement.executeQuery(
                "SELECT has_column_privilege('" + role + "', '" + table + "', '"
                        + column + "', '" + privilege + "')")) {
            result.next();
            return result.getBoolean(1);
        }
    }

    private static void assertPermissionDenied(
            Connection connection, Statement statement, String sql) throws SQLException {
        try {
            statement.execute(sql);
            throw new AssertionError("Expected runtime role permission denial for: " + sql);
        } catch (SQLException expected) {
            assertEquals("42501", expected.getSQLState(),
                    "Expected insufficient_privilege for: " + sql);
            connection.rollback();
        }
    }

    private static void assertSqlState(
            Connection connection, Statement statement, String sql, String expectedState)
            throws SQLException {
        try {
            statement.execute(sql);
            throw new AssertionError("Expected SQLSTATE " + expectedState + " for: " + sql);
        } catch (SQLException expected) {
            assertEquals(expectedState, expected.getSQLState(),
                    "Unexpected SQLSTATE for: " + sql);
            connection.rollback();
        }
    }
}
