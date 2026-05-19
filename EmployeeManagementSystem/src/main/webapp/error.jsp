<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error - EMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">Employee Management System</span>
</nav>

<div class="page-wrapper">
    <div class="card card-form error-card">
        <h2>Something Went Wrong</h2>
        <p>
            <%= request.getAttribute("errorMessage") != null
                ? request.getAttribute("errorMessage")
                : "An unexpected error occurred." %>
        </p>
        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Go to Login</a>
    </div>
</div>

<footer>
    Copyright 2025 Employee Management System
</footer>
</body>
</html>
