// Author: Raneem Alharbi
package com.hotel.model;

/**
 * Guest - a hotel guest (the person who stays in the room).
 * Plain Java class (POJO): no JavaFX imports, so the model stays
 * independent of the user interface (MVC).
 * Saved in data/guests.csv by DataStore.
 */
public class Guest {

    private int guestId;   // unique number, given by DataStore.nextGuestId()
    private String name;   // guest full name
    private String phone;  // 10-digit phone number

    // Empty constructor
    public Guest() {
    }

    // Constructor with all fields
    public Guest(int guestId, String name, String phone) {
        this.guestId = guestId;
        this.name = name;
        this.phone = phone;
    }

    // ---------- Getters & Setters ----------
    public int getGuestId() {
        return guestId;
    }

    public void setGuestId(int guestId) {
        this.guestId = guestId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** What a ComboBox or ListView shows for this guest */
    @Override
    public String toString() {
        return name;
    }
}