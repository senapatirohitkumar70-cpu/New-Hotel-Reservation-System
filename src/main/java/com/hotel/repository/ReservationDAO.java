package com.hotel.repository;
import java.sql.Date;
import com.hotel.model.ReservationStatus;
import com.hotel.config.DBConnection;
import com.hotel.model.Reservation;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

@Repository
public class ReservationDAO {

    private Connection con;

    // ===========================================
    // Constructor
    // ===========================================

    public ReservationDAO() {
        con = DBConnection.getConnection();
    }

    // ===========================================
    // 1. Book Room
    // ===========================================

    public int bookRoom(Reservation reservation) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return -1;
        }

        try {

            // Check Room Availability
            String checkRoom =
                    "SELECT status FROM rooms WHERE room_id=?";

            PreparedStatement ps1 = con.prepareStatement(checkRoom);
            ps1.setInt(1, reservation.getRoomId());

            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {

                System.out.println("Room not found.");

                rs.close();
                ps1.close();

                return -1;
            }

            if (!rs.getString("status").equalsIgnoreCase("Available")) {

                System.out.println("Room is not available.");

                rs.close();
                ps1.close();

                return -1;
            }

            rs.close();
            ps1.close();

            // =====================================
            // Insert Booking and Return Booking ID
            // =====================================

            String bookingSQL =
                    "INSERT INTO bookings(customer_id, room_id, check_in, check_out, booking_status) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING booking_id";

            PreparedStatement ps2 =
                    con.prepareStatement(bookingSQL);

            ps2.setInt(1, reservation.getCustomerId());
            ps2.setInt(2, reservation.getRoomId());
            ps2.setDate(3, reservation.getCheckIn());
            ps2.setDate(4, reservation.getCheckOut());
            ps2.setString(5,
                    reservation.getBookingStatus().toString());

            ResultSet bookingResult = ps2.executeQuery();

            if (bookingResult.next()) {

                int bookingId =
                        bookingResult.getInt("booking_id");

                bookingResult.close();
                ps2.close();

                // Update Room Status
                String updateRoom =
                        "UPDATE rooms SET status='Booked' WHERE room_id=?";

                PreparedStatement ps3 =
                        con.prepareStatement(updateRoom);

                ps3.setInt(1, reservation.getRoomId());

                ps3.executeUpdate();

                ps3.close();

                System.out.println("Room booked successfully.");

                return bookingId;
            }

            bookingResult.close();
            ps2.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return -1;
    }
        // ===========================================
    // 2. Cancel Booking
    // ===========================================

    public boolean cancelBooking(int bookingId) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return false;
        }

        try {

            // Find Room ID
            String findRoom =
                    "SELECT room_id FROM bookings WHERE booking_id=?";

            PreparedStatement ps1 = con.prepareStatement(findRoom);
            ps1.setInt(1, bookingId);

            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {

                System.out.println("Booking not found.");

                rs.close();
                ps1.close();

                return false;
            }

            int roomId = rs.getInt("room_id");

            rs.close();
            ps1.close();

            // Cancel Booking
            String cancelBooking =
                    "UPDATE bookings SET booking_status='Cancelled' WHERE booking_id=?";

            PreparedStatement ps2 =
                    con.prepareStatement(cancelBooking);

            ps2.setInt(1, bookingId);

            int rows = ps2.executeUpdate();

            ps2.close();

            if (rows > 0) {

                // Make Room Available Again
                String updateRoom =
                        "UPDATE rooms SET status='Available' WHERE room_id=?";

                PreparedStatement ps3 =
                        con.prepareStatement(updateRoom);

                ps3.setInt(1, roomId);

                ps3.executeUpdate();

                ps3.close();

                System.out.println("Booking cancelled successfully.");

                return true;
            }

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }

        return false;
    }
        // ===========================================
    // 3. View All Bookings
    // ===========================================

    public void viewBookings() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql =
                "SELECT b.booking_id, " +
                "c.customer_name, " +
                "r.room_number, " +
                "r.room_type, " +
                "b.check_in, " +
                "b.check_out, " +
                "b.booking_status " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "ORDER BY b.booking_id";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            System.out.println("\n========== ALL BOOKINGS ==========\n");

            while (rs.next()) {

                found = true;

                System.out.println("--------------------------------------");
                System.out.println("Booking ID     : " + rs.getInt("booking_id"));
                System.out.println("Customer Name  : " + rs.getString("customer_name"));
                System.out.println("Room Number    : " + rs.getString("room_number"));
                System.out.println("Room Type      : " + rs.getString("room_type"));
                System.out.println("Check In       : " + rs.getDate("check_in"));
                System.out.println("Check Out      : " + rs.getDate("check_out"));
                System.out.println("Status         : " + rs.getString("booking_status"));
                System.out.println("--------------------------------------");
            }

            if (!found) {
                System.out.println("No bookings found.");
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }
    }
        // ===========================================
    // 4. Search Booking By ID
    // ===========================================

    public void searchBooking(int bookingId) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql =
                "SELECT b.booking_id, " +
                "c.customer_name, " +
                "r.room_number, " +
                "r.room_type, " +
                "b.check_in, " +
                "b.check_out, " +
                "b.booking_status " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.customer_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE b.booking_id=?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, bookingId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                System.out.println("\n========== BOOKING DETAILS ==========\n");

                System.out.println("Booking ID     : " + rs.getInt("booking_id"));
                System.out.println("Customer Name  : " + rs.getString("customer_name"));
                System.out.println("Room Number    : " + rs.getString("room_number"));
                System.out.println("Room Type      : " + rs.getString("room_type"));
                System.out.println("Check In Date  : " + rs.getDate("check_in"));
                System.out.println("Check Out Date : " + rs.getDate("check_out"));
                System.out.println("Booking Status : " + rs.getString("booking_status"));

                System.out.println("=====================================");

            } else {

                System.out.println("Booking not found.");

            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            System.out.println("Error : " + e.getMessage());

        }
    }
   public List<Reservation> getAllBookings() {

    List<Reservation> bookings = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return bookings;
    }

    String sql = """
        SELECT
            b.booking_id,
            b.customer_id,
            c.customer_name,
            b.room_id,
            r.room_number,
            r.room_type,
            b.check_in,
            b.check_out,
            b.booking_status
        FROM bookings b
        JOIN customers c
            ON b.customer_id = c.customer_id
        JOIN rooms r
            ON b.room_id = r.room_id
        ORDER BY b.booking_id
        """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Reservation reservation = new Reservation();

            reservation.setBookingId(rs.getInt("booking_id"));
            reservation.setCustomerId(rs.getInt("customer_id"));
            reservation.setRoomId(rs.getInt("room_id"));
            reservation.setCustomerName(
        rs.getString("customer_name"));

