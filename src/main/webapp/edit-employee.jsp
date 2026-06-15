<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    com.ems.model.Employee emp = (com.ems.model.Employee) request.getAttribute("employee");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Employee</title>
    <style>
        * { box-sizing: border-box; font-family: Arial, sans-serif; }
        body { background: #f0f2f5; display: flex; justify-content: center; padding: 40px 20px; }
        .card { background: white; padding: 30px; border-radius: 10px;
            width: 500px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        h2 { margin-bottom: 24px; }
        label { display: block; font-size: 14px; color: #555; margin-bottom: 6px; }
        input { width: 100%; padding: 10px; border: 1px solid #ddd;
            border-radius: 6px; font-size: 15px; margin-bottom: 16px; }
        .btn { padding: 12px 24px; background: #059669; color: white;
            border: none; border-radius: 6px; cursor: pointer; font-size: 15px; }
        .back { margin-left: 12px; color: #4f46e5; text-decoration: none; }
        .error { background: #fee2e2; color: #dc2626; padding: 10px;
            border-radius: 6px; margin-bottom: 16px; }
    </style>
</head>
<body>
<div class="card">
    <h2>Edit Employee</h2>

    <% if (request.getAttribute("error") != null) { %>
    <div class="error"><%= request.getAttribute("error") %></div>
    <% } %>

    <% if (emp != null) { %>
    <form action="<%= request.getContextPath() %>/admin/edit" method="post">
        <!-- Hidden field to pass the employee ID -->
        <input type="hidden" name="id" value="<%= emp.getId() %>" />

        <label>Full Name</label>
        <input type="text" name="name" value="<%= emp.getName() %>" required />

        <label>Department</label>
        <input type="text" name="department" value="<%= emp.getDepartment() %>" required />

        <label>Salary (₹)</label>
        <input type="number" name="salary" value="<%= emp.getSalary() %>" step="0.01" required />

        <label>Email Address</label>
        <input type="email" name="email" value="<%= emp.getEmail() %>" required />

        <button class="btn" type="submit">Save Changes</button>
        <a class="back" href="<%= request.getContextPath() %>/admin/dashboard">← Back</a>
    </form>
    <% } %>
</div>
</body>
</html>