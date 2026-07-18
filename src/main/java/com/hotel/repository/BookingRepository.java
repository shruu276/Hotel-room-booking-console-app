package com.hotel.repository;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.utility.FileManager;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * InMemory Repository for Rooms and Bookings with CSV File Sync.
 */
public class BookingRepository {

    private final String roomsFilePath;
    private final String bookingsFilePath;

    private Map<Integer, Room> rooms = new LinkedHashMap<>();
    private Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int nextBookingId = 1001;

    public BookingRepository(String roomsFilePath, String bookingsFilePath) {
        this.roomsFilePath = roomsFilePath;
        this.bookingsFilePath = bookingsFilePath;
        loadData();
    }

    private void loadData() {
        // Load rooms
        this.rooms = FileManager.loadRooms(roomsFilePath);
        if (this.rooms.isEmpty()) {
            seedDefaultRooms();
            FileManager.saveRooms(this.rooms, roomsFilePath);
        }
        
        // Load bookings
        this.bookings = FileManager.loadBookings(this.rooms, bookingsFilePath);
        
        // Find next booking ID
        for (int id : bookings.keySet()) {
            if (id >= nextBookingId) {
                nextBookingId = id + 1;
            }
        }
    }

    private void seedDefaultRooms() {
        // Seed 10 rooms of different categories
        rooms.put(101, new Room(101, RoomType.SINGLE));
        rooms.put(102, new Room(102, RoomType.SINGLE));
        rooms.put(103, new Room(103, RoomType.SINGLE));
        
        rooms.put(201, new Room(201, RoomType.DOUBLE));
        rooms.put(202, new Room(202, RoomType.DOUBLE));
        rooms.put(203, new Room(203, RoomType.DOUBLE));
        
        rooms.put(301, new Room(301, RoomType.DELUXE));
        rooms.put(302, new Room(302, RoomType.DELUXE));
        
        rooms.put(401, new Room(401, RoomType.SUITE));
        rooms.put(402, new Room(402, RoomType.SUITE));
    }

    public Collection<Room> getAllRooms() {
        return rooms.values();
    }

    public Room getRoom(int roomNumber) {
        return rooms.get(roomNumber);
    }

    public Collection<Booking> getAllBookings() {
        return bookings.values();
    }

    public Booking getBooking(int id) {
        return bookings.get(id);
    }

    public void addBooking(Booking booking) {
        bookings.put(booking.getId(), booking);
        saveData();
    }

    public void updateRoom(Room room) {
        rooms.put(room.getRoomNumber(), room);
        saveData();
    }

    public int getNextBookingId() {
        return nextBookingId++;
    }

    public void saveData() {
        FileManager.saveRooms(rooms, roomsFilePath);
        FileManager.saveBookings(bookings, bookingsFilePath);
    }
}