reservation.setRoomNumber(
        rs.getString("room_number"));

reservation.setRoomType(
        rs.getString("room_type"));
            reservation.setCheckIn(rs.getDate("check_in"));
            reservation.setCheckOut(rs.getDate("check_out"));

            reservation.setBookingStatus(
                    ReservationStatus.valueOf(
                            rs.getString("booking_status").toUpperCase()
                    )
            );

            bookings.add(reservation);
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return bookings;
}
// ===========================================
// Get Booking By ID
// ===========================================

public Reservation getBookingById(int bookingId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return null;
    }

    String sql = """
        SELECT
            b.booking_id,
            b.customer_id,
            c.customer_name,
            b.room_id,
            r.room_number,
            r.room_type,
            b.check_in,
            b.check_out,
            b.booking_status
        FROM bookings b
        JOIN customers c
            ON b.customer_id = c.customer_id
        JOIN rooms r
            ON b.room_id = r.room_id
        WHERE b.booking_id = ?
        """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, bookingId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            Reservation reservation = new Reservation();

            reservation.setBookingId(rs.getInt("booking_id"));
            reservation.setCustomerId(rs.getInt("customer_id"));
            reservation.setCustomerName(rs.getString("customer_name"));
            reservation.setRoomId(rs.getInt("room_id"));
            reservation.setRoomNumber(rs.getString("room_number"));
            reservation.setRoomType(rs.getString("room_type"));
            reservation.setCheckIn(rs.getDate("check_in"));
            reservation.setCheckOut(rs.getDate("check_out"));
            reservation.setBookingStatus(
                    ReservationStatus.valueOf(
                            rs.getString("booking_status").toUpperCase()
                    )
            );

            rs.close();
            ps.close();

            return reservation;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return null;
}
// ===========================================
// Search Booking For Spring Boot
// ===========================================

public Reservation findBookingById(int bookingId) {

    return getBookingById(bookingId);

}
// ===========================================
// Dashboard - Total Bookings
// ===========================================

public int getTotalBookings() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = "SELECT COUNT(*) FROM bookings";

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
// ===========================================
// Dashboard - Recent Bookings
// ===========================================

public List<Reservation> getRecentBookings() {

    List<Reservation> bookings = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return bookings;
    }

    String sql = """
            SELECT
                b.booking_id,
                c.customer_name,
                r.room_number,
                b.check_in,
                b.booking_status
            FROM bookings b
            JOIN customers c
                ON b.customer_id = c.customer_id
            JOIN rooms r
                ON b.room_id = r.room_id
            ORDER BY b.booking_id DESC
            LIMIT 5
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Reservation reservation = new Reservation();

            reservation.setBookingId(rs.getInt("booking_id"));
            reservation.setCustomerName(rs.getString("customer_name"));
            reservation.setRoomNumber(rs.getString("room_number"));
            reservation.setCheckIn(rs.getDate("check_in"));

            reservation.setBookingStatus(
                    ReservationStatus.valueOf(
                            rs.getString("booking_status").toUpperCase()
                    )
            );

            bookings.add(reservation);
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return bookings;
}
// ==========================================
// Customer Booking History
// ==========================================

public List<Reservation> getBookingsByCustomerId(int customerId) {

    List<Reservation> bookings = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return bookings;
    }

    String sql = """
        SELECT
            b.booking_id,
            r.room_number,
            r.room_type,
            b.check_in,
            b.check_out,
            b.booking_status
        FROM bookings b
        JOIN rooms r
            ON b.room_id = r.room_id
        WHERE b.customer_id = ?
        ORDER BY b.booking_id DESC
        """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Reservation reservation = new Reservation();

            reservation.setBookingId(rs.getInt("booking_id"));
            reservation.setRoomNumber(rs.getString("room_number"));
            reservation.setRoomType(rs.getString("room_type"));
            reservation.setCheckIn(rs.getDate("check_in"));
            reservation.setCheckOut(rs.getDate("check_out"));

            reservation.setBookingStatus(
                    ReservationStatus.valueOf(
                            rs.getString("booking_status").toUpperCase()
                    )
            );

            bookings.add(reservation);
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return bookings;
}
// ==========================================
// Customer Total Bookings
// ==========================================

public int getCustomerTotalBookings(int customerId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            "SELECT COUNT(*) FROM bookings WHERE customer_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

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
// Customer Cancelled Bookings
// ==========================================

public int getCancelledBookings(int customerId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            """
            SELECT COUNT(*)
            FROM bookings
            WHERE customer_id=?
            AND booking_status='Cancelled'
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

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
// Customer Active Bookings
// ==========================================

