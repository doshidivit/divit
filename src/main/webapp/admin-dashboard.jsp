<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    if (session.getAttribute("role") == null || !session.getAttribute("role").equals("ADMIN")) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard — EMS</title>
    <style>
        * { box-sizing: border-box; font-family: Arial, sans-serif; margin: 0; padding: 0; }
        body { background: #f0f2f5; }
        header { background: #4f46e5; color: white; padding: 16px 30px;
            display: flex; justify-content: space-between; align-items: center; }
        header h1 { font-size: 20px; }
        header a  { color: white; text-decoration: none; font-size: 14px; }
        .container { max-width: 1100px; margin: 30px auto; padding: 0 20px; }
        .top-bar { display: flex; justify-content: space-between; align-items: center;
            margin-bottom: 20px; }
        .btn { padding: 10px 20px; background: #4f46e5; color: white;
            border-radius: 6px; text-decoration: none; font-size: 14px; }
        table { width: 100%; border-collapse: collapse; background: white;
            border-radius: 10px; overflow: hidden;
            box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        th { background: #4f46e5; color: white; padding: 14px 16px; text-align: left; }
        th a { color: white; text-decoration: none; }
        td { padding: 12px 16px; border-bottom: 1px solid #f1f1f1; }
        tr:hover td { background: #f9f9ff; }
        .action-links a { margin-right: 10px; text-decoration: none; font-size: 13px; color: #4f46e5; }
        .action-links a.del { color: #dc2626; }
        .pagination { margin-top: 20px; display: flex; gap: 8px; }
        .pagination a { padding: 8px 14px; background: white; border-radius: 6px;
            text-decoration: none; color: #333; border: 1px solid #ddd; }
        .pagination a.active { background: #4f46e5; color: white; border-color: #4f46e5; }
        .badge { font-size: 12px; background: #e0e7ff; color: #3730a3;
            padding: 3px 8px; border-radius: 20px; }
    </style>
</head>
<body>

<header>
    <h1>🏢 Admin Dashboard</h1>
    <span>Welcome, ${sessionScope.username} &nbsp;|&nbsp;
        <a href="<%= request.getContextPath() %>/logout">Logout</a>
    </span>
</header>

<div class="container">

    <!-- SUCCESS BANNER -->
    <% if (request.getAttribute("successMsg") != null
            && !request.getAttribute("successMsg").toString().isEmpty()) { %>
    <div style="background:#d1fae5; border:1px solid #6ee7b7; color:#065f46;
                padding:14px 18px; border-radius:8px; margin-bottom:20px; font-size:14px;">
        <%= request.getAttribute("successMsg") %>
    </div>
    <% } %>

    <!-- ERROR BANNER -->
    <% if (request.getAttribute("errorMsg") != null
            && !request.getAttribute("errorMsg").toString().isEmpty()) { %>
    <div style="background:#fee2e2; border:1px solid #fca5a5; color:#991b1b;
                padding:14px 18px; border-radius:8px; margin-bottom:20px; font-size:14px;">
        <%= request.getAttribute("errorMsg") %>
    </div>
    <% } %>

    <div class="top-bar">
        <h2>All Employees
            <span class="badge">Total: ${totalEmployees}</span>
        </h2>
        <a class="btn" href="<%= request.getContextPath() %>/admin/add">+ Add Employee</a>
    </div>

    <table>
        <thead>
        <tr>
            <th>#</th>
            <th><a href="?sortBy=name&page=1">Name ↕</a></th>
            <th><a href="?sortBy=department&page=1">Department ↕</a></th>
            <th><a href="?sortBy=salary&page=1">Salary ↕</a></th>
            <th>Email</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="emp" items="${employees}" varStatus="loop">
            <tr>
                <td>${loop.index + 1}</td>
                <td>${emp.name}</td>
                <td>${emp.department}</td>
                <td>₹${emp.salary}</td>
                <td>${emp.email}</td>
                <td class="action-links">
                    <a href="<%= request.getContextPath() %>/admin/edit?id=${emp.id}">✏️ Edit</a>
                    <a class="del"
                       href="<%= request.getContextPath() %>/admin/delete?id=${emp.id}"
                       onclick="return confirm('Delete ${emp.name}? This cannot be undone.')">
                        🗑 Delete
                    </a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty employees}">
            <tr>
                <td colspan="6" style="text-align:center; color:#999; padding:30px;">
                    No employees found. Click "+ Add Employee" to get started.
                </td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <!-- Pagination -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&sortBy=${sortBy}"
                   class="${i == currentPage ? 'active' : ''}">
                        ${i}
                </a>
            </c:forEach>
        </div>
    </c:if>

</div>
</body>
</html>