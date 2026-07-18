package com.hotel.utility;

import com.hotel.model.*;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles persistence of Rooms and Bookings to CSV files.
 */
public class FileManager {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Helper to create data directory if it doesn't exist.
     */
    private static void ensureDirectoryExists(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    /**
     * Seeds rooms to a CSV file.
     */
    public static void saveRooms(Map<Integer, Room> rooms, String filePath) {
        ensureDirectoryExists(filePath);
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("roomNumber,roomType,roomStatus");
            for (Room room : rooms.values()) {
                writer.printf("%d,%s,%s%n", room.getRoomNumber(), room.getType().name(), room.getStatus().name());
            }
        } catch (IOException e) {
            System.err.println("❌ Error saving rooms: " + e.getMessage());
        }
    }

    /**
     * Loads rooms from a CSV file. Seeds default rooms if the file is empty or missing.
     */
    public static Map<Integer, Room> loadRooms(String filePath) {
        Map<Integer, Room> rooms = new LinkedHashMap<>();
        File file = new File(filePath);

        if (!file.exists()) {
            // Return empty; caller will seed default rooms
            return rooms;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] tokens = line.split(",");
                if (tokens.length >= 3) {
                    int roomNumber = Integer.parseInt(tokens[0]);
                    RoomType type = RoomType.valueOf(tokens[1]);
                    RoomStatus status = RoomStatus.valueOf(tokens[2]);
                    rooms.put(roomNumber, new Room(roomNumber, type, status));
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("❌ Error loading rooms: " + e.getMessage() + ". Using defaults.");
        }
        return rooms;
    }

    /**
     * Saves bookings to a CSV file.
     */
    public static void saveBookings(Map<Integer, Booking> bookings, String filePath) {
        ensureDirectoryExists(filePath);
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Header
            writer.println("id,guestName,guestPhone,guestEmail,guestIdProof,roomNumber,checkIn,checkOut,nights,nightlyRate,baseAmount,discount,tax,total,status,paymentMethod,paymentStatus");
            for (Booking b : bookings.values()) {
                Guest g = b.getGuest();
                writer.printf("%d,%s,%s,%s,%s,%d,%s,%s,%d,%s,%s,%s,%s,%s,%s,%s,%s%n",
                        b.getId(),
                        g.getName(),
                        g.getPhoneNumber(),
                        g.getEmail(),
                        g.getIdProof(),
                        b.getRoom().getRoomNumber(),
                        b.getCheckIn().format(DATE_FORMATTER),
                        b.getCheckOut().format(DATE_FORMATTER),
                        b.getNights(),
                        b.getNightlyRate().toPlainString(),
                        b.getBaseAmount().toPlainString(),
                        b.getDiscount().toPlainString(),
                        b.getTax().toPlainString(),
                        b.getTotal().toPlainString(),
                        b.getStatus().name(),
                        b.getPaymentMethod(),
                        b.getPaymentStatus()
                );
            }
        } catch (IOException e) {
            System.err.println("❌ Error saving bookings: " + e.getMessage());
        }
    }

    /**
     * Loads bookings from a CSV file.
     */
    public static Map<Integer, Booking> loadBookings(Map<Integer, Room> rooms, String filePath) {
        Map<Integer, Booking> bookings = new LinkedHashMap<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return bookings;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] t = line.split(",");
                if (t.length >= 17) {
                    int id = Integer.parseInt(t[0]);
                    String guestName = t[1];
                    String guestPhone = t[2];
                    String guestEmail = t[3];
                    String guestIdProof = t[4];
                    int roomNumber = Integer.parseInt(t[5]);
                    LocalDate checkIn = LocalDate.parse(t[6], DATE_FORMATTER);
                    LocalDate checkOut = LocalDate.parse(t[7], DATE_FORMATTER);
                    long nights = Long.parseLong(t[8]);
                    BigDecimal nightlyRate = new BigDecimal(t[9]);
                    BigDecimal baseAmount = new BigDecimal(t[10]);
                    BigDecimal discount = new BigDecimal(t[11]);
                    BigDecimal tax = new BigDecimal(t[12]);
                    BigDecimal total = new BigDecimal(t[13]);
                    BookingStatus status = BookingStatus.valueOf(t[14]);
                    String paymentMethod = t[15];
                    String paymentStatus = t[16];

                    Guest guest = new Guest(guestName, guestPhone, guestEmail, guestIdProof);
                    Room room = rooms.get(roomNumber);
                    
                    if (room == null) {
                        // Fallback: create temporary room representation
                        room = new Room(roomNumber, RoomType.SINGLE);
                    }

                    Booking booking = new Booking(id, guest, room, checkIn, checkOut, nights,
                            nightlyRate, baseAmount, discount, tax, total, status, paymentMethod, paymentStatus);
                    bookings.put(id, booking);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("❌ Error loading bookings: " + e.getMessage());
        }
        return bookings;
    }
}
