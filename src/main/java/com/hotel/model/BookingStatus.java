package com.hotel.model;

/**
 * Represents the lifecycle status of a hotel room booking.
 */
public enum BookingStatus {
    RESERVED,   // Room is booked but guest hasn't checked in yet
    IN_HOUSE,   // Guest has checked in and is currently staying
    COMPLETED,  // Guest has checked out and paid
    CANCELLED   // Booking was cancelled before check-in
}
