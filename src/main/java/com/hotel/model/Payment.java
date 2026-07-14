/**
 * Model class representing a Payment.
 */
package com.hotel.model;
public class Payment {

    // =====================================
    // Instance Variables
    // =====================================

    private int paymentId;
    private int bookingId;
    private double amount;
    private PaymentMethod paymentMethod;
    private String paymentStatus;

    // =====================================
    // Constructors
    // =====================================

    // Default Constructor
    public Payment() {
    }

    // Constructor without Payment ID
    public Payment(int bookingId,
               double amount,
               PaymentMethod paymentMethod,
               String paymentStatus) {

    setBookingId(bookingId);
    setAmount(amount);
    setPaymentMethod(paymentMethod);
    setPaymentStatus(paymentStatus);
}
    // Constructor with Payment ID
    public Payment(int paymentId,
               int bookingId,
               double amount,
               PaymentMethod paymentMethod,
               String paymentStatus) {

    setPaymentId(paymentId);
    setBookingId(bookingId);
    setAmount(amount);
    setPaymentMethod(paymentMethod);
    setPaymentStatus(paymentStatus);
}
    // =====================================
    // Getters
    // =====================================

    public int getPaymentId() {
        return paymentId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    // =====================================
    // Setters
    // =====================================

    public void setPaymentId(int paymentId) {

    if (paymentId <= 0) {
        throw new IllegalArgumentException("Invalid Payment ID.");
    }

    this.paymentId = paymentId;
}


    public void setBookingId(int bookingId) {

    if (bookingId <= 0) {
        throw new IllegalArgumentException("Invalid Booking ID.");
    }

    this.bookingId = bookingId;
}


   public void setAmount(double amount) {

    if (amount <= 0) {
        throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    this.amount = amount;
}

    public void setPaymentMethod(PaymentMethod paymentMethod) {

    if (paymentMethod == null) {
        throw new IllegalArgumentException("Payment method cannot be null.");
    }

    this.paymentMethod = paymentMethod;
}


    public void setPaymentStatus(String paymentStatus) {

    if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
        throw new IllegalArgumentException("Payment status cannot be empty.");
    }

    this.paymentStatus = paymentStatus;
}
    // =====================================
    // Utility Method
    // =====================================

    /**
     * Returns true if payment is successful.
     */
    public boolean isPaymentSuccessful() {

        return paymentStatus != null &&
               paymentStatus.equalsIgnoreCase("Success");

    }

    // =====================================
    // Display Object
    // =====================================

    @Override
    public String toString() {

        return "\n========== PAYMENT DETAILS ==========\n" +
                "Payment ID      : " + paymentId +
                "\nBooking ID      : " + bookingId +
                "\nAmount          : ₹" + amount +
                "\nPayment Method  : " + paymentMethod +
                "\nPayment Status  : " + paymentStatus +
                "\n=====================================";

    }

}