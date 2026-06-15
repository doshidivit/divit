package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/employee/dashboard")
public class EmployeeServlet extends HttpServlet {

    private EmployeeDAO dao = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Security check
        HttpSession session = request.getSession(false);
        if (session == null || !"EMPLOYEE".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        Employee emp = dao.getEmployeeByUserId(userId);

        if (emp == null) {
            request.setAttribute("error", "No profile found for your account.");
        }

        request.setAttribute("employee", emp);
        request.getRequestDispatcher("/employee-dashboard.jsp").forward(request, response);
    }
}