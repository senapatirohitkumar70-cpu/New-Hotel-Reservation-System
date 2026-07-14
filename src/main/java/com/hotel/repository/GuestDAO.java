package com.hotel.repository;
import com.hotel.config.DBConnection;
import com.hotel.model.Guest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.ArrayList;


@Repository
public class GuestDAO  {

    private Connection con;

    // Constructor
    public GuestDAO() {
        con = DBConnection.getConnection();
    }

    // ==========================================
    // 1. Add New Customer
    // ==========================================

    public boolean addGuest(Guest guest) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return false;
        }

        String sql = "INSERT INTO customers(customer_name, phone, email) VALUES (?, ?, ?)";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, guest.getCustomerName());
            ps.setString(2, guest.getPhone());
            ps.setString(3, guest.getEmail());

            int rows = ps.executeUpdate();

            ps.close();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }

    // ==========================================
    // 2. Display All Customers
    // ==========================================

    public void displayGuests() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql = "SELECT * FROM customers ORDER BY customer_id";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            System.out.println("\n========== CUSTOMER LIST ==========");

            while (rs.next()) {

                found = true;

                System.out.println("Customer ID : " + rs.getInt("customer_id"));
                System.out.println("Name        : " + rs.getString("customer_name"));
                System.out.println("Phone       : " + rs.getString("phone"));
                System.out.println("Email       : " + rs.getString("email"));
                System.out.println("-----------------------------------");
            }

            if (!found) {
                System.out.println("No customers found.");
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

    }

    // ==========================================
    // 3. Search Customer By ID
    // ==========================================

    public Guest getGuestById(int customerId) {

        con = DBConnection.getConnection();

        if (con == null) {
            return null;
        }

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, customerId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Guest guest = new Guest();

                guest.setCustomerId(rs.getInt("customer_id"));
                guest.setCustomerName(rs.getString("customer_name"));
                guest.setPhone(rs.getString("phone"));
                guest.setEmail(rs.getString("email"));

                rs.close();
                ps.close();

                return guest;
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return null;
    }

    // ==========================================
    // 4. Update Customer
    // ==========================================

    public boolean updateGuest(Guest guest) {

        con = DBConnection.getConnection();

        if (con == null) {
            return false;
        }

        String sql = "UPDATE customers SET customer_name=?, phone=?, email=? WHERE customer_id=?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, guest.getCustomerName());
            ps.setString(2, guest.getPhone());
            ps.setString(3, guest.getEmail());
            ps.setInt(4, guest.getCustomerId());

            int rows = ps.executeUpdate();

            ps.close();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }

    // ==========================================
    // 5. Delete Customer
    // ==========================================

    public boolean deleteGuest(int customerId) {

        con = DBConnection.getConnection();

        if (con == null) {
            return false;
        }

        String sql = "DELETE FROM customers WHERE customer_id=?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, customerId);

            int rows = ps.executeUpdate();

            ps.close();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }
    // ==========================================
// 6. Add Guest and Return Customer ID
// ==========================================

public int addGuestAndReturnId(Guest guest) {

    con = DBConnection.getConnection();

    if (con == null) {
        return -1;
    }

    String sql = "INSERT INTO customers(customer_name, phone, email) VALUES (?, ?, ?) RETURNING customer_id";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, guest.getCustomerName());
        ps.setString(2, guest.getPhone());
        ps.setString(3, guest.getEmail());

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            int customerId = rs.getInt("customer_id");

            rs.close();
            ps.close();

            return customerId;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return -1;
}
// ==========================================
// Dashboard - Total Customers
// ==========================================

public int getTotalCustomers() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = "SELECT COUNT(*) FROM customers";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            int total = rs.getInt(1);

            rs.close();
            ps.close();

            return total;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return 0;
}
// ==========================================
// View All Customers (Spring Boot)
// ==========================================

public List<Guest> getAllCustomers() {

    List<Guest> customers = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return customers;
    }

    String sql = """
            SELECT *
            FROM customers
            ORDER BY customer_id
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Guest guest = new Guest();

            guest.setCustomerId(rs.getInt("customer_id"));
            guest.setCustomerName(rs.getString("customer_name"));
            guest.setPhone(rs.getString("phone"));
            guest.setEmail(rs.getString("email"));

            customers.add(guest);
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return customers;
}
// ==========================================
// Get Customer By ID
// ==========================================

public Guest getCustomerById(int customerId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return null;
    }

    String sql = "SELECT * FROM customers WHERE customer_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            Guest guest = new Guest();

            guest.setCustomerId(rs.getInt("customer_id"));
            guest.setCustomerName(rs.getString("customer_name"));
            guest.setPhone(rs.getString("phone"));
            guest.setEmail(rs.getString("email"));

            rs.close();
            ps.close();

            return guest;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return null;
}
// ==========================================
// Search Customer
// ==========================================

public List<Guest> searchCustomers(String keyword) {

    List<Guest> customers = new ArrayList<>();

    con = DBConnection.getConnection();

    if(con == null){
        return customers;
    }

    String sql = """
            SELECT *
            FROM customers
            WHERE LOWER(customer_name) LIKE LOWER(?)
               OR phone LIKE ?
               OR LOWER(email) LIKE LOWER(?)
            ORDER BY customer_name
            """;

    try{

        PreparedStatement ps = con.prepareStatement(sql);

        String search = "%" + keyword + "%";

        ps.setString(1, search);
        ps.setString(2, search);
        ps.setString(3, search);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){

            Guest guest = new Guest();

            guest.setCustomerId(rs.getInt("customer_id"));
            guest.setCustomerName(rs.getString("customer_name"));
            guest.setPhone(rs.getString("phone"));
            guest.setEmail(rs.getString("email"));

            customers.add(guest);

        }

        rs.close();
        ps.close();

    }catch(SQLException e){

        System.out.println("Error : " + e.getMessage());

    }

    return customers;

}
}