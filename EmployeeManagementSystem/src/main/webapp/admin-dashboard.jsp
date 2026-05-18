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
    <title>Admin Dashboard - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">EMS - Admin</span>
    <div class="nav-links">
        <span style="color: #c9d8e8; font-size: 14px;">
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
            <h2>All Employees</h2>
            <a href="${ctx}/admin?action=showAdd" class="btn btn-primary">Add Employee</a>
        </div>

        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th><a href="${ctx}/admin?action=list&sort=name&order=${nameOrder}">Name</a></th>
                        <th>Email</th>
                        <th><a href="${ctx}/admin?action=list&sort=department&order=${deptOrder}">Department</a></th>
                        <th>Designation</th>
                        <th><a href="${ctx}/admin?action=list&sort=salary&order=${salaryOrder}">Salary</a></th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${employees == null || employees.isEmpty()}">
                        <tr>
                            <td colspan="7" style="text-align: center; color: #7f8c8d; padding: 28px;">
                                No employees found. Add one to get started.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="emp" items="${employees}" varStatus="status">
                            <tr>
                                <td style="color: #adb5bd;">
                                    <c:out value="${serialStart + status.index + 1}" />
                                </td>
                                <td><strong><c:out value="${emp.name}" /></strong></td>
                                <td style="color: #7f8c8d;"><c:out value="${emp.email}" /></td>
                                <td><c:out value="${emp.department}" /></td>
                                <td><c:out value="${emp.designation}" /></td>
                                <td>INR <c:out value="${emp.salary}" /></td>
                                <td>
                                    <a href="${ctx}/admin?action=showEdit&id=${emp.id}" class="btn btn-secondary btn-sm">Edit</a>
                                    <a href="${ctx}/admin?action=delete&id=${emp.id}"
                                       class="btn btn-danger btn-sm"
                                       onclick="return confirm('Delete this employee record?');">Delete</a>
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
