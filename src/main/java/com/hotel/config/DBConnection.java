package com.hotel.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    // Read values from Render Environment Variables
    private static final String URL =
            System.getenv().getOrDefault(
                    "DB_URL",
                    "jdbc:postgresql://localhost:5432/hotel");

    private static final String USER =
            System.getenv().getOrDefault(
                    "DB_USER",
                    "postgres");

    private static final String PASSWORD =
            System.getenv().getOrDefault(
                    "DB_PASSWORD",
                    "1234");

    private DBConnection() {
    }

    public static Connection getConnection() {

        try {

            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (SQLException e) {

            System.out.println("Database Connection Failed");
            System.out.println(e.getMessage());

            return null;
        }
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            if (connection != null) {
                System.out.println("Database Connected Successfully");
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }
}