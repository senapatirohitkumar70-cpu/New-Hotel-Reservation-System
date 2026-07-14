package com.hotel.controller;

import com.hotel.model.Admin;
import com.hotel.repository.AdminDAO;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private AdminDAO adminDAO;

    // ==========================
    // Show Login Page
    // ==========================

    @GetMapping("/login")
    public String loginPage() {

        return "login";

    }

    // ==========================
    // Login
    // ==========================

    @PostMapping("/login")
    public String login(

            @RequestParam String username,

            @RequestParam String password,

            HttpSession session

    ) {

        Admin admin = adminDAO.login(username, password);

        if (admin == null) {

            return "redirect:/login?error=true";

        }

        session.setAttribute("loggedInAdmin", admin);

        return "redirect:/admin";

    }
    // ==========================
// Logout
// ==========================

@GetMapping("/logout")
public String logout(

        HttpSession session

) {

    session.invalidate();

    return "redirect:/login";

}

}