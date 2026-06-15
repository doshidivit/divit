package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public boolean createUserAccount(String username, String password, int employeeId) {
        String checkSql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) return false; // username already taken
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'EMPLOYEE')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int userId = keys.getInt(1);
                // Link the user to the employee
                String updateSql = "UPDATE employees SET user_id = ? WHERE id = ?";
                try (Connection conn2 = DBConnection.getConnection();
                     PreparedStatement ps2 = conn2.prepareStatement(updateSql)) {
                    ps2.setInt(1, userId);
                    ps2.setInt(2, employeeId);
                    ps2.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Employee getEmployeeByEmail(String email) {
        String sql = "SELECT * FROM employees WHERE email = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ─── LOGIN ───────────────────────────────────────────────────────────────


    /**
     * Checks username + password. Returns the user's role ("ADMIN"/"EMPLOYEE")
     * or null if credentials are wrong.
     */
    public String validateUser(String username, String password) {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("role");   // "ADMIN" or "EMPLOYEE"
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;  // login failed
    }

    /**
     * Returns the user's id by username (needed to fetch employee profile).
     */
    public int getUserId(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    /**
     * Returns a page of employees (for pagination).
     * page starts at 1. sortBy must be a column name: name, department, salary.
     */
    public List<Employee> getAllEmployees(int page, int recordsPerPage, String sortBy) {
        List<Employee> list = new ArrayList<>();

        // Whitelist sortBy to prevent SQL injection
        if (!sortBy.equals("name") && !sortBy.equals("department") && !sortBy.equals("salary")) {
            sortBy = "name";
        }

        int offset = (page - 1) * recordsPerPage;
        String sql = "SELECT * FROM employees ORDER BY " + sortBy + " LIMIT ? OFFSET ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, recordsPerPage);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));   // convert each row to Employee object
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Total number of employees (used to calculate number of pages).
     */
    public int getTotalEmployees() {
        String sql = "SELECT COUNT(*) FROM employees";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get one employee by their employee id.
     */
    public Employee getEmployeeById(int id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get employee profile linked to a user account (for employee login).
     */
    public Employee getEmployeeByUserId(int userId) {
        String sql = "SELECT * FROM employees WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ─── CREATE ──────────────────────────────────────────────────────────────

    /**
     * Inserts a new employee into the database.
     * Returns true if successful.
     */
    public boolean addEmployee(Employee emp) {
        String sql = "INSERT INTO employees (name, department, salary, email, user_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getName());
            ps.setString(2, emp.getDepartment());
            ps.setDouble(3, emp.getSalary());
            ps.setString(4, emp.getEmail());

            // ← KEY FIX: if no user account linked, store NULL not 0
            if (emp.getUserId() > 0) {
                ps.setInt(5, emp.getUserId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ addEmployee failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    /**
     * Updates an existing employee's details by id.
     */
    public boolean updateEmployee(Employee emp) {
        String sql = "UPDATE employees SET name=?, department=?, salary=?, email=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getName());
            ps.setString(2, emp.getDepartment());
            ps.setDouble(3, emp.getSalary());
            ps.setString(4, emp.getEmail());
            ps.setInt(5,    emp.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    /**
     * Deletes an employee by their id.
     */
    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ─── HELPER ──────────────────────────────────────────────────────────────

    /**
     * Converts one row of a ResultSet into an Employee object.
     * Called internally to avoid repeating this code everywhere.
     */
    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setName(rs.getString("name"));
        emp.setDepartment(rs.getString("department"));
        emp.setSalary(rs.getDouble("salary"));
        emp.setEmail(rs.getString("email"));
        emp.setUserId(rs.getInt("user_id"));
        return emp;
    }
}