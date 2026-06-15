<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>EMS — Login</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: Arial, sans-serif; }
        body { background: #f0f2f5; display: flex; justify-content: center;
            align-items: center; min-height: 100vh; }
        .card { background: white; padding: 40px; border-radius: 10px;
            width: 360px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }
        h2 { text-align: center; color: #333; margin-bottom: 24px; }
        label { display: block; font-size: 14px; color: #555; margin-bottom: 6px; }
        input { width: 100%; padding: 10px 14px; border: 1px solid #ddd;
            border-radius: 6px; font-size: 15px; margin-bottom: 16px; }
        button { width: 100%; padding: 12px; background: #4f46e5; color: white;
            border: none; border-radius: 6px; font-size: 16px; cursor: pointer; }
        button:hover { background: #4338ca; }
        .error { background: #fee2e2; color: #dc2626; padding: 10px;
            border-radius: 6px; margin-bottom: 16px; font-size: 14px; }
    </style>
</head>
<body>
<div class="card">
    <h2>Employee Management System</h2>

    <!-- Show error message if login failed -->
    <% if (request.getAttribute("error") != null) { %>
    <div class="error"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/login" method="post">
        <label>Username</label>
        <input type="text" name="username" placeholder="Enter username" required />

        <label>Password</label>
        <input type="password" name="password" placeholder="Enter password" required />

        <button type="submit">Login</button>
    </form>
</div>
</body>
</html>