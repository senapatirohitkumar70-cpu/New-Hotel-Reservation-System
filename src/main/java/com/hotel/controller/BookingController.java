package com.hotel.controller;
import jakarta.servlet.http.HttpSession;
import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.model.ReservationStatus;
import java.sql.Date;
import com.hotel.model.Room;
import com.hotel.repository.GuestDAO;
import com.hotel.repository.ReservationDAO;
import com.hotel.repository.RoomDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import java.util.List;
@Controller
public class BookingController {

    @Autowired
    private RoomDAO roomDAO;

    @Autowired
    private GuestDAO guestDAO;

    @Autowired
    private ReservationDAO reservationDAO;

    // ==========================
    // Show Booking Page
    // ==========================
@GetMapping("/booking")
public String booking(

       

        @RequestParam int roomId,

        Model model) {

    
    Room room = roomDAO.getRoomById(roomId);

    model.addAttribute("room", room);

    return "booking";
}

    // ==========================
    // Save Booking (Next Step)
    // ==========================

   @PostMapping("/booking")
public String saveBooking(

       

        @RequestParam int roomId,
        @RequestParam String customerName,
        @RequestParam String phone,
        @RequestParam String email,
        @RequestParam String checkIn,
        @RequestParam String checkOut
){

    // ==========================
// Booking Validation
// ==========================

// Customer Name

if (customerName == null || customerName.trim().isEmpty()) {
    return "redirect:/booking?roomId=" + roomId + "&error=Customer name is required";
}

if (customerName.trim().length() < 3) {
    return "redirect:/booking?roomId=" + roomId + "&error=Customer name must contain at least 3 characters";
}

// Phone Number
if (phone == null || !phone.matches("\\d{10}")) {
    return "redirect:/booking?roomId=" + roomId + "&error=Invalid phone number";
}

// Email
if (email == null ||
        !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

    return "redirect:/booking?roomId=" + roomId + "&error=Invalid email address";
}

// Dates
LocalDate today = LocalDate.now();

LocalDate checkInDate = LocalDate.parse(checkIn);
LocalDate checkOutDate = LocalDate.parse(checkOut);

if (checkInDate.isBefore(today)) {

    return "redirect:/booking?roomId=" + roomId + "&error=Check-in date cannot be before today";
}

if (!checkOutDate.isAfter(checkInDate)) {

    return "redirect:/booking?roomId=" + roomId + "&error=Check-out date must be after check-in date";
}
// ==========================
// Create Guest Object
// ==========================

Guest guest = new Guest();

guest.setCustomerName(customerName);
guest.setPhone(phone);
guest.setEmail(email);
// ==========================
// Save Customer
// ==========================

int customerId = guestDAO.addGuestAndReturnId(guest);

if (customerId == -1) {

    return "redirect:/booking?roomId=" + roomId +
            "&error=Unable to save customer.";

}
// ==========================
// Create Reservation
// ==========================

Reservation reservation = new Reservation();

reservation.setCustomerId(customerId);

reservation.setRoomId(roomId);

reservation.setCheckIn(Date.valueOf(checkInDate));

reservation.setCheckOut(Date.valueOf(checkOutDate));

reservation.setBookingStatus(ReservationStatus.BOOKED);
// ==========================
// Save Reservation
// ==========================

int bookingId = reservationDAO.bookRoom(reservation);

if (bookingId == -1) {

    return "redirect:/booking?roomId=" + roomId +
            "&error=Booking failed.";

}
// ==========================
// Redirect To Payment
// ==========================

return "redirect:/payment?bookingId=" + bookingId;
}
@GetMapping("/booking-success")
public String bookingSuccess(

        ) {

    
    return "booking-success";
}
// ==========================
// View All Bookings
// ==========================

@GetMapping("/bookings")
public String viewBookings(

        

        Model model) {

    

    List<Reservation> bookings =
            reservationDAO.getAllBookings();

    model.addAttribute("bookings", bookings);

    return "bookings";
}
// ==========================
// Booking Details
// ==========================

@GetMapping("/booking-details")
public String bookingDetails(

        

        @RequestParam int bookingId,

        Model model) {

    

    Reservation reservation =
            reservationDAO.getBookingById(bookingId);

    if (reservation == null) {

        return "redirect:/bookings";

    }

    model.addAttribute("booking", reservation);

    return "booking-details";
}
// ==========================
// Cancel Booking
// ==========================

@GetMapping("/cancel-booking")
public String cancelBooking(

        

        @RequestParam int bookingId) {

   

    reservationDAO.cancelBooking(bookingId);

    return "redirect:/bookings";
}
// ==========================
// Search Booking
// ==========================

@GetMapping("/search-booking")
public String searchBooking(

       

        @RequestParam int bookingId,

        Model model) {

   

    Reservation booking =
            reservationDAO.findBookingById(bookingId);

    model.addAttribute(
            "bookings",
            booking == null
                    ? java.util.Collections.emptyList()
                    : java.util.List.of(booking));

    return "bookings";

}
}