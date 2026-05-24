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

    private static final String SEED_DEMO_EMPLOYEES_SQL = """
            INSERT INTO employees (name, email, department, designation, salary, phone, join_date)
            VALUES
                ('Aarav Mehta', 'aarav.mehta@ems.local', 'Engineering', 'Software Engineer', 82000.00, '9876501001', '2023-04-10'),
                ('Ananya Rao', 'ananya.rao@ems.local', 'Human Resources', 'HR Executive', 56000.00, '9876501002', '2022-11-18'),
                ('Kabir Sinha', 'kabir.sinha@ems.local', 'Finance', 'Accounts Manager', 88000.00, '9876501003', '2021-08-02'),
                ('Meera Nair', 'meera.nair@ems.local', 'Marketing', 'Marketing Specialist', 68000.00, '9876501004', '2024-01-22'),
                ('Vivaan Kapoor', 'vivaan.kapoor@ems.local', 'Operations', 'Operations Coordinator', 61000.00, '9876501005', '2023-09-14'),
                ('Isha Verma', 'isha.verma@ems.local', 'Engineering', 'QA Analyst', 64000.00, '9876501006', '2024-03-05'),
                ('Arjun Malhotra', 'arjun.malhotra@ems.local', 'Engineering', 'Senior Developer', 110000.00, '9876501007', '2020-06-12'),
                ('Neha Kulkarni', 'neha.kulkarni@ems.local', 'Finance', 'Payroll Analyst', 72000.00, '9876501008', '2022-02-28'),
                ('Rohan Das', 'rohan.das@ems.local', 'Marketing', 'Content Strategist', 65000.00, '9876501009', '2023-12-01'),
                ('Tara Iyer', 'tara.iyer@ems.local', 'Human Resources', 'Recruitment Lead', 84000.00, '9876501010', '2021-05-19'),
                ('Dev Patel', 'dev.patel@ems.local', 'Engineering', 'Frontend Developer', 78000.00, '9876501011', '2024-05-06'),
                ('Sana Khan', 'sana.khan@ems.local', 'Operations', 'Logistics Manager', 93000.00, '9876501012', '2020-10-24'),
                ('Nikhil Joshi', 'nikhil.joshi@ems.local', 'Engineering', 'Backend Developer', 86000.00, '9876501013', '2022-07-11'),
                ('Priya Menon', 'priya.menon@ems.local', 'Finance', 'Financial Analyst', 76000.00, '9876501014', '2023-01-09'),
                ('Aditya Bose', 'aditya.bose@ems.local', 'Marketing', 'Brand Manager', 97000.00, '9876501015', '2021-03-16'),
                ('Kavya Reddy', 'kavya.reddy@ems.local', 'Human Resources', 'Training Coordinator', 62000.00, '9876501016', '2024-02-12'),
                ('Sahil Gupta', 'sahil.gupta@ems.local', 'Operations', 'Facilities Supervisor', 59000.00, '9876501017', '2023-08-30'),
                ('Maya Chatterjee', 'maya.chatterjee@ems.local', 'Engineering', 'DevOps Engineer', 104000.00, '9876501018', '2021-12-07'),
                ('Om Prakash', 'om.prakash@ems.local', 'Finance', 'Tax Consultant', 81000.00, '9876501019', '2022-09-26'),
                ('Lavanya Pillai', 'lavanya.pillai@ems.local', 'Marketing', 'Digital Marketing Executive', 57000.00, '9876501020', '2024-04-18'),
                ('Reyansh Shah', 'reyansh.shah@ems.local', 'Engineering', 'Cloud Engineer', 99000.00, '9876501021', '2022-04-20'),
                ('Aditi Banerjee', 'aditi.banerjee@ems.local', 'Finance', 'Budget Analyst', 74000.00, '9876501022', '2023-06-13'),
                ('Harsh Vardhan', 'harsh.vardhan@ems.local', 'Operations', 'Procurement Lead', 87000.00, '9876501023', '2021-09-03'),
                ('Simran Kaur', 'simran.kaur@ems.local', 'Human Resources', 'People Operations Specialist', 69000.00, '9876501024', '2024-01-08'),
                ('Yash Agarwal', 'yash.agarwal@ems.local', 'Marketing', 'SEO Analyst', 63000.00, '9876501025', '2023-11-17'),
                ('Diya Mukherjee', 'diya.mukherjee@ems.local', 'Engineering', 'Data Engineer', 92000.00, '9876501026', '2022-12-05'),
                ('Karan Bedi', 'karan.bedi@ems.local', 'Operations', 'Process Analyst', 66000.00, '9876501027', '2024-03-21'),
                ('Ritika Sharma', 'ritika.sharma@ems.local', 'Finance', 'Audit Associate', 71000.00, '9876501028', '2023-02-14'),
                ('Manav Khanna', 'manav.khanna@ems.local', 'Engineering', 'Mobile Developer', 85000.00, '9876501029', '2021-07-29'),
                ('Pooja Desai', 'pooja.desai@ems.local', 'Human Resources', 'Compensation Analyst', 78000.00, '9876501030', '2022-10-10')
            ON DUPLICATE KEY UPDATE
                name = VALUES(name),
                department = VALUES(department),
                designation = VALUES(designation),
                salary = VALUES(salary),
                phone = VALUES(phone),
                join_date = VALUES(join_date)
            """;

    private static final String SEED_DEMO_USERS_SQL = """
            INSERT INTO users (username, password, role, employee_id)
            SELECT seed.username, seed.password, 'EMPLOYEE', employees.id
            FROM (
                SELECT 'aarav' AS username, 'aarav123' AS password, 'aarav.mehta@ems.local' AS email
                UNION ALL SELECT 'ananya', 'ananya123', 'ananya.rao@ems.local'
                UNION ALL SELECT 'kabir', 'kabir123', 'kabir.sinha@ems.local'
                UNION ALL SELECT 'meera', 'meera123', 'meera.nair@ems.local'
                UNION ALL SELECT 'vivaan', 'vivaan123', 'vivaan.kapoor@ems.local'
                UNION ALL SELECT 'isha', 'isha123', 'isha.verma@ems.local'
                UNION ALL SELECT 'arjun', 'arjun123', 'arjun.malhotra@ems.local'
                UNION ALL SELECT 'neha', 'neha123', 'neha.kulkarni@ems.local'
                UNION ALL SELECT 'rohan', 'rohan123', 'rohan.das@ems.local'
                UNION ALL SELECT 'tara', 'tara123', 'tara.iyer@ems.local'
                UNION ALL SELECT 'dev', 'dev123', 'dev.patel@ems.local'
                UNION ALL SELECT 'sana', 'sana123', 'sana.khan@ems.local'
                UNION ALL SELECT 'nikhil', 'nikhil123', 'nikhil.joshi@ems.local'
                UNION ALL SELECT 'priya', 'priya123', 'priya.menon@ems.local'
                UNION ALL SELECT 'aditya', 'aditya123', 'aditya.bose@ems.local'
                UNION ALL SELECT 'kavya', 'kavya123', 'kavya.reddy@ems.local'
                UNION ALL SELECT 'sahil', 'sahil123', 'sahil.gupta@ems.local'
                UNION ALL SELECT 'maya', 'maya123', 'maya.chatterjee@ems.local'
                UNION ALL SELECT 'om', 'om123', 'om.prakash@ems.local'
                UNION ALL SELECT 'lavanya', 'lavanya123', 'lavanya.pillai@ems.local'
                UNION ALL SELECT 'reyansh', 'reyansh123', 'reyansh.shah@ems.local'
                UNION ALL SELECT 'aditi', 'aditi123', 'aditi.banerjee@ems.local'
                UNION ALL SELECT 'harsh', 'harsh123', 'harsh.vardhan@ems.local'
                UNION ALL SELECT 'simran', 'simran123', 'simran.kaur@ems.local'
                UNION ALL SELECT 'yash', 'yash123', 'yash.agarwal@ems.local'
                UNION ALL SELECT 'diya', 'diya123', 'diya.mukherjee@ems.local'
                UNION ALL SELECT 'karan', 'karan123', 'karan.bedi@ems.local'
                UNION ALL SELECT 'ritika', 'ritika123', 'ritika.sharma@ems.local'
                UNION ALL SELECT 'manav', 'manav123', 'manav.khanna@ems.local'
                UNION ALL SELECT 'pooja', 'pooja123', 'pooja.desai@ems.local'
            ) seed
            JOIN employees ON employees.email = seed.email
            ON DUPLICATE KEY UPDATE
                password = VALUES(password),
                role = 'EMPLOYEE',
                employee_id = VALUES(employee_id)
            """;

    // ---------------------------------------------------------------------
    // EDIT THIS SQL SECTION
    // Uncomment one executeDirectSql(...) line in runEditableSqlSection()
    // or change the SQL strings below to add, update, delete, or view records.
    // The seedDemoEmployees() method below populates 30 demo employee records.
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
            seedDemoEmployees();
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
     * Inserts or updates 30 demo employees and creates matching employee login users.
     * @throws SQLException if a database error occurs
     */
    public static void seedDemoEmployees() throws SQLException {
        executeDirectSql(SEED_DEMO_EMPLOYEES_SQL);
        executeDirectSql(SEED_DEMO_USERS_SQL);
        System.out.println("[EmsDbJdbcManager] Demo employee records and employee users are ready.");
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
