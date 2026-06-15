<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("role") == null || !session.getAttribute("role").equals("EMPLOYEE")) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>My Profile — EMS</title>
    <style>
        * { box-sizing: border-box; font-family: Arial, sans-serif; }
        body { background: #f0f2f5; }
        header { background: #059669; color: white; padding: 16px 30px;
            display: flex; justify-content: space-between; }
        header a { color: white; }
        .container { max-width: 600px; margin: 40px auto; padding: 0 20px; }
        .card { background: white; padding: 30px; border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        .card h2 { margin-bottom: 20px; color: #333; }
        .field { margin-bottom: 16px; }
        .field label { font-size: 12px; color: #888; text-transform: uppercase; }
        .field p { font-size: 18px; color: #111; margin-top: 4px; }
        .error { color: #dc2626; }
    </style>
</head>
<body>
<header>
    <h1>Employee Portal</h1>
    <a href="<%= request.getContextPath() %>/logout">Logout</a>
</header>

<div class="container">
    <div class="card">
        <h2>My Profile</h2>

        <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= request.getAttribute("error") %></p>
        <% } else {
            com.ems.model.Employee emp = (com.ems.model.Employee) request.getAttribute("employee");
            if (emp != null) { %>
        <div class="field">
            <label>Full Name</label>
            <p><%= emp.getName() %></p>
        </div>
        <div class="field">
            <label>Department</label>
            <p><%= emp.getDepartment() %></p>
        </div>
        <div class="field">
            <label>Salary</label>
            <p>₹<%= emp.getSalary() %></p>
        </div>
        <div class="field">
            <label>Email</label>
            <p><%= emp.getEmail() %></p>
        </div>
        <%  } } %>
    </div>
</div>
</body>
</html>