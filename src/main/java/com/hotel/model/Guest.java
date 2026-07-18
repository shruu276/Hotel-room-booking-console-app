package com.hotel.model;

/**
 * Represents a customer staying at the hotel.
 */
public class Guest {
    private final String name;
    private final String phoneNumber;
    private final String email;
    private final String idProof;

    public Guest(String name, String phoneNumber, String email, String idProof) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.idProof = idProof;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getIdProof() {
        return idProof;
    }

    @Override
    public String toString() {
        return name + " (" + phoneNumber + ", " + email + ")";
    }
}
