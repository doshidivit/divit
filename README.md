# Employee Management System

A web-based Employee Management System built with Java Servlets, JSP, JDBC, and MySQL.
Deployed on Apache Tomcat 10.

## Tech Stack
- Java 21
- Jakarta Servlets + JSP
- JDBC (MySQL Connector)
- JavaMail API (Gmail SMTP)
- Apache Tomcat 10
- MySQL 8
- Maven

## Features
- Role-based login (Admin / Employee)
- Admin: Add, Edit, Delete, View employees (CRUD)
- Pagination (5 records per page)
- Sorting by Name, Department, Salary
- Email notification on employee creation and update
- Employee: View own profile

## Database Setup
```sql
CREATE DATABASE ems_db;
USE ems_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','EMPLOYEE') NOT NULL
);

CREATE TABLE employees (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    salary DECIMAL(10,2),
    email VARCHAR(100),
    user_id INT DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (username, password, role) VALUES
    ('admin', 'admin123', 'ADMIN'),
    ('john',  'john123',  'EMPLOYEE');

INSERT INTO employees (name, department, salary, email, user_id) VALUES
    ('John Smith', 'Engineering', 75000.00, 'john@company.com', 2);
```

## How to Run
1. Clone this repository
2. Set up MySQL and run the SQL above
3. Update `src/main/java/com/ems/util/DBConnection.java` with your MySQL credentials
4. Run `mvn clean package`
5. Copy `target/EmployeeManagement.war` to your Tomcat `webapps/` folder
6. Start Tomcat
7. Open `http://localhost:8080/EmployeeManagement/login`

## Login Credentials
| Username | Password | Role |
|---|---|---|
| admin | admin123 | Admin |
| john | john123 | Employee |

## Project Structure
```
src/main/java/com/ems/
├── model/      → Employee.java
├── dao/        → EmployeeDAO.java
├── servlet/    → LoginServlet, AdminServlet, EmployeeServlet, LogoutServlet
└── util/       → DBConnection.java, EmailService.java

src/main/webapp/
├── login.jsp
├── admin-dashboard.jsp
├── employee-dashboard.jsp
├── add-employee.jsp
├── edit-employee.jsp
└── WEB-INF/web.xml

To be accessed locally at: http://localhost:8080/EmployeeManagement/login
```

