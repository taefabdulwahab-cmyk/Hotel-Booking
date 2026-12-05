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
 * Controls the payment screen and handles payment operations.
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

    // Store the currently selected reservation.
    private Reservation currentReservation;

    // Payment Notes
    @FXML
    private TextArea paymentNotesField;

    // Initialize the payment screen and set up its controls.
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Add available payment methods to the ComboBox.
        paymentMethodComboBox.getItems().addAll(
                "Cash",
                "Credit Card",
                "Debit Card"
        );

        // Set actions for the payment buttons.
        findReservationButton.setOnAction(
                event -> findReservation()
        );

        clearButton.setOnAction(
                event -> clearForm()
        );

        confirmPaymentButton.setOnAction(
                event -> confirmPayment()
        );

        // Return to the Dashboard screen.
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

        // Reset the form when the screen opens.
        clearForm();
    }

    // Receive reservation information from the Room Booking screen.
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

    // Find a reservation using its ID.
    private void findReservation() {

        String reservationText =
                reservationIdField.getText().trim();

        // Check that the Reservation ID is not empty.
        if (reservationText.isEmpty()) {

            showAlert(
                    "Validation Error",
                    "Please enter Reservation ID."
            );

            return;
        }

        int reservationId;

        // Convert the entered ID into an integer.
        try {

            reservationId = Integer.parseInt(reservationText);

            // Ensure that the Reservation ID is positive.
            if (reservationId <= 0) {

                showAlert(
                        "Validation Error",
                        "Reservation ID must be greater than zero."
                );

                return;
            }

        } catch (NumberFormatException e) {

            // Display an error if the entered ID is not a valid number.
            showAlert(
                    "Validation Error",
                    "Reservation ID must be a valid number."
            );

            return;
        }

        // Search for the reservation in DataStore.
        Reservation foundReservation = null;

        for (Reservation reservation : DataStore.getReservations()) {

            if (reservation.getReservationId() == reservationId) {

                foundReservation = reservation;
                break;
            }
        }

        // Handle the case where the reservation does not exist.
        if (foundReservation == null) {

            currentReservation = null;

            clearPaymentInformation();

            showAlert(
                    "Reservation Not Found",
                    "No reservation information is available for this ID."
            );

            return;
        }

        // Store the found reservation and display its information.
        currentReservation = foundReservation;

        loadReservationInformation(foundReservation);

        showAlert(
                "Reservation Found",
                "Reservation information loaded successfully."
        );
    }

    // Load reservation details into the payment form.
    private void loadReservationInformation(Reservation reservation) {

        // Display the Reservation ID.
        reservationIdField.setText(
                String.valueOf(reservation.getReservationId())
        );

        // Display the total reservation amount.
        amountField.setText(
                String.format(
                        Locale.US,
                        "%.2f",
                        reservation.getTotalCost()
                )
        );

        paymentDateField.clear();

        paymentMethodComboBox.getSelectionModel().clearSelection();

        // Check whether a payment already exists for this reservation.
        Payment existingPayment =
                getPayment(reservation.getReservationId());

        if (existingPayment != null) {

            // Display Paid status and existing payment details.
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

            // Disable the payment button if payment is already completed.
            confirmPaymentButton.setDisable(true);

        } else {

            // Display Pending status if no payment exists.
            paymentStatusLabel.setText("Pending");

            paymentStatusLabel.setStyle(
                    "-fx-text-fill: #B58B45;"
                    + "-fx-font-weight: bold;"
            );

            confirmPaymentButton.setDisable(false);
        }
    }

    // Find an existing payment using its Reservation ID.
    private Payment getPayment(int reservationId) {

        for (Payment payment : DataStore.getPayments()) {

            if (payment.getReservationId() == reservationId) {

                return payment;
            }
        }

        // Return null if no payment is found.
        return null;
    }

    // Validate and confirm the payment.
    private void confirmPayment() {

        // Ensure that a reservation has been selected.
        if (currentReservation == null) {

            showAlert(
                    "Validation Error",
                    "Please find a reservation first."
            );

            return;
        }

        String paymentMethod =
                paymentMethodComboBox.getValue();

        // Check that a payment method has been selected.
        if (paymentMethod == null || paymentMethod.isEmpty()) {

            showAlert(
                    "Validation Error",
                    "Please select a payment method."
            );

            return;
        }

        // Prevent duplicate payments for the same reservation.
        if (getPayment(currentReservation.getReservationId()) != null) {

            paymentStatusLabel.setText("Paid");

            confirmPaymentButton.setDisable(true);

            showAlert(
                    "Payment Information",
                    "This reservation has already been paid."
            );

            return;
        }

        // Get the total amount from the selected reservation.
        double amount = currentReservation.getTotalCost();

        // Ensure that the payment amount is valid.
        if (amount <= 0) {

            showAlert(
                    "Validation Error",
                    "Invalid reservation amount."
            );

            return;
        }

        // Record the actual date when the payment is made.
        LocalDate paymentDate = LocalDate.now();

        // Generate a unique Payment ID.
        int paymentId = DataStore.nextPaymentId();

        // Get additional payment notes entered by the employee.
        String paymentNotes = paymentNotesField.getText().trim();

        // Create a new Payment object.
        Payment payment = new Payment(
                paymentId,
                currentReservation.getReservationId(),
                amount,
                paymentDate,
                paymentMethod,
                paymentNotes
        );

        // Save the payment in DataStore.
        DataStore.addPayment(payment);

        // Update the payment date and status on the screen.
        paymentDateField.setText(paymentDate.toString());

        paymentStatusLabel.setText("Paid");

        paymentStatusLabel.setStyle(
                "-fx-text-fill: #228B22;"
                + "-fx-font-weight: bold;"
        );

        // Disable the button to prevent another payment.
        confirmPaymentButton.setDisable(true);

        showAlert(
                "Payment Successful",
                "Payment has been completed successfully."
        );
    }

    // Clear all fields in the payment form.
    private void clearForm() {

        currentReservation = null;

        reservationIdField.clear();

        clearPaymentInformation();

    }

    // Reset payment details and restore the default status.
    private void clearPaymentInformation() {

        amountField.clear();

        paymentDateField.clear();

        paymentMethodComboBox.getSelectionModel().clearSelection();

        // Reset the payment status to Pending.
        paymentStatusLabel.setText("Pending");

        paymentStatusLabel.setStyle(
                "-fx-text-fill: #B58B45;"
                + "-fx-font-weight: bold;"
        );

        confirmPaymentButton.setDisable(false);

        // Clear additional payment notes.
        paymentNotesField.clear();
    }

    // Display an information alert with a title and message.
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
