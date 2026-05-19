<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
    if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="nextOrder" value="${sortOrder eq 'ASC' ? 'DESC' : 'ASC'}" />
<c:set var="nameOrder" value="${sortColumn eq 'name' ? nextOrder : 'ASC'}" />
<c:set var="deptOrder" value="${sortColumn eq 'department' ? nextOrder : 'ASC'}" />
<c:set var="salaryOrder" value="${sortColumn eq 'salary' ? nextOrder : 'ASC'}" />
<c:set var="serialStart" value="${(currentPage - 1) * pageSize}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">Admin Workspace</span>
    <div class="nav-links">
        <span class="nav-user">
            <c:out value="${sessionScope.username}" />
        </span>
        <a href="${ctx}/logout">Sign Out</a>
    </div>
</nav>

<div class="page-wrapper">
    <div class="card card-wide">

        <c:if test="${param.msg != null}">
            <div class="alert alert-success">
                <c:if test="${param.msg eq 'added'}">Employee added successfully.</c:if>
                <c:if test="${param.msg eq 'updated'}">Employee updated successfully.</c:if>
                <c:if test="${param.msg eq 'deleted'}">Employee deleted successfully.</c:if>
            </div>
        </c:if>

        <div class="dashboard-header">
            <div class="page-heading">
                <h2>Employee Records</h2>
                <p>Add, update, delete, and review employee details from one place.</p>
            </div>
            <a href="${ctx}/admin?action=showAdd" class="btn btn-primary">Add Employee</a>
        </div>

        <div class="stats-row">
            <div class="stat-item">
                <span class="stat-label">Total employees</span>
                <span class="stat-value"><c:out value="${totalCount}" /></span>
            </div>
            <div class="stat-item">
                <span class="stat-label">Page</span>
                <span class="stat-value"><c:out value="${currentPage}" /> / <c:out value="${totalPages}" /></span>
            </div>
            <div class="stat-item">
                <span class="stat-label">Sorted by</span>
                <span class="stat-value"><c:out value="${sortColumn}" /></span>
            </div>
        </div>

        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>
                            <a class="sort-link ${sortColumn eq 'name' ? 'active' : ''}"
                               href="${ctx}/admin?action=list&sort=name&order=${nameOrder}">
                                Name <c:if test="${sortColumn eq 'name'}">(<c:out value="${sortOrder}" />)</c:if>
                            </a>
                        </th>
                        <th>Email</th>
                        <th>
                            <a class="sort-link ${sortColumn eq 'department' ? 'active' : ''}"
                               href="${ctx}/admin?action=list&sort=department&order=${deptOrder}">
                                Department <c:if test="${sortColumn eq 'department'}">(<c:out value="${sortOrder}" />)</c:if>
                            </a>
                        </th>
                        <th>Designation</th>
                        <th>
                            <a class="sort-link ${sortColumn eq 'salary' ? 'active' : ''}"
                               href="${ctx}/admin?action=list&sort=salary&order=${salaryOrder}">
                                Salary <c:if test="${sortColumn eq 'salary'}">(<c:out value="${sortOrder}" />)</c:if>
                            </a>
                        </th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${employees == null || employees.isEmpty()}">
                        <tr>
                            <td colspan="7" class="empty-state">
                                No employees found. Add one to get started.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="emp" items="${employees}" varStatus="status">
                            <tr>
                                <td class="muted">
                                    <c:out value="${serialStart + status.index + 1}" />
                                </td>
                                <td>
                                    <span class="employee-name">
                                        <strong><c:out value="${emp.name}" /></strong>
                                        <span>ID #<c:out value="${emp.id}" /></span>
                                    </span>
                                </td>
                                <td class="muted"><c:out value="${emp.email}" /></td>
                                <td><c:out value="${emp.department}" /></td>
                                <td><c:out value="${emp.designation}" /></td>
                                <td>INR <c:out value="${emp.salary}" /></td>
                                <td>
                                    <div class="row-actions">
                                        <a href="${ctx}/admin?action=showEdit&id=${emp.id}" class="btn btn-secondary btn-sm">Edit</a>
                                        <a href="${ctx}/admin?action=delete&id=${emp.id}"
                                           class="btn btn-danger btn-sm"
                                           onclick="return confirm('Delete this employee record?');">Delete</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>

        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="${ctx}/admin?action=list&page=${currentPage - 1}&sort=${sortColumn}&order=${sortOrder}">Prev</a>
            </c:if>

            <c:forEach var="i" begin="1" end="${totalPages}">
                <c:choose>
                    <c:when test="${i == currentPage}">
                        <span class="active"><c:out value="${i}" /></span>
                    </c:when>
                    <c:otherwise>
                        <a href="${ctx}/admin?action=list&page=${i}&sort=${sortColumn}&order=${sortOrder}"><c:out value="${i}" /></a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>

            <c:if test="${currentPage < totalPages}">
                <a href="${ctx}/admin?action=list&page=${currentPage + 1}&sort=${sortColumn}&order=${sortOrder}">Next</a>
            </c:if>
        </div>

    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>
</body>
</html>
