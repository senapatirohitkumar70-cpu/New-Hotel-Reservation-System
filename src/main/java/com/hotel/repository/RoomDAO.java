package com.hotel.repository;

import com.hotel.config.DBConnection;
import com.hotel.model.Room;
import com.hotel.model.RoomCategory;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RoomDAO {

    private Connection con;

    // Constructor
    public RoomDAO() {
        con = DBConnection.getConnection();
    }

    // =============================================
    // 1. Display All Rooms (Console)
    // =============================================

    public void displayAllRooms() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql = "SELECT * FROM rooms ORDER BY room_number";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            System.out.println("\n==============================");
            System.out.println("        ROOM DETAILS");
            System.out.println("==============================");

            while (rs.next()) {

                found = true;

                System.out.println("Room ID      : " + rs.getInt("room_id"));
                System.out.println("Room Number  : " + rs.getString("room_number"));
                System.out.println("Room Type    : " + rs.getString("room_type"));
                System.out.println("Price        : ₹" + rs.getDouble("price"));
                System.out.println("Status       : " + rs.getString("status"));
                System.out.println("------------------------------");
            }

            if (!found) {
                System.out.println("No rooms found.");
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }
    }
        // =============================================
    // 2. Get All Rooms (Spring Boot)
    // =============================================

    public List<Room> getAllRooms() {

        List<Room> rooms = new ArrayList<>();

        con = DBConnection.getConnection();

        if (con == null) {
            return rooms;
        }

        String sql = "SELECT * FROM rooms ORDER BY room_number";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Room room = new Room();

                room.setRoomId(rs.getInt("room_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setRoomType(
                        RoomCategory.valueOf(
                                rs.getString("room_type").toUpperCase()
                        )
                );
                room.setPrice(rs.getDouble("price"));
                room.setStatus(rs.getString("status"));

                rooms.add(room);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }

        return rooms;
    }

    // =============================================
    // 3. Search Room By Type
    // =============================================

    public void searchRoomByType(String roomType) {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql = "SELECT * FROM rooms WHERE LOWER(room_type)=LOWER(?)";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, roomType);

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("------------------------------");
                System.out.println("Room ID     : " + rs.getInt("room_id"));
                System.out.println("Room Number : " + rs.getString("room_number"));
                System.out.println("Type        : " + rs.getString("room_type"));
                System.out.println("Price       : ₹" + rs.getDouble("price"));
                System.out.println("Status      : " + rs.getString("status"));
            }

            if (!found) {
                System.out.println("No room found.");
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }
    }

    // =============================================
    // 4. Display Available Rooms
    // =============================================

    public void displayAvailableRooms() {

        con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql = "SELECT * FROM rooms WHERE status='Available'";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("------------------------------");
                System.out.println("Room ID      : " + rs.getInt("room_id"));
                System.out.println("Room Number  : " + rs.getString("room_number"));
                System.out.println("Room Type    : " + rs.getString("room_type"));
                System.out.println("Price        : ₹" + rs.getDouble("price"));
                System.out.println("Status       : " + rs.getString("status"));
            }

            if (!found) {
                System.out.println("No available rooms found.");
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }
    }
        // =============================================
    // 5. Get Room By ID
    // =============================================

    public Room getRoomById(int roomId) {

        con = DBConnection.getConnection();

        if (con == null) {
            return null;
        }

        String sql = "SELECT * FROM rooms WHERE room_id=?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, roomId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Room room = new Room();

                room.setRoomId(rs.getInt("room_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setRoomType(
                        RoomCategory.valueOf(
                                rs.getString("room_type").toUpperCase()
                        )
                );
                room.setPrice(rs.getDouble("price"));
                room.setStatus(rs.getString("status"));

                rs.close();
                ps.close();

                return room;
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }

        return null;
    }

    // =============================================
    // 6. Update Room Status
    // =============================================

    public boolean updateRoomStatus(int roomId, String status) {

        con = DBConnection.getConnection();

        if (con == null) {
            return false;
        }

        String sql = "UPDATE rooms SET status=? WHERE room_id=?";

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, status);
            ps.setInt(2, roomId);

            int rows = ps.executeUpdate();

            ps.close();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }

        return false;
    }    // =============================================
    // 7. Get Rooms By Type
    // =============================================

    public List<Room> getRoomsByType(String roomType) {

        List<Room> rooms = new ArrayList<>();

        con = DBConnection.getConnection();

        if (con == null) {
            return rooms;
        }

        String sql = "SELECT * FROM rooms WHERE room_type = ? ORDER BY room_number";

        try {

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, roomType);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Room room = new Room();

                room.setRoomId(rs.getInt("room_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setRoomType(
                        RoomCategory.valueOf(
                                rs.getString("room_type").toUpperCase()
                        )
                );
                room.setPrice(rs.getDouble("price"));
                room.setStatus(rs.getString("status"));

                rooms.add(room);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }

        return rooms;
    }

    // =============================================
    // 8. Get Rooms By Type and Status
    // =============================================

    public List<Room> getRoomsByTypeAndStatus(String roomType, boolean availableOnly) {

        List<Room> rooms = new ArrayList<>();

        con = DBConnection.getConnection();

        if (con == null) {
            return rooms;
        }

        String sql;

        if (roomType.equalsIgnoreCase("ALL")) {

            if (availableOnly) {
                sql = "SELECT * FROM rooms WHERE status='Available' ORDER BY room_number";
            } else {
                sql = "SELECT * FROM rooms ORDER BY room_number";
            }

        } else {

            if (availableOnly) {
                sql = "SELECT * FROM rooms WHERE room_type=? AND status='Available' ORDER BY room_number";
            } else {
                sql = "SELECT * FROM rooms WHERE room_type=? ORDER BY room_number";
            }
        }

        try {

            PreparedStatement ps = con.prepareStatement(sql);

            if (!roomType.equalsIgnoreCase("ALL")) {
                ps.setString(1, roomType);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Room room = new Room();

                room.setRoomId(rs.getInt("room_id"));
                room.setRoomNumber(rs.getString("room_number"));
                room.setRoomType(
                        RoomCategory.valueOf(
                                rs.getString("room_type").toUpperCase()
                        )
                );
                room.setPrice(rs.getDouble("price"));
                room.setStatus(rs.getString("status"));

                rooms.add(room);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
        }

        return rooms;
    }
    // =============================================
// Dashboard - Total Rooms
// =============================================

public int getTotalRooms() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = "SELECT COUNT(*) FROM rooms";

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
// =============================================
// Dashboard - Available Rooms
// =============================================

public int getAvailableRooms() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = "SELECT COUNT(*) FROM rooms WHERE status='Available'";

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
// =============================================
// Dashboard - Booked Rooms
// =============================================

public int getBookedRooms() {

    con = DBConnection.getConnection();

    if (con == null) {
        return 0;
    }

    String sql = "SELECT COUNT(*) FROM rooms WHERE status='Booked'";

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
// Add New Room
// ==========================================

public boolean addRoom(Room room) {

    con = DBConnection.getConnection();

    if (con == null) {
        return false;
    }

    String sql = """
            INSERT INTO rooms
            (room_number, room_type, price, status)
            VALUES (?,?,?,?)
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, room.getRoomNumber());
        ps.setString(2, room.getRoomType().getDisplayName());
        ps.setDouble(3, room.getPrice());
        ps.setString(4, room.getStatus());

        int rows = ps.executeUpdate();

        ps.close();

        return rows > 0;

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return false;
}
// ==========================================
// Update Room
// ==========================================

public boolean updateRoom(Room room) {

    con = DBConnection.getConnection();

    if (con == null) {
        return false;
    }

    String sql = """
            UPDATE rooms
            SET room_number=?,
                room_type=?,
                price=?,
                status=?
            WHERE room_id=?
            """;

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, room.getRoomNumber());
        ps.setString(2, room.getRoomType().getDisplayName());
        ps.setDouble(3, room.getPrice());
        ps.setString(4, room.getStatus());
        ps.setInt(5, room.getRoomId());

        int rows = ps.executeUpdate();

        ps.close();

        return rows > 0;

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return false;
}// ==========================================
// Check Room Can Be Deleted
// ==========================================

public boolean canDeleteRoom(int roomId) {

    con = DBConnection.getConnection();

    if (con == null) {
        return false;
    }

    String sql =
            "SELECT status FROM rooms WHERE room_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            String status = rs.getString("status");

            rs.close();
            ps.close();

            return "Available".equalsIgnoreCase(status);

        }

        rs.close();
        ps.close();

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return false;
}
// ==========================================
// Delete Room
// ==========================================

public boolean deleteRoom(int roomId) {

    if (!canDeleteRoom(roomId)) {
        return false;
    }

    con = DBConnection.getConnection();

    if (con == null) {
        return false;
    }

    String sql =
            "DELETE FROM rooms WHERE room_id=?";

    try {

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, roomId);

        int rows = ps.executeUpdate();

        ps.close();

        return rows > 0;

    } catch (SQLException e) {

        System.out.println("Error : " + e.getMessage());

    }

    return false;
}

}