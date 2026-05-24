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
<c:choose>
    <c:when test="${sortColumn eq 'department'}">
        <c:set var="sortLabel" value="Department" />
    </c:when>
    <c:when test="${sortColumn eq 'salary'}">
        <c:set var="sortLabel" value="Salary" />
    </c:when>
    <c:otherwise>
        <c:set var="sortLabel" value="Name" />
    </c:otherwise>
</c:choose>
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
            <div class="alert alert-success toast toast-success" role="status" aria-live="polite">
                <c:choose>
                    <c:when test="${param.msg eq 'added' && param.name != null}">
                        Employee "<c:out value='${param.name}' />" added successfully.
                    </c:when>
                    <c:when test="${param.msg eq 'updated' && param.name != null}">
                        Employee "<c:out value='${param.name}' />" updated successfully.
                    </c:when>
                    <c:when test="${param.msg eq 'deleted' && param.name != null}">
                        Employee "<c:out value='${param.name}' />" deleted successfully.
                    </c:when>
                    <c:when test="${param.msg eq 'added'}">Employee added successfully.</c:when>
                    <c:when test="${param.msg eq 'updated'}">Employee updated successfully.</c:when>
                    <c:when test="${param.msg eq 'deleted'}">Employee deleted successfully.</c:when>
                </c:choose>
            </div>
        </c:if>

        <div class="dashboard-header">
            <div class="page-heading">
                <h2>Employee Records</h2>
                <p>Add, update, delete, and review employee details from one place.</p>
            </div>
            <a href="${ctx}/admin?action=showAdd" class="btn btn-primary">Add Employee</a>
        </div>

        <form class="sort-panel" action="${ctx}/admin" method="get">
            <input type="hidden" name="action" value="list">
            <div class="sort-field">
                <label for="sort">Sort column</label>
                <select id="sort" name="sort">
                    <option value="name" <c:if test="${sortColumn eq 'name'}">selected</c:if>>Name</option>
                    <option value="department" <c:if test="${sortColumn eq 'department'}">selected</c:if>>Department</option>
                    <option value="salary" <c:if test="${sortColumn eq 'salary'}">selected</c:if>>Salary</option>
                </select>
            </div>
            <div class="sort-toggle" role="radiogroup" aria-labelledby="sortDirectionLabel">
                <span id="sortDirectionLabel" class="sort-toggle-title">Direction</span>
                <div class="sort-toggle-options">
                    <label class="${sortOrder eq 'ASC' ? 'active' : ''}">
                        <input type="radio" name="order" value="ASC" <c:if test="${sortOrder eq 'ASC'}">checked</c:if>>
                        Ascending
                    </label>
                    <label class="${sortOrder eq 'DESC' ? 'active' : ''}">
                        <input type="radio" name="order" value="DESC" <c:if test="${sortOrder eq 'DESC'}">checked</c:if>>
                        Descending
                    </label>
                </div>
            </div>
            <button type="submit" class="btn btn-secondary">Apply Sort</button>
        </form>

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
                <span class="stat-value"><c:out value="${sortLabel}" /> <c:out value="${sortOrder}" /></span>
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
                                        <button type="button"
                                                class="btn btn-danger btn-sm js-delete-btn"
                                                data-delete-url="${ctx}/admin?action=delete&id=${emp.id}">
                                            Delete
                                        </button>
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

<div class="confirm-backdrop" id="deleteConfirm" aria-hidden="true">
    <div class="confirm-dialog" role="dialog" aria-modal="true" aria-labelledby="deleteConfirmTitle">
        <div class="confirm-icon">!</div>
        <h3 id="deleteConfirmTitle">Delete employee?</h3>
        <p>
            This will permanently remove
            <strong id="deleteEmployeeName">this employee</strong>
            from the records.
        </p>
        <div class="confirm-actions">
            <button type="button" class="btn btn-secondary" id="cancelDelete">Cancel</button>
            <a href="#" class="btn btn-danger" id="confirmDelete">Delete</a>
        </div>
    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>
<script>
    (function () {
        const modal = document.getElementById('deleteConfirm');
        const nameTarget = document.getElementById('deleteEmployeeName');
        const confirmLink = document.getElementById('confirmDelete');
        const cancelButton = document.getElementById('cancelDelete');
        const sortDirectionInputs = document.querySelectorAll('.sort-toggle input');

        function closeModal() {
            modal.classList.remove('is-open');
            modal.setAttribute('aria-hidden', 'true');
            confirmLink.setAttribute('href', '#');
        }

        document.querySelectorAll('.js-delete-btn').forEach(function (button) {
            button.addEventListener('click', function () {
                const row = button.closest('tr');
                const employeeNameNode = row ? row.querySelector('.employee-name strong') : null;
                const employeeName = employeeNameNode ? employeeNameNode.textContent.trim() : 'this employee';
                nameTarget.textContent = employeeName || 'this employee';
                confirmLink.setAttribute('href', button.dataset.deleteUrl);
                modal.classList.add('is-open');
                modal.setAttribute('aria-hidden', 'false');
                cancelButton.focus();
            });
        });

        cancelButton.addEventListener('click', closeModal);
        modal.addEventListener('click', function (event) {
            if (event.target === modal) {
                closeModal();
            }
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && modal.classList.contains('is-open')) {
                closeModal();
            }
        });
        sortDirectionInputs.forEach(function (input) {
            input.addEventListener('change', function () {
                sortDirectionInputs.forEach(function (item) {
                    item.closest('label').classList.toggle('active', item.checked);
                });
            });
        });
    }());
</script>
</body>
</html>
