package com.hotel.controller;

import com.hotel.model.Payment;
import com.hotel.model.PaymentMethod;
import com.hotel.repository.PaymentDAO;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentController {

    @Autowired
    private PaymentDAO paymentDAO;

    // ==========================
    // Show Payment Page
    // ==========================

    @GetMapping("/payment")
    public String payment(

           

            @RequestParam(required = false) Integer bookingId,

            Model model) {

        // Session Validation
        

        if (bookingId != null) {

            double amount = paymentDAO.getBookingAmount(bookingId);

            model.addAttribute("bookingId", bookingId);
            model.addAttribute("amount", amount);

        }

        return "payment";
    }

    // ==========================
    // Save Payment
    // ==========================

    @PostMapping("/payment")
    public String savePayment(


            @RequestParam int bookingId,

            @RequestParam double amount,

            @RequestParam PaymentMethod paymentMethod

    ) {

        // Session Validation
      

        Payment payment = new Payment();

        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("Success");

        boolean success = paymentDAO.makePayment(payment);

        if (success) {

            return "redirect:/payment-success";

        }

        return "redirect:/payment?bookingId=" + bookingId;
    }

    // ==========================
    // Payment Success
    // ==========================

    @GetMapping("/payment-success")
    public String paymentSuccess(

          

    ) {

        

        return "payment-success";
    }

}