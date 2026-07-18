package com.hotel.service;

import com.hotel.model.*;
import com.hotel.repository.BookingRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Service class that coordinates business rules and data persistence.
 */
public class HotelService {

    private final BookingRepository repository;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10% Tax
    private static final BigDecimal STAY_DISCOUNT_RATE = new BigDecimal("0.10"); // 10% Discount for > 5 nights

    public HotelService(BookingRepository repository) {
        this.repository = repository;
    }

    public BookingRepository getRepository() {
        return repository;
    }

    /**
     * Lists all rooms in the hotel.
     */
    public Collection<Room> listAllRooms() {
        return repository.getAllRooms();
    }

    /**
     * Finds available rooms of a specific type for a given date range.
     */
    public List<Room> findAvailableRooms(RoomType type, LocalDate checkIn, LocalDate checkOut) {
        List<Room> availableRooms = new ArrayList<>();
        
        for (Room room : repository.getAllRooms()) {
            // Only consider rooms of the matching type that are not out of service
            if (room.getType() == type && room.getStatus() != RoomStatus.OUT_OF_SERVICE) {
                boolean hasOverlap = false;
                for (Booking booking : repository.getAllBookings()) {
                    if (booking.getRoom().getRoomNumber() == room.getRoomNumber()
                            && booking.getStatus() != BookingStatus.CANCELLED
                            && booking.getStatus() != BookingStatus.COMPLETED) {
                        
                        if (dateRangesOverlap(checkIn, checkOut, booking.getCheckIn(), booking.getCheckOut())) {
                            hasOverlap = true;
                            break;
                        }
                    }
                }
                if (!hasOverlap) {
                    availableRooms.add(room);
                }
            }
        }
        return availableRooms;
    }

    /**
     * Creates a new booking if the room is available.
     */
    public Booking createBooking(Guest guest, int roomNumber, LocalDate checkIn, LocalDate checkOut,
                                 String paymentMethod, int guestCount) throws IllegalArgumentException {
        Room room = repository.getRoom(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("❌ Error: Room " + roomNumber + " does not exist.");
        }

        if (guestCount > room.getType().getMaxCapacity()) {
            throw new IllegalArgumentException("❌ Error: Guest count (" + guestCount + ") exceeds the maximum capacity of a " 
                    + room.getType().getLabel() + " room (" + room.getType().getMaxCapacity() + " guests).");
        }

        // Double-check availability for dates
        List<Room> available = findAvailableRooms(room.getType(), checkIn, checkOut);
        boolean isRoomAvailable = available.stream().anyMatch(r -> r.getRoomNumber() == roomNumber);
        
        if (!isRoomAvailable) {
            throw new IllegalArgumentException("❌ Error: Room " + roomNumber + " is not available for the selected dates.");
        }

        int bookingId = repository.getNextBookingId();
        
        // Setup initial payment status based on method
        String paymentStatus = "PENDING";
        if ("CARD".equalsIgnoreCase(paymentMethod) || "UPI".equalsIgnoreCase(paymentMethod)) {
            paymentStatus = "PAID";
        }

        Booking booking = new Booking(bookingId, guest, room, checkIn, checkOut, room.getType().nightlyRate(),
                TAX_RATE, STAY_DISCOUNT_RATE, paymentMethod, paymentStatus);
        
        repository.addBooking(booking);
        return booking;
    }

    /**
     * Checks in a guest (only if status is RESERVED).
     */
    public void checkIn(int bookingId) throws IllegalArgumentException {
        Booking booking = repository.getBooking(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("❌ Error: Booking ID " + bookingId + " not found.");
        }

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException("❌ Error: Booking is in " + booking.getStatus() + " status. Cannot check in.");
        }

        Room room = repository.getRoom(booking.getRoom().getRoomNumber());
        if (room.getStatus() != RoomStatus.VACANT) {
            throw new IllegalArgumentException("❌ Error: Room " + room.getRoomNumber() + " is currently " + room.getStatus() + ".");
        }

        booking.setStatus(BookingStatus.IN_HOUSE);
        room.setStatus(RoomStatus.OCCUPIED);
        repository.updateRoom(room);
        repository.addBooking(booking); // Save changes
    }

    /**
     * Checks out a guest and calculates final bill.
     */
    public Booking checkOut(int bookingId, String finalPaymentMethod) throws IllegalArgumentException {
        Booking booking = repository.getBooking(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("❌ Error: Booking ID " + bookingId + " not found.");
        }

        if (booking.getStatus() != BookingStatus.IN_HOUSE) {
            throw new IllegalArgumentException("❌ Error: Booking status is " + booking.getStatus() + ". Must be IN_HOUSE to check out.");
        }

        Room room = repository.getRoom(booking.getRoom().getRoomNumber());
        
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setPaymentMethod(finalPaymentMethod);
        booking.setPaymentStatus("PAID");
        room.setStatus(RoomStatus.VACANT);

        repository.updateRoom(room);
        repository.addBooking(booking); // Save changes
        return booking;
    }

    /**
     * Cancels an existing reservation.
     */
    public void cancelBooking(int bookingId) throws IllegalArgumentException {
        Booking booking = repository.getBooking(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("❌ Error: Booking ID " + bookingId + " not found.");
        }

        if (booking.getStatus() != BookingStatus.RESERVED) {
            throw new IllegalArgumentException("❌ Error: Only reserved bookings can be cancelled. Current status: " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        repository.addBooking(booking);
    }

    /**
     * Updates the status of a room (e.g. for maintenance).
     */
    public void updateRoomStatus(int roomNumber, RoomStatus newStatus) throws IllegalArgumentException {
        Room room = repository.getRoom(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("❌ Error: Room " + roomNumber + " not found.");
        }
        room.setStatus(newStatus);
        repository.updateRoom(room);
    }

    /**
     * Date overlap helper.
     */
    private boolean dateRangesOverlap(LocalDate startA, LocalDate endA, LocalDate startB, LocalDate endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }
}
