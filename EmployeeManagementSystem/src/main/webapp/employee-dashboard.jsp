<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
    if (session == null || !"EMPLOYEE".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">Employee Portal</span>
    <div class="nav-links">
        <span class="nav-user">
            Hello, <c:out value="${sessionScope.username}" />
        </span>
        <a href="${pageContext.request.contextPath}/logout">Sign Out</a>
    </div>
</nav>

<div class="page-wrapper">
    <div class="card card-wide">
        <div class="dashboard-header">
            <div class="page-heading">
                <h2>My Profile</h2>
                <p>Your current employee record from ems_db.</p>
            </div>
        </div>

        <c:choose>
            <c:when test="${employee != null}">
                <div class="stats-row">
                    <div class="stat-item">
                        <span class="stat-label">Employee ID</span>
                        <span class="stat-value">#<c:out value="${employee.id}" /></span>
                    </div>
                    <div class="stat-item">
                        <span class="stat-label">Department</span>
                        <span class="stat-value"><c:out value="${employee.department}" /></span>
                    </div>
                    <div class="stat-item">
                        <span class="stat-label">Designation</span>
                        <span class="stat-value"><c:out value="${employee.designation}" /></span>
                    </div>
                </div>
                <div class="profile-grid">
                    <div class="profile-item">
                        <label>Full Name</label>
                        <span><c:out value="${employee.name}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Email Address</label>
                        <span><c:out value="${employee.email}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Department</label>
                        <span><c:out value="${employee.department}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Designation</label>
                        <span><c:out value="${employee.designation}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Salary</label>
                        <span>INR <c:out value="${employee.salary}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Phone</label>
                        <span>
                            <c:choose>
                                <c:when test="${employee.phone != null && employee.phone ne ''}">
                                    <c:out value="${employee.phone}" />
                                </c:when>
                                <c:otherwise>-</c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <div class="profile-item">
                        <label>Date of Joining</label>
                        <span><c:out value="${employee.joinDate}" /></span>
                    </div>
                    <div class="profile-item">
                        <label>Employee ID</label>
                        <span>#<c:out value="${employee.id}" /></span>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <p class="empty-state">Profile data could not be loaded.</p>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>
</body>
</html>
