package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database operations for employees and authentication.
 */
public class EmployeeDAO {

    /**
     * Authentication result holder.
     */
    public static final class AuthResult {
        private final String role;
        private final int employeeId;

        /**
         * Creates an authentication result.
         * @param role user role
         * @param employeeId linked employee id or 0 for admin
         */
        public AuthResult(String role, int employeeId) {
            this.role = role;
            this.employeeId = employeeId;
        }

        /** @return user role */
        public String getRole() {
            return role;
        }

        /** @return employee id or 0 if not linked */
        public int getEmployeeId() {
            return employeeId;
        }
    }

    // --- Authentication ---

    /**
     * Validates credentials and returns role and employee id if valid.
     * @param username login username
     * @param password login password
     * @return AuthResult if valid, otherwise null
     * @throws SQLException if a database error occurs
     */
    public AuthResult authenticateUser(String username, String password) throws SQLException {
        String sql = "SELECT role, employee_id FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    int employeeId = rs.getInt("employee_id");
                    if (rs.wasNull()) {
                        employeeId = 0;
                    }
                    return new AuthResult(role, employeeId);
                }
            }
        }
        return null;
    }

    // --- Create ---

    /**
     * Inserts a new employee record and returns the generated id.
     * @param employee employee data
     * @return generated id or -1 if insert failed
     * @throws SQLException if a database error occurs
     */
    public int addEmployee(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (name, email, department, designation, salary, phone, join_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, employee.getName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getDepartment());
            ps.setString(4, employee.getDesignation());
            ps.setDouble(5, employee.getSalary());
            ps.setString(6, employee.getPhone());
            ps.setDate(7, employee.getJoinDate());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                return -1;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    // --- Read (Single) ---

    /**
     * Fetches a single employee by id.
     * @param id employee id
     * @return Employee or null if not found
     * @throws SQLException if a database error occurs
     */
    public Employee getEmployeeById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // --- Read (Paginated + Sorted List) ---

    /**
     * Fetches a page of employees with optional sorting.
     * @param offset number of rows to skip
     * @param pageSize number of rows to return
     * @param sortColumn sort column (validated against whitelist)
     * @param sortOrder sort order (ASC or DESC)
     * @return list of employees
     * @throws SQLException if a database error occurs
     */
    public List<Employee> getEmployeesPaginated(int offset, int pageSize, String sortColumn, String sortOrder)
            throws SQLException {

        List<String> allowedColumns = List.of("name", "department", "salary", "designation", "join_date", "email", "id");
        if (sortColumn == null || !allowedColumns.contains(sortColumn.toLowerCase())) {
            sortColumn = "name";
        }
        if (sortOrder == null || !"DESC".equalsIgnoreCase(sortOrder)) {
            sortOrder = "ASC";
        } else {
            sortOrder = "DESC";
        }

        String sql = "SELECT * FROM employees ORDER BY " + sortColumn + " " + sortOrder + " LIMIT ? OFFSET ?";
        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pageSize);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRow(rs));
                }
            }
        }
        return employees;
    }

    /**
     * Returns the total number of employees.
     * @return total count
     * @throws SQLException if a database error occurs
     */
    public int getTotalEmployeeCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // --- Update ---

    /**
     * Updates an existing employee record.
     * @param employee employee data
     * @return true if at least one row was updated
     * @throws SQLException if a database error occurs
     */
    public boolean updateEmployee(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET name=?, email=?, department=?, designation=?, salary=?, phone=?, join_date=? "
                   + "WHERE id=?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, employee.getName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getDepartment());
            ps.setString(4, employee.getDesignation());
            ps.setDouble(5, employee.getSalary());
            ps.setString(6, employee.getPhone());
            ps.setDate(7, employee.getJoinDate());
            ps.setInt(8, employee.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // --- Delete ---

    /**
     * Deletes an employee by id.
     * @param id employee id
     * @return true if deletion was successful
     * @throws SQLException if a database error occurs
     */
    public boolean deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Helper ---

    /**
     * Maps a ResultSet row to an Employee object.
     * @param rs result set
     * @return mapped Employee
     * @throws SQLException if a database error occurs
     */
    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getString("designation"),
                rs.getDouble("salary"),
                rs.getString("phone"),
                rs.getDate("join_date")
        );
    }
}
