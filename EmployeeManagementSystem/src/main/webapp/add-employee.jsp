<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // session is implicitly available in JSP
    if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Employee - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">Admin Workspace</span>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/admin">Back to Dashboard</a>
        <a href="${pageContext.request.contextPath}/logout">Sign Out</a>
    </div>
</nav>

<div class="page-wrapper">
    <div class="card card-form">
        <div class="page-heading">
            <h2>Add New Employee</h2>
            <p>Create a new employee record in ems_db.</p>
        </div>

        <form action="${pageContext.request.contextPath}/admin" method="post">
            <input type="hidden" name="action" value="add">

            <div class="form-grid">
                <div class="form-group full-width">
                    <label for="name">Full Name</label>
                    <input type="text" id="name" name="name" required placeholder="e.g. Arjun Mehta">
                </div>
                <div class="form-group full-width">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" required placeholder="employee@example.com">
                </div>
                <div class="form-group">
                    <label for="department">Department</label>
                    <select id="department" name="department" required>
                        <option value="" disabled selected>Select department</option>
                        <option>Engineering</option>
                        <option>Human Resources</option>
                        <option>Finance</option>
                        <option>Marketing</option>
                        <option>Operations</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="designation">Designation</label>
                    <input type="text" id="designation" name="designation" required placeholder="e.g. Software Engineer">
                </div>
                <div class="form-group">
                    <label for="salary">Salary (INR)</label>
                    <input type="number" id="salary" name="salary" required min="0" step="500" placeholder="e.g. 75000">
                </div>
                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" placeholder="e.g. 9876543210">
                </div>
                <div class="form-group full-width">
                    <label for="joinDate">Date of Joining</label>
                    <input type="date" id="joinDate" name="joinDate" required>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Save Employee</button>
                <a href="${pageContext.request.contextPath}/admin" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>
</body>
</html>
