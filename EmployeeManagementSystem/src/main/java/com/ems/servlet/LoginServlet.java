package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.EmployeeDAO.AuthResult;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles login GET and POST requests.
 */
public class LoginServlet extends HttpServlet {

    private final EmployeeDAO dao = new EmployeeDAO();

    /**
     * Shows the login page.
     * @param req HTTP request
     * @param resp HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an IO error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("role") != null) {
            String role = (String) session.getAttribute("role");
            if ("ADMIN".equals(role)) {
                resp.sendRedirect(req.getContextPath() + "/admin");
                return;
            }
            if ("EMPLOYEE".equals(role)) {
                resp.sendRedirect(req.getContextPath() + "/employee");
                return;
            }
        }

        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    /**
     * Processes login and redirects based on role.
     * @param req HTTP request
     * @param resp HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an IO error occurs
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute("role") != null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            AuthResult result = dao.authenticateUser(username, password);
            if (result == null) {
                req.setAttribute("error", "Invalid username or password.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("username", username);
            session.setAttribute("role", result.getRole());
            session.setAttribute("employeeId", result.getEmployeeId());

            if ("ADMIN".equals(result.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin");
            } else {
                resp.sendRedirect(req.getContextPath() + "/employee");
            }

        } catch (SQLException e) {
            System.err.println("[LoginServlet] " + e.getMessage());
            req.setAttribute("errorMessage", "Database error. Please try again.");
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
        }
    }
}
