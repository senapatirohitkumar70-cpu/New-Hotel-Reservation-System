package com.hotel.controller;

import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.repository.GuestDAO;
import com.hotel.repository.PaymentDAO;
import com.hotel.repository.ReservationDAO;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class CustomerController {

    @Autowired
    private GuestDAO guestDAO;

    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private PaymentDAO paymentDAO;

    // ==========================
    // View All Customers
    // ==========================

    @GetMapping("/customers")
    public String viewCustomers(


            Model model) {

       
        List<Guest> customers = guestDAO.getAllCustomers();

        model.addAttribute("customers", customers);

        return "customers";
    }

    // ==========================
    // Customer Details
    // ==========================

    @GetMapping("/customer-details")
    public String customerDetails(

            

            @RequestParam int customerId,

            Model model) {

        

        Guest customer = guestDAO.getCustomerById(customerId);

        if (customer == null) {

            return "redirect:/customers";

        }

        List<Reservation> bookings =
                reservationDAO.getBookingsByCustomerId(customerId);

        model.addAttribute("customer", customer);

        model.addAttribute("bookings", bookings);

        model.addAttribute(
                "totalBookings",
                reservationDAO.getCustomerTotalBookings(customerId));

        model.addAttribute(
                "activeBookings",
                reservationDAO.getActiveBookings(customerId));

        model.addAttribute(
                "cancelledBookings",
                reservationDAO.getCancelledBookings(customerId));

        model.addAttribute(
                "totalSpent",
                paymentDAO.getCustomerTotalSpent(customerId));

        return "customer-details";
    }

    // ==========================
    // Search Customers
    // ==========================

    @GetMapping("/search-customers")
    public String searchCustomers(

            
            @RequestParam String keyword,

            Model model) {

        

        model.addAttribute(
                "customers",
                guestDAO.searchCustomers(keyword));

        return "customers";
    }

}