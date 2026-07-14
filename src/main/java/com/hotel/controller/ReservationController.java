package com.hotel.controller;

import com.hotel.model.Reservation;
import com.hotel.model.ReservationStatus;
import com.hotel.repository.ReservationDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.Date;

@Controller
public class ReservationController {

    @Autowired
    private ReservationDAO reservationDAO;

    // ==========================
    // Save Reservation
    // ==========================

    @PostMapping("/book-room")
    public String bookRoom(

            @RequestParam int customerId,
            @RequestParam int roomId,
            @RequestParam String checkIn,
            @RequestParam String checkOut

    ) {

        Reservation reservation = new Reservation();

        reservation.setCustomerId(customerId);
        reservation.setRoomId(roomId);
        reservation.setCheckIn(Date.valueOf(checkIn));
        reservation.setCheckOut(Date.valueOf(checkOut));
        reservation.setBookingStatus(ReservationStatus.BOOKED);

        int bookingId = reservationDAO.bookRoom(reservation);

        if (bookingId > 0) {

            return "redirect:/payment?bookingId=" + bookingId;

        }

        return "redirect:/rooms?bookingFailed=true";
    }

}