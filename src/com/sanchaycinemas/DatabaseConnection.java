// File: src/com/sanchaycinemas/DatabaseConnection.java
package com.sanchaycinemas;

import java.sql.*;

public class DatabaseConnection {
    private static Connection connection;
    
    // ⚠️ UPDATE THESE VALUES
    private static final String DB_URL = "jdbc:mysql://localhost:3306/sanchay_cinemas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Sanchay@219"; // ⚠️ CHANGE TO YOUR MYSQL PASSWORD

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            } catch (ClassNotFoundException e) {
                System.err.println("✗ MySQL JDBC Driver not found!");
                throw new SQLException("JDBC Driver not found", e);
            } catch (SQLException e) {
                System.err.println("✗ Database connection failed!");
                System.err.println("  Error: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }

    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("  Connected to: sanchay_cinemas");
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}