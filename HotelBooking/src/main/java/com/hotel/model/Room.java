package com.hotel.model;

import java.time.LocalDate;

/**
 * Room - one hotel room (Model class, part of MVC).
 * Owner: Maysaa
 *
 * This is a plain Java class (POJO): it only holds data,
 * and it has no JavaFX code, so it is separate from the screens.
 *
 * A room is AVAILABLE when:
 *   1) it is in service (the "Available" checkbox in the Rooms window), and
 *   2) it has no active reservation (checked automatically from DataStore).
 * So booking a room or cancelling a reservation updates the room status by itself.
 */
public class Room {

    // The 3 room types, written once here so every screen uses the same spelling
    public static final String TYPE_SINGLE = "Single";
    public static final String TYPE_DOUBLE = "Double";
    public static final String TYPE_SUITE  = "Suite";

    // The room information
    private int roomNumber;        // unique number, e.g. 101
    private String type;           // Single / Double / Suite
    private double pricePerNight;  // price of one night in SAR
    private boolean available;     // true = in service, false = out of service (set by staff)

    // Constructor: creates a new room with all its information
    public Room(int roomNumber, String type, double pricePerNight, boolean available) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.available = available;
    }

    // ---------- Getters & Setters (read and change the room information) ----------
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    // The room can be booked only if it is in service AND not booked now
    public boolean isAvailable() { return available && !isBooked(); }
    public void setAvailable(boolean available) { this.available = available; }

    // Only the staff choice (the checkbox), without looking at reservations
    public boolean isInService() { return available; }

    // ---------- Booking status (Streams + lambdas) ----------
    /**
     * Checks if this room has an active reservation right now.
     * Active = not cancelled / checked out, and the check-out date has not passed yet.
     */
    public boolean isBooked() {
        LocalDate today = LocalDate.now();
        return DataStore.getReservations().stream()
                // 1) keep only the reservations of this room
                .filter(r -> r.getRoomNumber() == roomNumber)
                // 2) keep only the reservations that are still active
                .filter(r -> isActiveStatus(r.getStatus()))
                // 3) is there any one that did not end yet?
                .anyMatch(r -> r.getCheckOutDate() == null || !r.getCheckOutDate().isBefore(today));
    }

    // A reservation is active unless its status is Cancelled / Checked Out / Completed
    private static boolean isActiveStatus(String status) {
        if (status == null) {
            return true;
        }
        // make the text small letters and remove spaces, so "Checked Out" = "checkedout"
        String s = status.toLowerCase().replaceAll("[\\s_-]", "");
        return !(s.equals("cancelled") || s.equals("canceled")
                || s.equals("checkedout") || s.equals("completed"));
    }

    // The word shown in the Status column of the Rooms table
    public String getStatusText() {
        if (!available) {
            return "Out of Service";
        }
        return isBooked() ? "Booked" : "Available";
    }

    // ---------- Saving to file ----------
    // Turns the room into one line for rooms.csv: roomNumber,type,pricePerNight,available
    public String toCsv() {
        return roomNumber + "," + type + "," + pricePerNight + "," + available;
    }

    // Reads one line from rooms.csv and builds a Room from it
    public static Room fromCsv(String line) {
        String[] p = line.split(",");
        return new Room(Integer.parseInt(p[0].trim()), p[1].trim(),
                        Double.parseDouble(p[2].trim()), Boolean.parseBoolean(p[3].trim()));
    }

    // The text shown for this room in a ComboBox or ListView, e.g. "Room 101 (Single)"
    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ")";
    }
}
