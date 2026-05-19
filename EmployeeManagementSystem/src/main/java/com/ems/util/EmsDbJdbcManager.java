package com.ems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Standalone JDBC manager for creating ems_db and running direct employee SQL.
 *
 * <p>This class is for lab/demo database work only. The web application should
 * continue using DBUtil, EmployeeDAO, and the Servlet/JSP flow for normal CRUD.</p>
 */
public class EmsDbJdbcManager {

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "pratyush123";

    private static final String CREATE_DATABASE_SQL = "CREATE DATABASE IF NOT EXISTS ems_db";

    private static final String CREATE_EMPLOYEES_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS employees (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(150) NOT NULL UNIQUE,
                department VARCHAR(100) NOT NULL,
                designation VARCHAR(100) NOT NULL,
                salary DECIMAL(10, 2) NOT NULL,
                phone VARCHAR(15),
                join_date DATE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
            )
            """;

    private static final String CREATE_USERS_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                role ENUM('ADMIN', 'EMPLOYEE') NOT NULL,
                employee_id INT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

    private static final String UPDATE_ADMIN_PASSWORD_SQL = """
            INSERT INTO users (username, password, role, employee_id)
            VALUES ('admin', 'pratyush123', 'ADMIN', NULL)
            ON DUPLICATE KEY UPDATE
                password = 'pratyush123',
                role = 'ADMIN',
                employee_id = NULL
            """;

    // ---------------------------------------------------------------------
    // EDIT THIS SQL SECTION
    // Uncomment one executeDirectSql(...) line in runEditableSqlSection()
    // or change the SQL strings below to add, update, delete, or view records.
    // ---------------------------------------------------------------------

    private static final String ADD_EMPLOYEE_SQL = """
            INSERT INTO employees (name, email, department, designation, salary, phone, join_date)
            VALUES ('Aarav Mehta', 'aarav.mehta@example.com', 'Engineering', 'Software Engineer',
                    82000.00, '9876501234', '2024-07-15')
            """;

    private static final String UPDATE_EMPLOYEE_SQL = """
            UPDATE employees
            SET department = 'Engineering',
                designation = 'Senior Software Engineer',
                salary = 95000.00
            WHERE email = 'aarav.mehta@example.com'
            """;

    private static final String DELETE_EMPLOYEE_SQL = """
            DELETE FROM employees
            WHERE email = 'aarav.mehta@example.com'
            """;

    private static final String VIEW_EMPLOYEES_SQL = """
            SELECT id, name, email, department, designation, salary, phone, join_date
            FROM employees
            ORDER BY id
            """;

    /**
     * Runs database setup, updates the admin password, and executes the editable SQL section.
     * @param args command line arguments, not used
     */
    public static void main(String[] args) {
        try {
            createDatabaseAndTables();
            updateAdminPassword();
            runEditableSqlSection();
            System.out.println("[EmsDbJdbcManager] Completed successfully.");
        } catch (SQLException e) {
            System.err.println("[EmsDbJdbcManager] Database operation failed: " + e.getMessage());
        }
    }

    /**
     * Creates ems_db and the required users and employees tables when they do not exist.
     * @throws SQLException if a database error occurs
     */
    public static void createDatabaseAndTables() throws SQLException {
        try (Connection serverConnection = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
             Statement statement = serverConnection.createStatement()) {
            statement.executeUpdate(CREATE_DATABASE_SQL);
        }

        try (Connection dbConnection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             Statement statement = dbConnection.createStatement()) {
            statement.executeUpdate(CREATE_EMPLOYEES_TABLE_SQL);
            statement.executeUpdate(CREATE_USERS_TABLE_SQL);
        }

        System.out.println("[EmsDbJdbcManager] ems_db and required tables are ready.");
    }

    /**
     * Creates or updates the admin user password to pratyush123.
     * @throws SQLException if a database error occurs
     */
    public static void updateAdminPassword() throws SQLException {
        executeDirectSql(UPDATE_ADMIN_PASSWORD_SQL);
        System.out.println("[EmsDbJdbcManager] Admin password is set to pratyush123.");
    }

    /**
     * Runs the direct SQL section that you can edit for add, update, delete, and view actions.
     * @throws SQLException if a database error occurs
     */
    public static void runEditableSqlSection() throws SQLException {
        // executeDirectSql(ADD_EMPLOYEE_SQL);
        // executeDirectSql(UPDATE_EMPLOYEE_SQL);
        // executeDirectSql(DELETE_EMPLOYEE_SQL);
        executeDirectSql(VIEW_EMPLOYEES_SQL);
    }

    /**
     * Executes a direct SQL statement. SELECT statements print rows; other statements print update counts.
     * @param sql direct SQL to execute
     * @throws SQLException if a database error occurs
     */
    public static void executeDirectSql(String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             Statement statement = connection.createStatement()) {

            boolean hasResultSet = statement.execute(sql);
            if (hasResultSet) {
                try (ResultSet resultSet = statement.getResultSet()) {
                    printResultSet(resultSet);
                }
            } else {
                System.out.println("[EmsDbJdbcManager] Rows affected: " + statement.getUpdateCount());
            }
        }
    }

    private static void printResultSet(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {
            System.out.print(metaData.getColumnLabel(i));
            if (i < columnCount) {
                System.out.print(" | ");
            }
        }
        System.out.println();

        while (resultSet.next()) {
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(resultSet.getString(i));
                if (i < columnCount) {
                    System.out.print(" | ");
                }
            }
            System.out.println();
        }
    }
}
