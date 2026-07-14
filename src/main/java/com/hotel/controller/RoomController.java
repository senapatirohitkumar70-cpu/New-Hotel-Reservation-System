package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.model.RoomCategory;
import com.hotel.repository.PaymentDAO;
import com.hotel.repository.ReservationDAO;
import com.hotel.repository.RoomDAO;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RoomController {

    @Autowired
    private RoomDAO roomDAO;

    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private PaymentDAO paymentDAO;

    // ==========================
    // View Rooms
    // ==========================

    @GetMapping("/rooms")
    public String rooms(

            HttpSession session,

            @RequestParam(defaultValue = "ALL") String type,

            @RequestParam(defaultValue = "false") boolean available,

            Model model) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "rooms",
                roomDAO.getRoomsByTypeAndStatus(type, available));

        model.addAttribute("selectedType", type);
        model.addAttribute("available", available);

        return "rooms";
    }

    // ==========================
    // Show Add Room Page
    // ==========================

    @GetMapping("/add-room")
    public String showAddRoomPage(HttpSession session) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        return "add-room";
    }

    // ==========================
    // Save New Room
    // ==========================

    @PostMapping("/add-room")
    public String saveRoom(

            HttpSession session,

            @RequestParam String roomNumber,

            @RequestParam String roomType,

            @RequestParam double price,

            @RequestParam String status

    ) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        Room room = new Room();

        room.setRoomNumber(roomNumber);
        room.setRoomType(RoomCategory.valueOf(roomType.toUpperCase()));
        room.setPrice(price);
        room.setStatus(status);

        boolean saved = roomDAO.addRoom(room);

        if (!saved) {
            return "redirect:/add-room?error=Unable to save room";
        }

        return "redirect:/rooms?success=Room added successfully";
    }
        // ==========================
    // Show Edit Room Page
    // ==========================

    @GetMapping("/edit-room")
    public String showEditRoomPage(

            HttpSession session,

            @RequestParam int roomId,

            Model model

    ) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        Room room = roomDAO.getRoomById(roomId);

        if (room == null) {
            return "redirect:/rooms?error=Room not found";
        }

        model.addAttribute("room", room);

        return "edit-room";
    }

    // ==========================
    // Update Room
    // ==========================

    @PostMapping("/edit-room")
    public String updateRoom(

            HttpSession session,

            @RequestParam int roomId,

            @RequestParam String roomNumber,

            @RequestParam String roomType,

            @RequestParam double price,

            @RequestParam String status

    ) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        Room room = new Room();

        room.setRoomId(roomId);
        room.setRoomNumber(roomNumber);
        room.setRoomType(RoomCategory.valueOf(roomType.toUpperCase()));
        room.setPrice(price);
        room.setStatus(status);

        boolean updated = roomDAO.updateRoom(room);

        if (!updated) {
            return "redirect:/edit-room?roomId=" + roomId
                    + "&error=Unable to update room";
        }

        return "redirect:/rooms?success=Room updated successfully";
    }    // ==========================
    // Delete Room
    // ==========================

    @GetMapping("/delete-room")
    public String deleteRoom(

            HttpSession session,

            @RequestParam int roomId

    ) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        boolean deleted = roomDAO.deleteRoom(roomId);

        if (!deleted) {
            return "redirect:/rooms?error=Room cannot be deleted because it is currently booked.";
        }

        return "redirect:/rooms?success=Room deleted successfully.";
    }

    // ==========================
    // Room Details
    // ==========================

    @GetMapping("/room-details")
    public String roomDetails(

            HttpSession session,

            @RequestParam int roomId,

            Model model

    ) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/login";
        }

        Room room = roomDAO.getRoomById(roomId);

        if (room == null) {
            return "redirect:/rooms?error=Room not found.";
        }

        model.addAttribute("room", room);

        model.addAttribute(
                "totalBookings",
                reservationDAO.getRoomBookingCount(roomId));

        model.addAttribute(
                "currentCustomer",
                reservationDAO.getCurrentCustomer(roomId));

        model.addAttribute(
                "roomRevenue",
                paymentDAO.getRoomRevenue(roomId));

        model.addAttribute(
                "lastBookingDate",
                reservationDAO.getLastBookingDate(roomId));

        return "room-details";
    }

    

}
