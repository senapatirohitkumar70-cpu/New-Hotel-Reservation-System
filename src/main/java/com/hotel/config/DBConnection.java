package com.hotel.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    // Read values from Render Environment Variables
    private static final String URL = System.getenv("DB_URL");
private static final String USER = System.getenv("DB_USER");
private static final String PASSWORD = System.getenv("DB_PASSWORD");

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
System.out.println("DB_URL = " + URL);
System.out.println("DB_USER = " + USER);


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
