/**
 * Model class representing a Hotel Customer (Guest).
 */
package com.hotel.model;
public class Guest {

    // =====================================
    // Instance Variables
    // =====================================

    private int customerId;
    private String customerName;
    private String phone;
    private String email;

    // =====================================
    // Constructors
    // =====================================

    // Default Constructor
    public Guest() {
    }

    // Constructor without Customer ID
    public Guest(String customerName,
                 String phone,
                 String email) {

        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
    }

    // Constructor with Customer ID
    public Guest(int customerId,
                 String customerName,
                 String phone,
                 String email) {

        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
    }

    // =====================================
    // Getters
    // =====================================

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    // =====================================
    // Setters
    // =====================================

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setCustomerName(String customerName) {

    if (customerName == null || customerName.trim().isEmpty()) {
        throw new IllegalArgumentException("Customer name cannot be empty.");
    }

    this.customerName = customerName;
}
    public void setPhone(String phone) {

    if (phone == null || !phone.matches("\\d{10}")) {
        throw new IllegalArgumentException("Phone number must contain exactly 10 digits.");
    }

    this.phone = phone;
}

    public void setEmail(String email) {

    if (email == null || !email.contains("@")) {
        throw new IllegalArgumentException("Invalid email address.");
    }

    this.email = email;
}

    // =====================================
    // Display Object
    // =====================================

    @Override
    public String toString() {

        return "\n========== CUSTOMER DETAILS ==========\n" +
                "Customer ID   : " + customerId +
                "\nCustomer Name : " + customerName +
                "\nPhone Number  : " + phone +
                "\nEmail Address : " + email +
                "\n======================================";
    }

}