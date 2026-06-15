<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Add Employee</title>
    <style>
        * { box-sizing: border-box; font-family: Arial, sans-serif; }
        body { background: #f0f2f5; display: flex; justify-content: center; padding: 40px 20px; }
        .card { background: white; padding: 30px; border-radius: 10px;
            width: 500px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        h2 { margin-bottom: 6px; color: #333; }
        .section-label { font-size: 12px; font-weight: bold; color: #4f46e5;
            text-transform: uppercase; letter-spacing: 1px;
            margin: 20px 0 12px; border-bottom: 2px solid #e0e7ff; padding-bottom: 4px; }
        label { display: block; font-size: 14px; color: #555; margin-bottom: 6px; }
        input { width: 100%; padding: 10px; border: 1px solid #ddd;
            border-radius: 6px; font-size: 15px; margin-bottom: 16px; }
        .btn { padding: 12px 24px; background: #4f46e5; color: white;
            border: none; border-radius: 6px; cursor: pointer; font-size: 15px; }
        .back { margin-left: 12px; color: #4f46e5; text-decoration: none; font-size: 14px; }
        .error { background: #fee2e2; color: #dc2626; padding: 10px;
            border-radius: 6px; margin-bottom: 16px; font-size: 14px; }
        .hint { font-size: 12px; color: #888; margin-top: -12px; margin-bottom: 14px; }
    </style>
</head>
<body>
<div class="card">
    <h2>Add New Employee</h2>

    <% if (request.getAttribute("error") != null) { %>
    <div class="error"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/admin/add" method="post">

        <div class="section-label">Employee Details</div>

        <label>Full Name</label>
        <input type="text" name="name" placeholder="e.g. Rahul Sharma" required />

        <label>Department</label>
        <input type="text" name="department" placeholder="e.g. Engineering" required />

        <label>Salary (Rs.)</label>
        <input type="number" name="salary" placeholder="e.g. 75000" step="0.01" min="0" required />

        <label>Email Address</label>
        <input type="email" name="email" placeholder="e.g. rahul@company.com" required />

        <div class="section-label">Login Account</div>

        <label>Username</label>
        <input type="text" name="username" placeholder="e.g. rahul.sharma" required />
        <p class="hint">Employee will use this to log in</p>

        <label>Password</label>
        <input type="password" name="password" placeholder="Set a password" required />
        <p class="hint">Share this with the employee privately</p>

        <button class="btn" type="submit">Add Employee</button>
        <a class="back" href="<%= request.getContextPath() %>/admin/dashboard">Back</a>

    </form>
</div>
</body>
</html>