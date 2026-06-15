package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private EmployeeDAO dao = new EmployeeDAO();

    // GET request → show the login page
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    // POST request → process the login form
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username").trim();
        String password = request.getParameter("password").trim();

        // Validate that fields are not empty
        if (username.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Username and password are required.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Check credentials in database
        String role = dao.validateUser(username, password);

        if (role == null) {
            // Wrong credentials
            request.setAttribute("error", "Invalid username or password.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Credentials correct → create session
        HttpSession session = request.getSession();
        session.setAttribute("username", username);
        session.setAttribute("role",     role);

        // Redirect based on role
        if ("ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            int userId = dao.getUserId(username);
            session.setAttribute("userId", userId);
            response.sendRedirect(request.getContextPath() + "/employee/dashboard");
        }
    }
}