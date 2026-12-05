package com.hotel.model;

import java.time.LocalDate;

/**
 * Author: Taif Abdulwahab
 * Represents payment information for a hotel reservation.
 */

public class Payment {

    // Payment Information
    private int paymentId;
    private int reservationId;
    private double amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String paymentNotes;

    // Default Constructor
    // Create an empty Payment object.
    public Payment() {
    }

    // Parameterized Constructor
    // Initialize a Payment object with the provided information.
    public Payment(int paymentId, int reservationId,
                   double amount, LocalDate paymentDate,
                   String paymentMethod, String paymentNotes) {

        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.paymentNotes = paymentNotes;
    }

    // Getters and Setters
    // Getters return attribute values, while setters update them.

    // Return the Payment ID.
    public int getPaymentId() {
        return paymentId;
    }

    // Set the Payment ID.
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    // Return the Reservation ID associated with this payment.
    public int getReservationId() {
        return reservationId;
    }

    // Set the Reservation ID.
    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    // Return the payment amount.
    public double getAmount() {
        return amount;
    }

    // Set the payment amount.
    public void setAmount(double amount) {
        this.amount = amount;
    }

    // Return the payment date.
    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    // Set the payment date.
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    // Return the selected payment method.
    public String getPaymentMethod() {
        return paymentMethod;
    }

    // Set the payment method.
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    // Return additional payment notes.
    public String getPaymentNotes() {
        return paymentNotes;
    }

    // Set additional payment notes.
    public void setPaymentNotes(String paymentNotes) {
        this.paymentNotes = paymentNotes;
    }

    // Convert Payment object data into a CSV formatted string.
    public String toCsv() {
        return paymentId + ","
                + reservationId + ","
                + amount + ","
                + paymentDate + ","
                + paymentMethod + ","
                + (paymentNotes == null ? "" : paymentNotes.replace(",", ";").replace("\n", " "));
    }

    // Create a Payment object from a CSV formatted string.
    public static Payment fromCsv(String line) {

        // Split the CSV line into separate values.
        String[] p = line.split(",", -1);

        // Convert the CSV values into their corresponding data types.
        return new Payment(
                Integer.parseInt(p[0].trim()),
                Integer.parseInt(p[1].trim()),
                Double.parseDouble(p[2].trim()),
                LocalDate.parse(p[3].trim()),
                p[4].trim(),
                p.length > 5 ? p[5].trim() : ""
        );
    }

    // Return a readable string representation of the Payment object.
    @Override
    public String toString() {
        return "Payment #" + paymentId
                + " - " + amount + " SAR";
    }
}
