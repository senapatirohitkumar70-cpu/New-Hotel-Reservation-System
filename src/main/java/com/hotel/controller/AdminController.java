package com.hotel.controller;
import org.springframework.web.bind.annotation.RequestParam;
import com.hotel.repository.GuestDAO;
import com.hotel.repository.PaymentDAO;
import com.hotel.repository.ReservationDAO;
import com.hotel.repository.RoomDAO;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.hotel.model.Reservation;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    private RoomDAO roomDAO;

    @Autowired
    private GuestDAO guestDAO;

    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private PaymentDAO paymentDAO;

    // ==========================
    // Admin Dashboard
    // ==========================

   @GetMapping("/admin")
public String adminDashboard(

        Model model
){

        

        model.addAttribute("totalRooms", roomDAO.getTotalRooms());

        model.addAttribute("availableRooms", roomDAO.getAvailableRooms());

        model.addAttribute("bookedRooms", roomDAO.getBookedRooms());

        model.addAttribute("totalCustomers", guestDAO.getTotalCustomers());

        model.addAttribute("totalBookings", reservationDAO.getTotalBookings());

        model.addAttribute("totalRevenue", paymentDAO.getTotalRevenue());

        model.addAttribute(
                "recentBookings",
                reservationDAO.getRecentBookings());

        model.addAttribute(
                "recentPayments",
                paymentDAO.getRecentPayments());

        return "admin";
    }
    // ==========================
// Reports Dashboard
// ==========================

@GetMapping("/reports")
public String reports() {

    return "reports";

}
// ==========================
// Booking Report
// ==========================

@GetMapping("/booking-report")
public String bookingReport(

        @RequestParam(required = false, defaultValue = "") String keyword,

        @RequestParam(required = false, defaultValue = "") String status,

        Model model

) {

    model.addAttribute(
            "bookings",
            reservationDAO.searchBookings(keyword, status));

    model.addAttribute(
            "totalBookings",
            reservationDAO.getTotalBookings());

    model.addAttribute(
            "activeBookings",
            reservationDAO.getActiveBookingsCount());

    model.addAttribute(
            "cancelledBookings",
            reservationDAO.getCancelledBookingsCount());

    model.addAttribute("keyword", keyword);

    model.addAttribute("status", status);

    return "booking-report";

}
// ==========================
// Export Booking Report (CSV)
// ==========================

@GetMapping("/booking-report/export")
public ResponseEntity<byte[]> exportBookingReport() {

    StringBuilder csv = new StringBuilder();

    csv.append("Booking ID,Customer,Room,Check In,Check Out,Status\n");

    for (Reservation booking : reservationDAO.getAllBookings()) {

        csv.append(booking.getBookingId()).append(",");

        csv.append(booking.getCustomerName()).append(",");

        csv.append(booking.getRoomNumber()).append(",");

        csv.append(booking.getCheckIn()).append(",");

        csv.append(booking.getCheckOut()).append(",");

        csv.append(booking.getBookingStatus()).append("\n");

    }

    return ResponseEntity.ok()

            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=booking-report.csv")

            .contentType(MediaType.TEXT_PLAIN)

            .body(csv.toString().getBytes(StandardCharsets.UTF_8));

}

}