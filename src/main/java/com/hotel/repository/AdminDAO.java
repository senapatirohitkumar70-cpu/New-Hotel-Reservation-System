package com.hotel.repository;

import com.hotel.config.DBConnection;
import com.hotel.model.Admin;

import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class AdminDAO {

    private Connection con;

    // ==========================
    // Admin Login
    // ==========================

    public Admin login(String username, String password) {

        con = DBConnection.getConnection();

        if (con == null) {
            return null;
        }

        String sql = """
                SELECT *
                FROM admins
                WHERE username = ?
                AND password = ?
                """;

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Admin admin = new Admin();

                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));

                rs.close();
                ps.close();

                return admin;
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());
        }

        return null;
    }
}