package com.hotel.controller;

import com.hotel.App;
import com.hotel.model.DataStore;
import com.hotel.model.Room;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

/**
 * RoomsController - controls the Room Management window (View/Rooms.fxml).
 * Owner: Maysaa
 *
 * Controller part of MVC: it takes the user actions from the screen,
 * checks the input, and uses DataStore to add, update and delete rooms.
 * It also searches, filters and sorts the rooms table.
 */
public class RoomsController {

    // The form fields at the top of the screen
    // (each name matches an fx:id in Rooms.fxml)
    @FXML private TextField roomNumberField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField priceField;
    @FXML private CheckBox availableCheck;

    // The buttons
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    // The search box, the filter list and the sort list
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private ComboBox<String> sortCombo;

    // The rooms table and its 4 columns
    @FXML private TableView<Room> roomsTable;
    @FXML private TableColumn<Room, Integer> numberColumn;
    @FXML private TableColumn<Room, String> typeColumn;
    @FXML private TableColumn<Room, Double> priceColumn;
    @FXML private TableColumn<Room, String> statusColumn;

    // The text under the table (total / available / showing)
    @FXML private Label countLabel;

    // The choices of the filter list
    private static final String FILTER_ALL = "All Rooms";
    private static final String FILTER_AVAILABLE = "Available";
    private static final String FILTER_NOT_AVAILABLE = "Not Available";

    // The choices of the sort list
    private static final String SORT_NUMBER = "Sort by Room Number";
    private static final String SORT_PRICE = "Sort by Price";

