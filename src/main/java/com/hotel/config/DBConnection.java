package com.hotel.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    // Database Configuration
    private static final String URL = "jdbc:postgresql://localhost:5432/hotel";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    // Prevent object creation
    private DBConnection() {
    }

    /**
     * Returns a database connection.
     */
   public static Connection getConnection() {

    try {
        return DriverManager.getConnection(URL, USER, PASSWORD);

    } catch (SQLException e) {

        System.out.println("Database Connection Failed");
        System.out.println(e.getMessage());

        return null;
    }
}

    /**
     * Test Database Connection
     */
    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            if (connection != null) {
                System.out.println("✅ Database Connected Successfully");
            }

        } catch (SQLException e) {
            System.out.println("❌ Database Connection Failed");
            e.printStackTrace();
        }
    }
}