public int getActiveBookings(int customerId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            """
            SELECT COUNT(*)
            FROM bookings
            WHERE customer_id=?
            AND booking_status='Booked'
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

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
// Room Total Bookings
// ==========================================

public int getRoomBookingCount(int roomId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql =
            "SELECT COUNT(*) FROM bookings WHERE room_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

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
// Current Customer In Room
// ==========================================

public String getCurrentCustomer(int roomId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return "-";
    }

    String sql = """
            SELECT c.customer_name
            FROM bookings b
            JOIN customers c
                 ON b.customer_id=c.customer_id
            WHERE b.room_id=?
            AND b.booking_status='Booked'
            ORDER BY b.booking_id DESC
            LIMIT 1
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

        ResultSet rs = ps.executeQuery();

        if(rs.next()){

            String name = rs.getString(1);

            rs.close();
            ps.close();

            return name;
        }

        rs.close();
        ps.close();

    }catch(SQLException e){

        System.out.println(e.getMessage());

    }

    return "-";
}
// ==========================================
// Last Booking Date
// ==========================================

public Date getLastBookingDate(int roomId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return null;
    }

    String sql = """
            SELECT MAX(check_in)
            FROM bookings
            WHERE room_id=?
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            Date date = rs.getDate(1);

            rs.close();
            ps.close();

            return date;
        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println(e.getMessage());

    }

    return null;
}
// ==========================================
// Search Bookings
// ==========================================

public List<Reservation> searchBookings(

        String keyword,

        String status

) {

    List<Reservation> bookings = new ArrayList<>();

    con = DBConnection.getConnection();

    if (con == null) {
        return bookings;
    }

    String sql = """
            SELECT
                b.booking_id,
                b.customer_id,
                c.customer_name,
                b.room_id,
                r.room_number,
                r.room_type,
                b.check_in,
                b.check_out,
                b.booking_status
            FROM bookings b
            JOIN customers c
                 ON b.customer_id = c.customer_id
            JOIN rooms r
                 ON b.room_id = r.room_id
            WHERE
                (
                    CAST(b.booking_id AS TEXT) ILIKE ?
                    OR c.customer_name ILIKE ?
                    OR r.room_number ILIKE ?
                )
                AND
                (
                    ? = ''
                    OR b.booking_status = ?
                )
            ORDER BY b.booking_id DESC
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        String search = "%" + keyword + "%";

        ps.setString(1, search);
        ps.setString(2, search);
        ps.setString(3, search);

        ps.setString(4, status);
        ps.setString(5, status);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Reservation reservation = new Reservation();

            reservation.setBookingId(
                    rs.getInt("booking_id"));

            reservation.setCustomerId(
                    rs.getInt("customer_id"));

            reservation.setCustomerName(
                    rs.getString("customer_name"));

            reservation.setRoomId(
                    rs.getInt("room_id"));

            reservation.setRoomNumber(
                    rs.getString("room_number"));

            reservation.setRoomType(
                    rs.getString("room_type"));

            reservation.setCheckIn(
                    rs.getDate("check_in"));

            reservation.setCheckOut(
                    rs.getDate("check_out"));

            reservation.setBookingStatus(
                    ReservationStatus.valueOf(
                            rs.getString("booking_status").toUpperCase()
                    )
            );

            bookings.add(reservation);

        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return bookings;

}
// ==========================================
// Active Bookings Count
// ==========================================
public int getActiveBookingsCount() {

    con = DBConnection.getConnection();

    if (con == null) return 0;

    String sql = "SELECT COUNT(*) FROM bookings WHERE booking_status='Booked'";

    try (PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }

    return 0;
}

// ==========================================
// Cancelled Bookings Count
// ==========================================
public int getCancelledBookingsCount() {

    con = DBConnection.getConnection();

    if (con == null) return 0;

    String sql = "SELECT COUNT(*) FROM bookings WHERE booking_status='Cancelled'";

    try (PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }

    return 0;
}
}