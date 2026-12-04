package com.hotel.controller;

import com.hotel.App;
import com.hotel.model.DataStore;
import com.hotel.model.Payment;
import com.hotel.model.Reservation;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
/**
 * Author: Taif Abdulwahab
 */

public class PaymentController implements Initializable {

    // Payment Information
    @FXML
    private TextField reservationIdField;

    @FXML
    private TextField amountField;

    @FXML
    private TextField paymentDateField;

    // Payment Method
    @FXML
    private ComboBox<String> paymentMethodComboBox;

    // Payment Status
    @FXML
    private Label paymentStatusLabel;

    // Buttons
    @FXML
    private Button confirmPaymentButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button backButton;

    @FXML
    private Button findReservationButton;

    // Current Reservation
    private Reservation currentReservation;
@FXML
private TextArea paymentNotesField;
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Add payment methods
        paymentMethodComboBox.getItems().addAll(
                "Cash",
                "Credit Card",
                "Debit Card"
        );

        // Button actions
        findReservationButton.setOnAction(
                event -> findReservation()
        );

        clearButton.setOnAction(
                event -> clearForm()
        );

        confirmPaymentButton.setOnAction(
                event -> confirmPayment()
        );

        backButton.setOnAction(event -> {

            try {

                App.setRoot("View/Dashboard");

            } catch (IOException e) {

                showAlert(
                        "Navigation Error",
                        "Unable to open Dashboard."
                );

            }
        });

        // Initial form state
        clearForm();
    }

    // Set reservation information from Room Booking
    public void setReservation(Reservation reservation) {

        if (reservation == null) {
            return;
        }

        currentReservation = reservation;

        reservationIdField.setText(
                String.valueOf(reservation.getReservationId())
        );

        loadReservationInformation(reservation);
    }

    // Find reservation using Reservation ID
    private void findReservation() {

        String reservationText =
                reservationIdField.getText().trim();

        if (reservationText.isEmpty()) {

            showAlert(
                    "Validation Error",
                    "Please enter Reservation ID."
            );

            return;
        }

        int reservationId;

        try {

            reservationId = Integer.parseInt(reservationText);

            if (reservationId <= 0) {

                showAlert(
                        "Validation Error",
                        "Reservation ID must be greater than zero."
                );

                return;
            }

        } catch (NumberFormatException e) {

            showAlert(
                    "Validation Error",
                    "Reservation ID must be a valid number."
            );

            return;
        }

        // Search in DataStore
        Reservation foundReservation = null;

        for (Reservation reservation : DataStore.getReservations()) {

            if (reservation.getReservationId() == reservationId) {

                foundReservation = reservation;
                break;
            }
        }

        // Reservation not found
        if (foundReservation == null) {

            currentReservation = null;

            clearPaymentInformation();

            showAlert(
                    "Reservation Not Found",
                    "No reservation information is available for this ID."
            );

            return;
        }

        // Reservation found
        currentReservation = foundReservation;

        loadReservationInformation(foundReservation);

        showAlert(
                "Reservation Found",
                "Reservation information loaded successfully."
        );
    }

    // Load reservation information
    private void loadReservationInformation(Reservation reservation) {

        reservationIdField.setText(
                String.valueOf(reservation.getReservationId())
        );

        amountField.setText(
                String.format(
                        Locale.US,
                        "%.2f",
                        reservation.getTotalCost()
                )
        );

        paymentDateField.clear();

        paymentMethodComboBox.getSelectionModel().clearSelection();

        // Check payment status
        Payment existingPayment =
                getPayment(reservation.getReservationId());

        if (existingPayment != null) {

            paymentStatusLabel.setText("Paid");

            paymentStatusLabel.setStyle(
                    "-fx-text-fill: #228B22;"
                    + "-fx-font-weight: bold;"
            );

            paymentDateField.setText(
                    existingPayment.getPaymentDate().toString()
            );

            paymentMethodComboBox.setValue(
                    existingPayment.getPaymentMethod()
            );

            confirmPaymentButton.setDisable(true);

        } else {

            paymentStatusLabel.setText("Pending");

            paymentStatusLabel.setStyle(
                    "-fx-text-fill: #B58B45;"
                    + "-fx-font-weight: bold;"
            );

            confirmPaymentButton.setDisable(false);
        }
    }

    // Get existing payment
    private Payment getPayment(int reservationId) {

        for (Payment payment : DataStore.getPayments()) {

            if (payment.getReservationId() == reservationId) {

                return payment;
            }
        }

        return null;
    }

    // Confirm Payment
    private void confirmPayment() {

        if (currentReservation == null) {

            showAlert(
                    "Validation Error",
                    "Please find a reservation first."
            );

            return;
        }

        String paymentMethod =
                paymentMethodComboBox.getValue();

        if (paymentMethod == null || paymentMethod.isEmpty()) {

            showAlert(
                    "Validation Error",
                    "Please select a payment method."
            );

            return;
        }

        // Check if payment already exists
        if (getPayment(currentReservation.getReservationId()) != null) {

            paymentStatusLabel.setText("Paid");

            confirmPaymentButton.setDisable(true);

            showAlert(
                    "Payment Information",
                    "This reservation has already been paid."
            );

            return;
        }

        // Get reservation amount
        double amount = currentReservation.getTotalCost();

        if (amount <= 0) {

            showAlert(
                    "Validation Error",
                    "Invalid reservation amount."
            );

            return;
        }

        // Record actual payment date
        LocalDate paymentDate = LocalDate.now();

        // Generate payment ID
        int paymentId = DataStore.nextPaymentId();

        String paymentNotes = paymentNotesField.getText().trim();//هنا*******

Payment payment = new Payment(
        paymentId,
        currentReservation.getReservationId(),
        amount,
        paymentDate,
        paymentMethod,
        paymentNotes
);

        // Save Payment
        DataStore.addPayment(payment);

        // Update Payment Information
        paymentDateField.setText(paymentDate.toString());

        paymentStatusLabel.setText("Paid");

        paymentStatusLabel.setStyle(
                "-fx-text-fill: #228B22;"
                + "-fx-font-weight: bold;"
        );

        confirmPaymentButton.setDisable(true);

        showAlert(
                "Payment Successful",
                "Payment has been completed successfully."
        );
    }

    // Clear payment fields
    private void clearForm() {

        currentReservation = null;

        reservationIdField.clear();

        clearPaymentInformation();
        
    }

    // Clear payment information
    private void clearPaymentInformation() {

        amountField.clear();

        paymentDateField.clear();

        paymentMethodComboBox.getSelectionModel().clearSelection();

        paymentStatusLabel.setText("Pending");

        paymentStatusLabel.setStyle(
                "-fx-text-fill: #B58B45;"
                + "-fx-font-weight: bold;"
        );

        confirmPaymentButton.setDisable(false);
        paymentNotesField.clear(); //هنا************
    }

    // Display alert messages
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}