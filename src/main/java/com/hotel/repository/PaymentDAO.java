package com.hotel.repository;

import org.springframework.stereotype.Repository;
import com.hotel.config.DBConnection;
import com.hotel.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.hotel.model.PaymentMethod;
@Repository
public class PaymentDAO {
    private Connection con;

    // ==========================================
    // Constructor
    // ==========================================

    public PaymentDAO() {
        con = DBConnection.getConnection();
    }

    // ==========================================
    // 1. Make Payment
    // ==========================================

    public boolean makePayment(Payment payment) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection is not available.");
            return false;
        }

        // Check whether payment already exists
        if (isPaymentDone(payment.getBookingId())) {
            System.out.println("Payment already completed for this booking.");
            return false;
        }

        String sql = "INSERT INTO payments (booking_id, amount, payment_method, payment_status) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, payment.getBookingId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod().toString());
            ps.setString(4, payment.getPaymentStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Payment completed successfully.");
                return true;
            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }

    // ==========================================
    // 2. Check Existing Payment
    // ==========================================

    public boolean isPaymentDone(int bookingId) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection is not available.");
            return false;
        }

        String sql = "SELECT payment_id FROM payments WHERE booking_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();

            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }
        // ==========================================
    // 3. View All Payments
    // ==========================================

    public void viewPayments() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection is not available.");
            return;
        }

        String sql =
                "SELECT p.payment_id, " +
                "p.booking_id, " +
                "c.customer_name, " +
                "r.room_number, " +
                "p.amount, " +
                "p.payment_method, " +
                "p.payment_status " +
                "FROM payments p " +
                "JOIN bookings b ON p.booking_id = b.booking_id " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "ORDER BY p.payment_id";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n========== PAYMENT DETAILS ==========\n");

            while (rs.next()) {

                found = true;

                System.out.println("--------------------------------------");
                System.out.println("Payment ID     : " + rs.getInt("payment_id"));
                System.out.println("Booking ID     : " + rs.getInt("booking_id"));
                System.out.println("Customer Name  : " + rs.getString("customer_name"));
                System.out.println("Room Number    : " + rs.getString("room_number"));
                System.out.println("Amount         : ₹" + rs.getDouble("amount"));
                System.out.println("Payment Method : " + rs.getString("payment_method"));
                System.out.println("Payment Status : " + rs.getString("payment_status"));
                System.out.println("--------------------------------------");
            }

            if (!found) {
                System.out.println("No payments found.");
            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }
    }

    // ==========================================
    // 4. Search Payment By Booking ID
    // ==========================================

    public void searchPayment(int bookingId) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection is not available.");
            return;
        }

        String sql = "SELECT * FROM payments WHERE booking_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n========== PAYMENT DETAILS ==========\n");

                    System.out.println("Payment ID     : " + rs.getInt("payment_id"));
                    System.out.println("Booking ID     : " + rs.getInt("booking_id"));
                    System.out.println("Amount         : ₹" + rs.getDouble("amount"));
                    System.out.println("Payment Method : " + rs.getString("payment_method"));
                    System.out.println("Payment Status : " + rs.getString("payment_status"));

                    System.out.println("=====================================");

                } else {

                    System.out.println("Payment not found.");

                }

            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }
    }
        // ==========================================
    // 5. Payment History
    // ==========================================

    public void paymentHistory() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection is not available.");
            return;
        }

        String sql = "SELECT * FROM payments ORDER BY payment_id";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n========== PAYMENT HISTORY ==========\n");

            while (rs.next()) {

                found = true;

                System.out.println("--------------------------------------");
                System.out.println("Payment ID     : " + rs.getInt("payment_id"));
                System.out.println("Booking ID     : " + rs.getInt("booking_id"));
                System.out.println("Amount         : ₹" + rs.getDouble("amount"));
                System.out.println("Payment Method : " + rs.getString("payment_method"));
                System.out.println("Payment Status : " + rs.getString("payment_status"));
                System.out.println("--------------------------------------");

            }

            if (!found) {
                System.out.println("No payment history found.");
            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }
    }
    // ==========================================
// 6. Get Payment Amount By Booking ID
// ==========================================

public double getBookingAmount(int bookingId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            "SELECT r.price " +
            "FROM bookings b " +
            "JOIN rooms r ON b.room_id = r.room_id " +
            "WHERE b.booking_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, bookingId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            double amount = rs.getDouble("price");

            rs.close();
            ps.close();

            return amount;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return 0;
}
// ==========================================
// Dashboard - Total Revenue
// ==========================================

public double getTotalRevenue() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            "SELECT COALESCE(SUM(amount),0) AS revenue FROM payments";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            double revenue = rs.getDouble("revenue");

            rs.close();
            ps.close();

            return revenue;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return 0;
}
// ==========================================
// Dashboard - Recent Payments
// ==========================================

public List<Payment> getRecentPayments() {

    List<Payment> payments = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return payments;
    }

    String sql = """
            SELECT *
            FROM payments
            ORDER BY payment_id DESC
            LIMIT 5
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Payment payment = new Payment();

            payment.setPaymentId(rs.getInt("payment_id"));
            payment.setBookingId(rs.getInt("booking_id"));
            payment.setAmount(rs.getDouble("amount"));

            payment.setPaymentMethod(
                    PaymentMethod.valueOf(
                            rs.getString("payment_method").toUpperCase()
                    )
            );

            payment.setPaymentStatus(
                    rs.getString("payment_status")
            );

            payments.add(payment);
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return payments;
}

// ==========================================
// Customer Total Amount Spent
// ==========================================

public double getCustomerTotalSpent(int customerId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = """
            SELECT COALESCE(SUM(p.amount),0)
            FROM payments p
            JOIN bookings b
                 ON p.booking_id = b.booking_id
            WHERE b.customer_id = ?
            AND p.payment_status='Success'
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

        ResultSet rs = ps.executeQuery();

        if(rs.next()){

            double amount = rs.getDouble(1);

            rs.close();
            ps.close();

            return amount;
        }

        rs.close();
        ps.close();

    }catch(SQLException e){

        System.out.println("Error : " + e.getMessage());

    }

    return 0;

}
// ==========================================
// Room Total Revenue
// ==========================================

public double getRoomRevenue(int roomId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = """
            SELECT COALESCE(SUM(p.amount),0)
            FROM payments p
            JOIN bookings b
                 ON p.booking_id = b.booking_id
            WHERE b.room_id = ?
            AND p.payment_status='Success'
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            double revenue = rs.getDouble(1);

            rs.close();
            ps.close();

            return revenue;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return 0;
}
// ==========================================
// Active Bookings Count
// ==========================================

public int getActiveBookingsCount() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = """
            SELECT COUNT(*)
            FROM bookings
            WHERE booking_status = 'Booked'
            """;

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
// Cancelled Bookings Count
// ==========================================

public int getCancelledBookingsCount() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = """
            SELECT COUNT(*)
            FROM bookings
            WHERE booking_status = 'Cancelled'
            """;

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
}