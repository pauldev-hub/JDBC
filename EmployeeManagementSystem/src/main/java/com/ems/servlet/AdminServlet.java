package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import com.ems.util.EmailUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Handles all admin actions via /admin?action=...
 */
public class AdminServlet extends HttpServlet {

    private static final int PAGE_SIZE = 5;
    private final EmployeeDAO dao = new EmployeeDAO();

    /**
     * Handles admin GET actions.
     * @param req HTTP request
     * @param resp HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an IO error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req, resp)) {
            return;
        }

        String action = req.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "showAdd":
                    req.getRequestDispatcher("/add-employee.jsp").forward(req, resp);
                    break;
                case "showEdit":
                    handleShowEdit(req, resp);
                    break;
                case "delete":
                    handleDelete(req, resp);
                    break;
                case "list":
                default:
                    handleList(req, resp);
                    break;
            }
        } catch (Exception e) {
            System.err.println("[AdminServlet] " + e.getMessage());
            req.setAttribute("errorMessage", "Request failed. Please try again.");
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
        }
    }

    /**
     * Handles admin POST actions.
     * @param req HTTP request
     * @param resp HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an IO error occurs
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req, resp)) {
            return;
        }

        String action = req.getParameter("action");
        if (action == null) {
            resp.sendRedirect(req.getContextPath() + "/admin?action=list");
            return;
        }

        try {
            switch (action) {
                case "add":
                    handleAdd(req, resp);
                    break;
                case "edit":
                    handleEdit(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/admin?action=list");
                    break;
            }
        } catch (Exception e) {
            System.err.println("[AdminServlet] " + e.getMessage());
            req.setAttribute("errorMessage", "Request failed. Please try again.");
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
        }
    }

    // --- List ---

    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        int page = 1;
        String pageParam = req.getParameter("page");
        if (pageParam != null) {
            try {
                page = Integer.parseInt(pageParam);
            } catch (NumberFormatException ignored) {
                page = 1;
            }
        }

        String sortColumn = req.getParameter("sort");
        String sortOrder = req.getParameter("order");

        int offset = (page - 1) * PAGE_SIZE;
        List<Employee> employees = dao.getEmployeesPaginated(offset, PAGE_SIZE, sortColumn, sortOrder);
        int totalCount = dao.getTotalEmployeeCount();
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

        req.setAttribute("employees", employees);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("sortColumn", sortColumn == null ? "name" : sortColumn);
        req.setAttribute("sortOrder", sortOrder == null ? "ASC" : sortOrder.toUpperCase());
        req.setAttribute("pageSize", PAGE_SIZE);

        req.getRequestDispatcher("/admin-dashboard.jsp").forward(req, resp);
    }

    // --- Add ---

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        Employee employee = buildEmployeeFromRequest(req);
        int newId = dao.addEmployee(employee);
        if (newId > 0) {
            String subject = "EMS: Employee Created";
            String body = "Your employee profile has been created in the system.";
            EmailUtil.sendEmail(employee.getEmail(), subject, body);
            resp.sendRedirect(req.getContextPath() + "/admin?action=list&msg=added");
            return;
        }

        req.setAttribute("errorMessage", "Failed to add employee.");
        req.getRequestDispatcher("/error.jsp").forward(req, resp);
    }

    // --- Show Edit ---

    private void handleShowEdit(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        int id = parseId(req.getParameter("id"));
        if (id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/admin?action=list");
            return;
        }

        Employee employee = dao.getEmployeeById(id);
        if (employee == null) {
            req.setAttribute("errorMessage", "Employee not found.");
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("employee", employee);
        req.getRequestDispatcher("/edit-employee.jsp").forward(req, resp);
    }

    // --- Edit ---

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        int id = parseId(req.getParameter("id"));
        if (id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/admin?action=list");
            return;
        }

        Employee employee = buildEmployeeFromRequest(req);
        employee.setId(id);

        if (dao.updateEmployee(employee)) {
            String subject = "EMS: Employee Updated";
            String body = "Your employee profile has been updated in the system.";
            EmailUtil.sendEmail(employee.getEmail(), subject, body);
            resp.sendRedirect(req.getContextPath() + "/admin?action=list&msg=updated");
            return;
        }

        req.setAttribute("errorMessage", "Failed to update employee.");
        req.getRequestDispatcher("/error.jsp").forward(req, resp);
    }

    // --- Delete ---

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {

        int id = parseId(req.getParameter("id"));
        if (id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/admin?action=list");
            return;
        }

        dao.deleteEmployee(id);
        resp.sendRedirect(req.getContextPath() + "/admin?action=list&msg=deleted");
    }

    // --- Helpers ---

    private Employee buildEmployeeFromRequest(HttpServletRequest req) {
        Employee employee = new Employee();
        employee.setName(req.getParameter("name"));
        employee.setEmail(req.getParameter("email"));
        employee.setDepartment(req.getParameter("department"));
        employee.setDesignation(req.getParameter("designation"));
        employee.setSalary(Double.parseDouble(req.getParameter("salary")));
        employee.setPhone(req.getParameter("phone"));
        employee.setJoinDate(Date.valueOf(req.getParameter("joinDate")));
        return employee;
    }

    private int parseId(String idParam) {
        if (idParam == null) {
            return -1;
        }
        try {
            return Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean isAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
