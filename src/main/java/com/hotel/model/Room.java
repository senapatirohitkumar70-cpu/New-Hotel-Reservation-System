/**
 * Model class representing a Hotel Room.
 */
package com.hotel.model;
import java.math.BigDecimal;
public class Room {

    // ==========================
    // Instance Variables
    // ==========================

    private int roomId;
    private String roomNumber;
    private RoomCategory roomType;
    private double price;
    private String status;

    // ==========================
    // Constructors
    // ==========================

    // Default Constructor
    public Room() {
    }

    // Constructor without Room ID
    public Room(String roomNumber,
                RoomCategory roomType,
                double price,
                String status) {

        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
    }

    // Constructor with Room ID
    public Room(int roomId,
                String roomNumber,
                RoomCategory roomType,
                double price,
                String status) {

        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
    }

    // ==========================
    // Getters
    // ==========================

    public int getRoomId() {
        return roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getRoomType() {
        return roomType;
    }

    public double getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    // ==========================
    // Setters
    // ==========================

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

   public void setRoomNumber(String roomNumber) {

    if (roomNumber == null || roomNumber.trim().isEmpty()) {
        throw new IllegalArgumentException("Room number cannot be empty.");
    }

    this.roomNumber = roomNumber;
}

    public void setRoomType(RoomCategory roomType) {

    if (roomType == null) {
        throw new IllegalArgumentException("Room type cannot be null.");
    }

    this.roomType = roomType;
}

    public void setPrice(double price) {

    if (price < 0) {
        throw new IllegalArgumentException("Price cannot be negative.");
    }

    this.price = price;
}

   public void setStatus(String status) {

    if (status == null || status.trim().isEmpty()) {
        throw new IllegalArgumentException("Status cannot be empty.");
    }

    this.status = status;
}
    // ==========================
    // Display Object
    // ==========================

    @Override
    public String toString() {

        return "\n========== ROOM DETAILS ==========\n" +
                "Room ID      : " + roomId +
                "\nRoom Number  : " + roomNumber +
                "\nRoom Type    : " + roomType +
                "\nPrice        : ₹" + price +
                "\nStatus       : " + status +
                "\n==================================";
    }

}