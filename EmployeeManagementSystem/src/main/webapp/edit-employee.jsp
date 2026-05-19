<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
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
    <title>Edit Employee - EMS</title>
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
            <h2>Edit Employee</h2>
            <p>Update the selected employee record and notify the employee by email.</p>
        </div>

        <form action="${pageContext.request.contextPath}/admin" method="post">
            <input type="hidden" name="action" value="edit">
            <input type="hidden" name="id" value="${employee.id}">

            <div class="form-grid">
                <div class="form-group full-width">
                    <label for="name">Full Name</label>
                    <input type="text" id="name" name="name" required value="${employee.name}">
                </div>
                <div class="form-group full-width">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" required value="${employee.email}">
                </div>
                <div class="form-group">
                    <label for="department">Department</label>
                    <select id="department" name="department" required>
                        <option value="Engineering" <c:if test="${employee.department eq 'Engineering'}">selected</c:if>>Engineering</option>
                        <option value="Human Resources" <c:if test="${employee.department eq 'Human Resources'}">selected</c:if>>Human Resources</option>
                        <option value="Finance" <c:if test="${employee.department eq 'Finance'}">selected</c:if>>Finance</option>
                        <option value="Marketing" <c:if test="${employee.department eq 'Marketing'}">selected</c:if>>Marketing</option>
                        <option value="Operations" <c:if test="${employee.department eq 'Operations'}">selected</c:if>>Operations</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="designation">Designation</label>
                    <input type="text" id="designation" name="designation" required value="${employee.designation}">
                </div>
                <div class="form-group">
                    <label for="salary">Salary (INR)</label>
                    <input type="number" id="salary" name="salary" required min="0" step="500" value="${employee.salary}">
                </div>
                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" value="${employee.phone}">
                </div>
                <div class="form-group full-width">
                    <label for="joinDate">Date of Joining</label>
                    <input type="date" id="joinDate" name="joinDate" required value="${employee.joinDate}">
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Update Employee</button>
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
