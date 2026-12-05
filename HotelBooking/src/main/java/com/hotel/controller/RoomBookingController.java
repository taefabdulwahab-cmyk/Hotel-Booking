package com.hotel.controller;

import com.hotel.App;
import com.hotel.model.DataStore;
import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Author: Taif Abdulwahab
 * Controls the room booking screen and handles booking operations.
 */

public class RoomBookingController implements Initializable {

    // Guest Information
    @FXML
    private TextField guestNameField;

    @FXML
    private TextField phoneField;

    // Room Selection
    @FXML
    private ComboBox<Room> roomComboBox;

    @FXML
    private TextField roomTypeField;

    @FXML
    private TextField priceField;

    // Booking Dates
    @FXML
    private DatePicker checkInDatePicker;

    @FXML
    private DatePicker checkOutDatePicker;

    // Total Amount
    @FXML
    private Label totalAmountLabel;

    // Buttons
    @FXML
    private Button calculateButton;

    @FXML
    private Button confirmBookingButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button backButton;

    // Initialize the room list and set button actions when the screen opens.
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Load available rooms into the ComboBox.
        roomComboBox.setItems(
                FXCollections.observableArrayList(DataStore.getRooms())
        );

        // Connect each button to its corresponding method.
        calculateButton.setOnAction(event -> calculateTotal());
        confirmBookingButton.setOnAction(event -> confirmBooking());
        clearButton.setOnAction(event -> clearForm());

        // Display room details when a room is selected.
        roomComboBox.setOnAction(event -> showSelectedRoom());

        // Return to the Dashboard screen.
        backButton.setOnAction(event -> {
            try {
                App.setRoot("View/Dashboard");
            } catch (Exception e) {
                showAlert("Navigation Error",
                        "Unable to open Dashboard.");
            }
        });
    }

    // Display the selected room's type and price.
    private void showSelectedRoom() {

        Room selectedRoom = roomComboBox.getValue();

        if (selectedRoom != null) {
            roomTypeField.setText(selectedRoom.getType());

            priceField.setText(
                    String.format(Locale.US, "%.2f",
                            selectedRoom.getPricePerNight())
            );
        }
    }

    // Validate booking information and calculate the total price.
    private void calculateTotal() {

        String guestName = guestNameField.getText().trim();
        String phone = phoneField.getText().trim();
        Room selectedRoom = roomComboBox.getValue();
        LocalDate checkIn = checkInDatePicker.getValue();
        LocalDate checkOut = checkOutDatePicker.getValue();

        // Check that the guest name is not empty.
        if (guestName.isEmpty()) {
            showAlert("Validation Error", "Please enter the guest name.");
            return;
        }

        // Check that the phone number contains exactly 10 digits.
        if (!phone.matches("\\d{10}")) {
            showAlert("Validation Error",
                    "Please enter a valid 10-digit phone number.");
            return;
        }

        // Check that a room has been selected.
        if (selectedRoom == null) {
            showAlert("Validation Error", "Please select a room.");
            return;
        }

        // Check that both booking dates have been selected.
        if (checkIn == null || checkOut == null) {
            showAlert("Validation Error",
                    "Please select both check-in and check-out dates.");
            return;
        }

        // Ensure that the check-out date is after the check-in date.
        if (!checkOut.isAfter(checkIn)) {
            showAlert("Validation Error",
                    "Check-out date must be after check-in date.");
            return;
        }

        // Check whether the selected room is available for the requested dates.
        if (!isRoomAvailable(selectedRoom, checkIn, checkOut)) {
            showAlert("Booking Error",
                    "This room is already reserved for the selected dates.");
            return;
        }

        // Calculate the number of nights between the two dates.
        long numberOfNights =
                ChronoUnit.DAYS.between(checkIn, checkOut);

        // Calculate the total booking cost.
        double pricePerNight = selectedRoom.getPricePerNight();
        double totalAmount = numberOfNights * pricePerNight;

        // Display the calculated total amount.
        totalAmountLabel.setText(
                String.format(Locale.US, "%.2f SAR", totalAmount)
        );
    }

    // Check if the selected room is available during the requested period.
    private boolean isRoomAvailable(Room selectedRoom,
            LocalDate checkIn, LocalDate checkOut) {

        // Loop through all existing reservations.
        for (Reservation reservation : DataStore.getReservations()) {

            // Check reservations for the same room, excluding cancelled ones.
            if (reservation.getRoomNumber() == selectedRoom.getRoomNumber()
                    && !reservation.getStatus().equalsIgnoreCase("Cancelled")) {

                LocalDate existingCheckIn = reservation.getCheckInDate();
                LocalDate existingCheckOut = reservation.getCheckOutDate();

                // Check whether the requested dates overlap with an existing reservation.
                if (checkIn.isBefore(existingCheckOut)
                        && checkOut.isAfter(existingCheckIn)) {
                    return false;
                }
            }
        }

        // Return true if no overlapping reservation is found.
        return true;
    }

    // Create and save a new booking after validating the entered information.
    private void confirmBooking() {

        // Validate booking information and calculate the total amount.
        calculateTotal();

        String guestName = guestNameField.getText().trim();
        String phone = phoneField.getText().trim();
        Room selectedRoom = roomComboBox.getValue();
        LocalDate checkIn = checkInDatePicker.getValue();
        LocalDate checkOut = checkOutDatePicker.getValue();

        // Stop if any required information is invalid.
        if (guestName.isEmpty() || !phone.matches("\\d{10}")
                || selectedRoom == null || checkIn == null
                || checkOut == null || !checkOut.isAfter(checkIn)) {
            return;
        }

        // Make sure the room is still available before confirming the booking.
        if (!isRoomAvailable(selectedRoom, checkIn, checkOut)) {
            return;
        }

        // Calculate the total booking cost.
        long numberOfNights =
                ChronoUnit.DAYS.between(checkIn, checkOut);

        double totalAmount =
                numberOfNights * selectedRoom.getPricePerNight();

        // Generate a new guest ID and create a guest object.
        int guestId = DataStore.nextGuestId();
        Guest guest = new Guest(guestId, guestName, phone);

        // Generate a new reservation ID.
        int reservationId = DataStore.nextReservationId();

        // Create a reservation with the guest, room, dates, and total amount.
        Reservation reservation = new Reservation(
                reservationId,
                guestId,
                selectedRoom.getRoomNumber(),
                checkIn,
                checkOut,
                "Confirmed",
                totalAmount
        );

        // Save the guest and reservation in the DataStore.
        DataStore.addGuest(guest);
        DataStore.addReservation(reservation);

        // Open the Payment screen and pass the reservation details.
        try {
            App.showPayment(reservation);
        } catch (IOException e) {
            showAlert("Navigation Error",
                    "The booking was saved, but the Payment screen could not be opened.");
        }
    }

    // Clear all input fields and reset the form.
    private void clearForm() {

        guestNameField.clear();
        phoneField.clear();
        roomComboBox.getSelectionModel().clearSelection();
        roomTypeField.clear();
        priceField.clear();
        checkInDatePicker.setValue(null);
        checkOutDatePicker.setValue(null);

        // Reset the total amount label.
        totalAmountLabel.setText("0.00 SAR");
    }

    // Display a warning alert with a title and message.
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}