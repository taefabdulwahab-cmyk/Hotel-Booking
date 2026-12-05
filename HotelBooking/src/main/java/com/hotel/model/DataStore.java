// Author: Shatha
package com.hotel.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

// DataStore: holds all the data in memory and saves/loads it from CSV files.
 
public class DataStore {

    // Folder where the CSV files are saved
    private static final Path DIR = Paths.get("data");

    // The 4 lists that hold all the hotel data while the program runs
    private static final List<Room> rooms = new ArrayList<>();
    private static final List<Guest> guests = new ArrayList<>();
    private static final List<Reservation> reservations = new ArrayList<>();
    private static final List<Payment> payments = new ArrayList<>();

    // Private: nobody can create a DataStore object (everything is static)
    private DataStore() {
    }

    // Getters: give each list to the windows
    public static List<Room> getRooms() { return rooms; }
    public static List<Guest> getGuests() { return guests; }
    public static List<Reservation> getReservations() { return reservations; }
    public static List<Payment> getPayments() { return payments; }

    // Add / Remove: change the list, then save to the files
    public static void addRoom(Room r) { rooms.add(r); saveAll(); }
    public static void removeRoom(Room r) { rooms.remove(r); saveAll(); }

    public static void addGuest(Guest g) { guests.add(g); saveAll(); }
    public static void removeGuest(Guest g) { guests.remove(g); saveAll(); }

    public static void addReservation(Reservation r) { reservations.add(r); saveAll(); }
    public static void removeReservation(Reservation r) { reservations.remove(r); saveAll(); }

    public static void addPayment(Payment p) { payments.add(p); saveAll(); }
    public static void removePayment(Payment p) { payments.remove(p); saveAll(); }

    // True if a room with this number already exists (to avoid duplicates)
    public static boolean roomExists(int roomNumber) {
        return rooms.stream().anyMatch(r -> r.getRoomNumber() == roomNumber);
    }

    // New id = biggest existing id + 1 (0 + 1 if the list is empty)
    public static int nextGuestId() {
        return guests.stream().mapToInt(Guest::getGuestId).max().orElse(0) + 1;
    }

    public static int nextReservationId() {
        return reservations.stream().mapToInt(Reservation::getReservationId).max().orElse(0) + 1;
    }

    public static int nextPaymentId() {
        return payments.stream().mapToInt(Payment::getPaymentId).max().orElse(0) + 1;
    }

    // Save all 4 lists, each one in its own CSV file
    public static void saveAll() {
        try {
            Files.createDirectories(DIR);   // create the "data" folder if missing
            write("rooms.csv", rooms, Room::toCsv);
            write("guests.csv", guests, g -> g.getGuestId() + "," + g.getName() + "," + g.getPhone());
            write("reservations.csv", reservations, Reservation::toCsv);
            write("payments.csv", payments, Payment::toCsv);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // Converts each item to one CSV line and writes the lines to a file
    // <T> = any type (Room, Guest, ...), toCsv = how to turn one item into text
    private static <T> void write(String file, List<T> items, Function<T, String> toCsv)
            throws IOException {
        List<String> lines = items.stream().map(toCsv).collect(Collectors.toList());
        Files.write(DIR.resolve(file), lines, StandardCharsets.UTF_8);
    }

    // Load all data from the files (called once when the program starts)
    public static void loadAll() {
        rooms.clear();
        guests.clear();
        reservations.clear();
        payments.clear();

        rooms.addAll(read("rooms.csv", Room::fromCsv));
        guests.addAll(read("guests.csv", line -> {
            String[] p = line.split(",");
            return new Guest(Integer.parseInt(p[0].trim()), p[1].trim(), p[2].trim());
        }));
        reservations.addAll(read("reservations.csv", Reservation::fromCsv));
        payments.addAll(read("payments.csv", Payment::fromCsv));

        // First run: no rooms yet, so add 3 sample rooms
        if (rooms.isEmpty()) {
            rooms.add(new Room(101, Room.TYPE_SINGLE, 200, true));
            rooms.add(new Room(102, Room.TYPE_DOUBLE, 350, true));
            rooms.add(new Room(201, Room.TYPE_SUITE, 700, true));
            saveAll();
        }
    }

    // Reads a CSV file line by line and converts each line to an object
    // fromCsv = how to turn one text line into an item
    private static <T> List<T> read(String file, Function<String, T> fromCsv) {
        List<T> result = new ArrayList<>();
        Path path = DIR.resolve(file);
        if (!Files.exists(path)) {
            return result;   // file not created yet: return an empty list
        }
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;   // skip empty lines
                }
                try {
                    result.add(fromCsv.apply(line));
                } catch (RuntimeException ex) {
                    // A bad line is skipped so the program does not crash
                    System.err.println("Skipped bad line in " + file + ": " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + file + ": " + e.getMessage());
        }
        return result;
    }
}