    /**
     * Runs automatically when the Rooms screen opens.
     * It fills the lists, connects the table columns, and sets up all the events.
     */
    @FXML
    public void initialize() {
        // Fill the lists (ComboBoxes) with their choices
        typeCombo.getItems().addAll(Room.TYPE_SINGLE, Room.TYPE_DOUBLE, Room.TYPE_SUITE);
        filterCombo.getItems().addAll(FILTER_ALL, FILTER_AVAILABLE, FILTER_NOT_AVAILABLE);
        filterCombo.setValue(FILTER_ALL);
        sortCombo.getItems().addAll(SORT_NUMBER, SORT_PRICE);
        sortCombo.setValue(SORT_NUMBER);
        availableCheck.setSelected(true);

        // Tell each table column what to show for each room (R5: lambdas)
        numberColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getRoomNumber()));
        typeColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        priceColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPricePerNight()));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusText()));

        // R2 - PROPERTY EVENT (Binding):
        // the Add button stays disabled until room number, price and type are filled
        addButton.disableProperty().bind(
                roomNumberField.textProperty().isEmpty()
                        .or(priceField.textProperty().isEmpty())
                        .or(typeCombo.valueProperty().isNull()));

        // R2 - PROPERTY EVENT (Binding):
        // Update and Delete stay disabled until a row in the table is selected
        updateButton.disableProperty().bind(roomsTable.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(roomsTable.getSelectionModel().selectedItemProperty().isNull());

        // R2 - PROPERTY EVENT (ChangeListener):
        // the table updates while the user types in the search box,
        // or changes the filter or the sort
        searchField.textProperty().addListener((obs, oldText, newText) -> refreshTable());
        filterCombo.valueProperty().addListener((obs, oldValue, newValue) -> refreshTable());
        sortCombo.valueProperty().addListener((obs, oldValue, newValue) -> refreshTable());

        // R2 - MOUSE EVENT:
        // double-click a row to copy its information into the form for editing
        roomsTable.setOnMouseClicked(event -> {
            Room selected = roomsTable.getSelectionModel().getSelectedItem();
            if (event.getClickCount() == 2 && selected != null) {
                fillForm(selected);
            }
        });

        // R2 - KEYBOARD EVENT:
        // pressing Enter in the price box adds the room (same as clicking Add)
        priceField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && !addButton.isDisabled()) {
                handleAdd();
            }
        });

        // Show the rooms in the table for the first time
        refreshTable();
    }

    // =====================================================================
    //  R2 - ACTION EVENTS (buttons)
    //  Each method is connected to a button in Rooms.fxml with onAction="#..."
    // =====================================================================

    // Add button: adds a new room
    @FXML
    private void handleAdd() {
        // Read and check the form (if something is wrong, an error message is shown)
        Room newRoom = readForm(null);
        if (newRoom == null) {
            return;
        }
        DataStore.addRoom(newRoom);       // add the room and save it to the file
        clearForm();
        refreshTable();
        showInfo("Room " + newRoom.getRoomNumber() + " was added.");
    }

    // Update button: changes the selected room
    @FXML
    private void handleUpdate() {
        Room selected = roomsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a room from the table first.");
            return;
        }
        // Read and check the new information from the form
        Room newData = readForm(selected);
        if (newData == null) {
            return;
        }
        // Copy the new information into the selected room
        selected.setRoomNumber(newData.getRoomNumber());
        selected.setType(newData.getType());
        selected.setPricePerNight(newData.getPricePerNight());
        selected.setAvailable(newData.isInService());
        DataStore.saveAll();              // we changed the room with setters, so save the files
        clearForm();
        refreshTable();
        showInfo("Room " + selected.getRoomNumber() + " was updated.");
    }

    // Delete button: removes the selected room after the user confirms
    @FXML
    private void handleDelete() {
        Room selected = roomsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a room from the table first.");
            return;
        }
        // Ask "Are you sure?" with Yes / No buttons
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete room " + selected.getRoomNumber() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isPresent() && answer.get() == ButtonType.YES) {
            DataStore.removeRoom(selected);   // remove the room and save the file
            clearForm();
            refreshTable();
        }
    }

    // Clear button: empties the form
    @FXML
    private void handleClear() {
        clearForm();
    }

    // Back button: goes back to the Dashboard window
    @FXML
    private void handleBack() {
        try {
            App.setRoot("View/Dashboard");
        } catch (IOException e) {
            showError("Could not open the Dashboard window.");
        }
    }

    // =====================================================================
    //  R5 - STREAMS: search (filter), sort (sorted) and count
    // =====================================================================

    // Shows in the table only the rooms that match the search and the filter, in the chosen order
    private void refreshTable() {
        final String text = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        final String filter = filterCombo.getValue();

        // R5 - Predicate 1: the room number or the type contains the search text
        Predicate<Room> matchesSearch = room ->
                String.valueOf(room.getRoomNumber()).contains(text)
                || room.getType().toLowerCase().contains(text);

        // R5 - Predicate 2: the room matches the chosen filter (All / Available / Not Available)
        Predicate<Room> matchesFilter = room ->
                filter == null || filter.equals(FILTER_ALL)
                || (filter.equals(FILTER_AVAILABLE) && room.isAvailable())
                || (filter.equals(FILTER_NOT_AVAILABLE) && !room.isAvailable());

        // The order of the table: by price, or by room number
        Comparator<Room> order = SORT_PRICE.equals(sortCombo.getValue())
                ? Comparator.comparingDouble(Room::getPricePerNight)
                : Comparator.comparingInt(Room::getRoomNumber);

        // R5 - Stream: keep the matching rooms (filter), order them (sorted), put them in a list (collect)
        List<Room> result = DataStore.getRooms().stream()
                .filter(matchesSearch.and(matchesFilter))
                .sorted(order)
                .collect(Collectors.toList());

        // Put the result in the table
        roomsTable.setItems(FXCollections.observableArrayList(result));

        // R5 - Stream: count the available rooms
        long availableCount = DataStore.getRooms().stream()
                .filter(Room::isAvailable)
                .count();
        countLabel.setText("Total rooms: " + DataStore.getRooms().size()
                + "     Available: " + availableCount
                + "     Showing: " + result.size());
    }

    // =====================================================================
    //  R6 - VALIDATION: check the input before saving
    // =====================================================================
    /**
     * Reads the form and checks it.
     * @param editing the room being edited (null when adding a new room)
     * @return a Room with the form values, or null if something is wrong
     */
    private Room readForm(Room editing) {
        String numberText = roomNumberField.getText().trim();
        String priceText = priceField.getText().trim();
        String type = typeCombo.getValue();

        // Check 1: no empty fields
        if (numberText.isEmpty() || priceText.isEmpty() || type == null) {
            showError("Please fill in all fields.");
            return null;
        }

        // Check 2: room number must be a whole number (try/catch stops the app from crashing)
        int number;
        try {
            number = Integer.parseInt(numberText);
        } catch (NumberFormatException e) {
            showError("Room number must be a whole number, for example 101.");
            return null;
        }
        if (number <= 0) {
            showError("Room number must be greater than 0.");
            return null;
        }

        // Check 3: price must be a number bigger than 0
        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showError("Price must be a number, for example 350.");
            return null;
        }
        if (price <= 0) {
            showError("Price must be greater than 0.");
            return null;
        }

        // Check 4: the room number must not be used by another room
        // (when editing, we ignore the room itself)
        final int roomNumber = number;
        boolean duplicate = DataStore.getRooms().stream()
                .anyMatch(r -> r.getRoomNumber() == roomNumber && r != editing);
        if (duplicate) {
            showError("Room " + roomNumber + " already exists.");
            return null;
        }

        // Everything is correct: build the room
        return new Room(roomNumber, type, price, availableCheck.isSelected());
    }

    // =====================================================================
    //  Helper methods
    // =====================================================================

    // Copies a room's information into the form (used when editing)
    private void fillForm(Room room) {
        roomNumberField.setText(String.valueOf(room.getRoomNumber()));
        typeCombo.setValue(room.getType());
        priceField.setText(String.valueOf(room.getPricePerNight()));
        availableCheck.setSelected(room.isInService());
    }

    // Empties the form and removes the table selection
    private void clearForm() {
        roomNumberField.clear();
        typeCombo.setValue(null);
        priceField.clear();
        availableCheck.setSelected(true);
        roomsTable.getSelectionModel().clearSelection();
    }

    // Shows a red error message (R6)
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Shows a blue information message (e.g. "Room 101 was added.")
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
