<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session != null && session.getAttribute("role") != null) {
        String role = (String) session.getAttribute("role");
        if ("ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }
        if ("EMPLOYEE".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/employee");
            return;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">Employee Management System</span>
</nav>

<div class="page-wrapper">
    <div class="card card-form login-card">
        <div class="login-mark">
            <h2>Sign in</h2>
            <span>Use your EMS account to continue.</span>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error"><%= request.getAttribute("error") %></div>
        <% } %>

        <% if ("expired".equals(request.getParameter("msg"))) { %>
            <div class="alert alert-error">Your session has expired. Please log in again.</div>
        <% } %>

        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" placeholder="Enter your username" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter your password" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">
                Sign In
            </button>
        </form>
    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>

</body>
</html>
