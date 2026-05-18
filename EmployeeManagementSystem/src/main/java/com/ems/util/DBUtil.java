package com.ems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides a shared JDBC connection to the MySQL database.
 */
public class DBUtil {

    // ---- Replace with your real MySQL credentials before running ----
    private static final String URL = "jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "pratyush123";
    // -----------------------------------------------------------------

    private static Connection connection;

    /**
     * Returns the existing connection or creates a new one if closed.
     * @return active JDBC connection
     * @throws SQLException if a database error occurs
     */
    public static synchronized Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found on classpath.", e);
        }
        return connection;
    }
}
