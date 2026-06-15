package com.ems.model;

public class Employee {

    private int    id;
    private String name;
    private String department;
    private double salary;
    private String email;
    private int    userId;   // links to users table

    // Default constructor (required by JSTL/JSP)
    public Employee() {}

    // Constructor with all fields
    public Employee(int id, String name, String department,
                    double salary, String email, int userId) {
        this.id         = id;
        this.name       = name;
        this.department = department;
        this.salary     = salary;
        this.email      = email;
        this.userId     = userId;
    }

    // Getters
    public int    getId()         { return id; }
    public String getName()       { return name; }
    public String getDepartment() { return department; }
    public double getSalary()     { return salary; }
    public String getEmail()      { return email; }
    public int    getUserId()     { return userId; }

    // Setters
    public void setId(int id)                 { this.id = id; }
    public void setName(String name)          { this.name = name; }
    public void setDepartment(String dept)    { this.department = dept; }
    public void setSalary(double salary)      { this.salary = salary; }
    public void setEmail(String email)        { this.email = email; }
    public void setUserId(int userId)         { this.userId = userId; }
}