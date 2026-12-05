// Author: Shatha
package com.hotel.controller;

import com.hotel.App;
import com.hotel.model.DataStore;
import com.hotel.model.Payment;
import com.hotel.model.Room;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class DashboardController implements Initializable {

    // The number cards and the report list on the Dashboard screen
    // (each name matches an fx:id in Dashboard.fxml)
    @FXML private Label availableLabel;
    @FXML private Label bookedLabel;
    @FXML private Label reservationsLabel;
    @FXML private Label revenueLabel;
    @FXML private ListView<String> reportList;

    // The buttons that open the other windows
    @FXML private Button roomsButton;
    @FXML private Button bookingButton;
    @FXML private Button reservationsButton;
    @FXML private Button paymentButton;
    @FXML private Button logoutButton;

    // The condition "this room is available", reused to count available and booked rooms
    private final Predicate<Room> isAvailable = Room::isAvailable;

    // When the Dashboard opens: show the numbers and the report,
    // then make each button open its window
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadStatistics();
        loadRoomsByTypeReport();

        roomsButton.setOnAction(e -> openWindow("View/Rooms"));
        bookingButton.setOnAction(e -> openWindow("View/RoomBooking"));
        reservationsButton.setOnAction(e -> openWindow("View/Reservations"));
        paymentButton.setOnAction(e -> openWindow("View/Payment"));
        logoutButton.setOnAction(e -> openWindow("View/Login"));
    }

    // Fills the 4 number cards: available rooms, booked rooms,
    // number of reservations, and total revenue from all payments
    private void loadStatistics() {
        long available = DataStore.getRooms().stream().filter(isAvailable).count();
        long booked = DataStore.getRooms().stream().filter(isAvailable.negate()).count();
        double revenue = DataStore.getPayments().stream()
                .mapToDouble(Payment::getAmount)
                .sum();

        availableLabel.setText(String.valueOf(available));
        bookedLabel.setText(String.valueOf(booked));
        reservationsLabel.setText(String.valueOf(DataStore.getReservations().size()));
        revenueLabel.setText(String.format(Locale.US, "%.2f", revenue));
    }

    // Builds the "Rooms by Type" report: how many rooms of each type
    // (example: Single: 1 room(s), Double: 1 room(s), Suite: 1 room(s))
    private void loadRoomsByTypeReport() {
        Map<String, Long> roomsByType = DataStore.getRooms().stream()
                .collect(Collectors.groupingBy(Room::getType, TreeMap::new, Collectors.counting()));

        reportList.setItems(FXCollections.observableArrayList(
                roomsByType.entrySet().stream()
                        .map(en -> en.getKey() + ": " + en.getValue() + " room(s)")
                        .collect(Collectors.toList())));

        // If there are no rooms yet, show a message instead of an empty list
        if (roomsByType.isEmpty()) {
            reportList.setItems(FXCollections.observableArrayList("No rooms added yet"));
        }
    }

    // Moves to another window (used by all the buttons)
    // If that window can't be opened, the user sees a warning instead of a crash
    private void openWindow(String fxmlName) {
        try {
            App.setRoot(fxmlName);
        } catch (IOException | RuntimeException ex) {
            showAlert("Window not available",
                    "Could not open " + fxmlName.replace("View/", "") + ".");
        }
    }

    // Shows a simple warning message box to the user
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
