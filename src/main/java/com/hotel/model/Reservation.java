package com.hotel.model;
import java.sql.Date;
/**
 * Model class representing a Hotel Reservation (Booking).
 */
public class Reservation {

    // =====================================
    // Instance Variables
    // =====================================

    private int bookingId;
    private int customerId;
    private int roomId;
    private Date checkIn;
    private Date checkOut;
    private ReservationStatus bookingStatus;
    // Display Fields

private String customerName;

private String roomNumber;

private String roomType;

    // =====================================
    // Constructors
    // =====================================

    // Default Constructor
    public Reservation() {
    }

    // Constructor without Booking ID
    public Reservation(int customerId,
                   int roomId,
                   Date checkIn,
                   Date checkOut,
                   ReservationStatus bookingStatus) {

    setCustomerId(customerId);
    setRoomId(roomId);
    setCheckIn(checkIn);
    setCheckOut(checkOut);
    setBookingStatus(bookingStatus);
}

    // Constructor with Booking ID
   public Reservation(int bookingId,
                   int customerId,
                   int roomId,
                   Date checkIn,
                   Date checkOut,
                   ReservationStatus bookingStatus) {

    setBookingId(bookingId);
    setCustomerId(customerId);
    setRoomId(roomId);
    setCheckIn(checkIn);
    setCheckOut(checkOut);
    setBookingStatus(bookingStatus);
}

    // =====================================
    // Getters
    // =====================================

    public int getBookingId() {
        return bookingId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getRoomId() {
        return roomId;
    }

    public Date getCheckIn() {
        return checkIn;
    }

    public Date getCheckOut() {
        return checkOut;
    }

    public ReservationStatus getBookingStatus() {
        return bookingStatus;
    }
public String getCustomerName() {
    return customerName;
}

public String getRoomNumber() {
    return roomNumber;
}

public String getRoomType() {
    return roomType;
}
    // =====================================
    // Setters
    // =====================================

   public void setBookingId(int bookingId) {

    if (bookingId <= 0) {
        throw new IllegalArgumentException("Invalid Booking ID.");
    }

    this.bookingId = bookingId;
}
    public void setCustomerId(int customerId) {

    if (customerId <= 0) {
        throw new IllegalArgumentException("Invalid Customer ID.");
    }

    this.customerId = customerId;
}


   public void setRoomId(int roomId) {

    if (roomId <= 0) {
        throw new IllegalArgumentException("Invalid Room ID.");
    }

    this.roomId = roomId;
}

    public void setCheckIn(Date checkIn) {

    if (checkIn == null) {
        throw new IllegalArgumentException("Check-In date cannot be null.");
    }

    this.checkIn = checkIn;
}


    public void setCheckOut(Date checkOut) {

    if (checkOut == null) {
        throw new IllegalArgumentException("Check-Out date cannot be null.");
    }

    this.checkOut = checkOut;
}


    public void setBookingStatus(ReservationStatus bookingStatus) {

    if (bookingStatus == null) {
        throw new IllegalArgumentException("Booking status cannot be null.");
    }

    this.bookingStatus = bookingStatus;
}
public void setCustomerName(String customerName) {
    this.customerName = customerName;
}

public void setRoomNumber(String roomNumber) {
    this.roomNumber = roomNumber;
}

public void setRoomType(String roomType) {
    this.roomType = roomType;
}
    // =====================================
    // Utility Method
    // =====================================

    /**
     * Returns true if Check-Out date is after or equal to Check-In date.
     */
    public boolean isValidReservation() {

        return checkIn != null &&
               checkOut != null &&
               !checkOut.before(checkIn);

    }

    // =====================================
    // Display Object
    // =====================================

    @Override
    public String toString() {

        return "\n========== RESERVATION DETAILS ==========\n" +
                "Booking ID     : " + bookingId +
                "\nCustomer ID    : " + customerId +
                "\nRoom ID        : " + roomId +
                "\nCheck-In Date  : " + checkIn +
                "\nCheck-Out Date : " + checkOut +
                "\nBooking Status : " + bookingStatus +
                "\n=========================================";

    }

}
