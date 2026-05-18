package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shows the logged-in employee profile.
 */
public class EmployeeServlet extends HttpServlet {

    private final EmployeeDAO dao = new EmployeeDAO();

    /**
     * Displays the employee dashboard.
     * @param req HTTP request
     * @param resp HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an IO error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || !"EMPLOYEE".equals(session.getAttribute("role"))) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Object empIdObj = session.getAttribute("employeeId");
        if (empIdObj == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int employeeId = (int) empIdObj;

        try {
            Employee employee = dao.getEmployeeById(employeeId);
            req.setAttribute("employee", employee);
            req.getRequestDispatcher("/employee-dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            System.err.println("[EmployeeServlet] " + e.getMessage());
            req.setAttribute("errorMessage", "Database error. Please try again.");
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
        }
    }
}
