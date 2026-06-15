package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import com.ems.util.EmailService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    private final EmployeeDAO dao = new EmployeeDAO();
    private static final int RECORDS_PER_PAGE = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/dashboard";

        switch (action) {

            case "/dashboard":
                showDashboard(request, response);
                break;

            case "/add":
                request.getRequestDispatcher("/add-employee.jsp")
                        .forward(request, response);
                break;

            case "/edit":
                int editId = Integer.parseInt(request.getParameter("id"));
                Employee emp = dao.getEmployeeById(editId);
                request.setAttribute("employee", emp);
                request.getRequestDispatcher("/edit-employee.jsp")
                        .forward(request, response);
                break;

            case "/delete":
                int delId = Integer.parseInt(request.getParameter("id"));
                Employee delEmp = dao.getEmployeeById(delId);
                boolean deleted = dao.deleteEmployee(delId);
                String delName = (delEmp != null) ? delEmp.getName() : "";
                String delMsg = deleted
                        ? "Employee '" + delName + "' deleted successfully."
                        : "Failed to delete employee.";
                redirect(response,
                        request.getContextPath() + "/admin/dashboard",
                        delMsg,
                        !deleted);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getPathInfo();
        if (action == null) action = "/dashboard";

        switch (action) {
            case "/add":
                addEmployee(request, response);
                break;
            case "/edit":
                updateEmployee(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        }
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    private void showDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null) {
            try { page = Integer.parseInt(pageParam); }
            catch (NumberFormatException ignored) {}
        }

        String sortBy = request.getParameter("sortBy");
        if (sortBy == null) sortBy = "name";

        List<Employee> employees  = dao.getAllEmployees(page, RECORDS_PER_PAGE, sortBy);
        int totalEmp              = dao.getTotalEmployees();
        int totalPages            = (int) Math.ceil((double) totalEmp / RECORDS_PER_PAGE);

        request.setAttribute("employees",   employees);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages",  totalPages);
        request.setAttribute("totalEmployees", totalEmp);
        request.setAttribute("sortBy",      sortBy);
        request.setAttribute("successMsg",  request.getParameter("success"));
        request.setAttribute("errorMsg",    request.getParameter("error"));

        request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
    }

    // ── Add Employee ──────────────────────────────────────────────────────────

    private void addEmployee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name      = request.getParameter("name").trim();
        String dept      = request.getParameter("department").trim();
        String email     = request.getParameter("email").trim();
        String salaryStr = request.getParameter("salary").trim();

        // Validation
        if (name.isEmpty() || dept.isEmpty() || email.isEmpty() || salaryStr.isEmpty()) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/add-employee.jsp").forward(request, response);
            return;
        }

        double salary;
        try {
            salary = Double.parseDouble(salaryStr);
            if (salary < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Salary must be a valid positive number.");
            request.getRequestDispatcher("/add-employee.jsp").forward(request, response);
            return;
        }

        Employee emp = new Employee();
        emp.setName(name);
        emp.setDepartment(dept);
        emp.setEmail(email);
        emp.setSalary(salary);
        emp.setUserId(0); // 0 = no login account linked; DAO stores NULL

        boolean saved = dao.addEmployee(emp);

        if (!saved) {
            request.setAttribute("error", "Failed to add employee. Check server logs.");
            request.getRequestDispatcher("/add-employee.jsp").forward(request, response);
            return;
        }

        //debug 2
        String username = request.getParameter("username").trim();
        String password = request.getParameter("password").trim();

        // Get the ID of the employee we just created
        Employee savedEmp = dao.getEmployeeByEmail(email);
        if (savedEmp != null) {
            dao.createUserAccount(username, password, savedEmp.getId());
        }

        // Send email notification
        boolean emailSent = EmailService.sendEmail(
                email,
                "Welcome - Your Employee Profile Has Been Created",
                "Dear " + name + ",\n\n"
                        + "Your employee record has been successfully created in our system.\n\n"
                        + "Department : " + dept   + "\n"
                        + "Salary     : " + salary + "\n\n"
                        + "Please contact HR if you have any questions.\n\n"
                        + "Regards,\nHR Team"
        );

        String emailStatus = emailSent
                ? "Email notification sent to " + email + "."
                : "Employee saved but email notification could not be sent.";

        String msg = "Employee '" + name + "' added successfully. " + emailStatus;
        redirect(response, request.getContextPath() + "/admin/dashboard", msg, false);
    }

    // ── Update Employee ───────────────────────────────────────────────────────

    private void updateEmployee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr     = request.getParameter("id");
        String name      = request.getParameter("name").trim();
        String dept      = request.getParameter("department").trim();
        String email     = request.getParameter("email").trim();
        String salaryStr = request.getParameter("salary").trim();

        // Validation
        if (name.isEmpty() || dept.isEmpty() || email.isEmpty() || salaryStr.isEmpty()) {
            Employee emp = dao.getEmployeeById(Integer.parseInt(idStr));
            request.setAttribute("employee", emp);
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/edit-employee.jsp").forward(request, response);
            return;
        }

        double salary;
        try {
            salary = Double.parseDouble(salaryStr);
        } catch (NumberFormatException e) {
            Employee emp = dao.getEmployeeById(Integer.parseInt(idStr));
            request.setAttribute("employee", emp);
            request.setAttribute("error", "Salary must be a valid number.");
            request.getRequestDispatcher("/edit-employee.jsp").forward(request, response);
            return;
        }

        Employee emp = new Employee();
        emp.setId(Integer.parseInt(idStr));
        emp.setName(name);
        emp.setDepartment(dept);
        emp.setEmail(email);
        emp.setSalary(salary);

        boolean updated = dao.updateEmployee(emp);

        if (!updated) {
            request.setAttribute("employee", emp);
            request.setAttribute("error", "Failed to update employee. Check server logs.");
            request.getRequestDispatcher("/edit-employee.jsp").forward(request, response);
            return;
        }

        boolean emailSent = EmailService.sendEmail(
                email,
                "Your Employee Profile Has Been Updated",
                "Dear " + name + ",\n\n"
                        + "Your employee record has been updated in our system.\n\n"
                        + "Updated Details:\n"
                        + "Department : " + dept   + "\n"
                        + "Salary     : " + salary + "\n\n"
                        + "Please contact HR if you did not request this change.\n\n"
                        + "Regards,\nHR Team"
        );

        String emailStatus = emailSent
                ? "Email notification sent to " + email + "."
                : "Record saved but email notification could not be sent.";

        String msg = "Employee '" + name + "' updated successfully. " + emailStatus;
        redirect(response, request.getContextPath() + "/admin/dashboard", msg, false);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void redirect(HttpServletResponse response, String path,
                          String message, boolean isError) throws IOException {
        String param   = isError ? "error" : "success";
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(path + "?" + param + "=" + encoded);
    }
}