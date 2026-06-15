package com.ems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Change these three values to match your setup
    private static final String URL      = "jdbc:mysql://localhost:3306/ems_db";
    private static final String USER     = "ems_user";
    private static final String PASSWORD = "your_mysql_password"; // change this according to machine

    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Return a live connection to MySQL
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found. Check pom.xml.", e);
        }
    }
}