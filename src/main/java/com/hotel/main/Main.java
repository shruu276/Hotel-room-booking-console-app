package com.hotel.main;

import com.hotel.model.*;
import com.hotel.repository.BookingRepository;
import com.hotel.service.HotelService;
import com.hotel.utility.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Scanner;

/**
 * Main command line interface entry point for the Hotel Room Booking Console App.
 */
public class Main {

    private static final String ROOMS_FILE = "data/rooms.csv";
    private static final String BOOKINGS_FILE = "data/bookings.csv";
    private static final String ADMIN_PASSWORD = "admin";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final Scanner scanner = new Scanner(System.in);
    private final HotelService service;

    public Main() {
        BookingRepository repository = new BookingRepository(ROOMS_FILE, BOOKINGS_FILE);
        this.service = new HotelService(repository);
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        printWelcomeBanner();

        while (true) {
            System.out.println("\n=============================================");
            System.out.println("            🏨 MAIN PORTAL SELECT             ");
            System.out.println("=============================================");
            System.out.println("  1. Customer Portal");
            System.out.println("  2. Administrator Portal");
            System.out.println("  3. Exit Application");
            System.out.println("=============================================");
            
            int choice = InputValidator.readInt(scanner, "Please select an option", 1, 3);
            switch (choice) {
                case 1 -> runCustomerPortal();
                case 2 -> runAdminPortal();
                case 3 -> {
                    System.out.println("\nThank you for choosing Grand Horizon Hotel. Goodbye! 👋");
                    service.getRepository().saveData(); // Final save
                    return;
                }
            }
        }
    }

    private void printWelcomeBanner() {
        System.out.println("=================================================================");
        System.out.println("  _    _       _       _   _____                 _               ");
        System.out.println(" | |  | |     | |     | | |  __ \\               (_)              ");
        System.out.println(" | |__| | ___ | |_ ___| | | |__) |___  _ __ _ _____  ___  _ __  ");
        System.out.println(" |  __  |/ _ \\| __/ _ \\ | |  _  // _ \\| '__| |_  / |/ _ \\| '_ \\ ");
        System.out.println(" | |  | | (_) | ||  __/ | | | \\ \\ (_) | |  | |/ /| | (_) | | | |");
        System.out.println(" |_|  |_|\\___/ \\__\\___|_| |_|  \\_\\___/|_|  |_/___|_|\\___/|_| |_|");
        System.out.println("                                                                 ");
        System.out.println("          Welcome to the Grand Horizon Hotel Management          ");
        System.out.println("=================================================================");
    }

    // ==========================================
    //           CUSTOMER PORTAL
    // ==========================================
    private void runCustomerPortal() {
        while (true) {
            System.out.println("\n---------------------------------------------");
            System.out.println("          🔑 CUSTOMER BOOKING PORTAL         ");
            System.out.println("---------------------------------------------");
            System.out.println("  1. Search Available Rooms");
            System.out.println("  2. Book a Room");
            System.out.println("  3. View My Booking Details");
            System.out.println("  4. Cancel My Booking");
            System.out.println("  5. Back to Main Menu");
            System.out.println("---------------------------------------------");

            int choice = InputValidator.readInt(scanner, "Please select an option", 1, 5);
            switch (choice) {
                case 1 -> searchRoomsFlow();
                case 2 -> bookRoomFlow();
                case 3 -> viewBookingFlow();
                case 4 -> cancelBookingFlow();
                case 5 -> {
                    return;
                }
            }
        }
    }

    private void searchRoomsFlow() {
        System.out.println("\n--- Search Available Rooms ---");
        RoomType type = InputValidator.readRoomType(scanner);
        LocalDate checkIn = InputValidator.readDate(scanner, "Enter Check-In Date", DATE_FORMATTER);
        LocalDate checkOut = InputValidator.readDate(scanner, "Enter Check-Out Date", DATE_FORMATTER);

        if (!validateDates(checkIn, checkOut)) return;

        List<Room> available = service.findAvailableRooms(type, checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("⚠️ Sorry, no rooms of type " + type.getLabel() + " are available for these dates.");
        } else {
            System.out.println("\n✅ Available Rooms of type: " + type.getLabel());
            for (Room room : available) {
                System.out.printf("   - Room #%d (Price: ₹%.2f/night)%n", room.getRoomNumber(), type.nightlyRate());
            }
        }
    }

    private void bookRoomFlow() {
        System.out.println("\n--- Book a Room ---");
        RoomType type = InputValidator.readRoomType(scanner);
        LocalDate checkIn = InputValidator.readDate(scanner, "Enter Check-In Date", DATE_FORMATTER);
        LocalDate checkOut = InputValidator.readDate(scanner, "Enter Check-Out Date", DATE_FORMATTER);

        if (!validateDates(checkIn, checkOut)) return;

        List<Room> available = service.findAvailableRooms(type, checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("⚠️ Sorry, no rooms of type " + type.getLabel() + " are available for these dates.");
            return;
        }

        System.out.println("\nAvailable room numbers:");
        for (Room room : available) {
            System.out.print("[" + room.getRoomNumber() + "] ");
        }
        System.out.println();

        int chosenRoomNum = InputValidator.readInt(scanner, "Select a room number from the list above", 1, 9999);
        boolean isValidChoice = available.stream().anyMatch(r -> r.getRoomNumber() == chosenRoomNum);
        if (!isValidChoice) {
            System.out.println("❌ Error: Invalid room selection. Room must be from the available list.");
            return;
        }

        int guestCount = InputValidator.readInt(scanner, "Enter total number of guests", 1, 10);
        if (guestCount > type.getMaxCapacity()) {
            System.out.printf("❌ Error: A %s room cannot hold more than %d guests.%n", type.getLabel(), type.getMaxCapacity());
            return;
        }

        String guestName = InputValidator.readNonEmptyString(scanner, "Enter Guest Full Name");
        String guestPhone = InputValidator.readPhone(scanner, "Enter Contact Phone Number");
        String guestEmail = InputValidator.readEmail(scanner, "Enter Email Address");
        String guestIdProof = InputValidator.readNonEmptyString(scanner, "Enter ID Proof Details (e.g., Passport/Aadhar/DL)");

        Guest guest = new Guest(guestName, guestPhone, guestEmail, guestIdProof);

        System.out.println("\n--- Payment Methods ---");
        System.out.println("  1. Cash (Pay at Counter)");
        System.out.println("  2. Credit/Debit Card (Simulated)");
        System.out.println("  3. UPI QR (Simulated)");
        int payChoice = InputValidator.readInt(scanner, "Select Payment Method", 1, 3);
        String paymentMethod = switch (payChoice) {
            case 1 -> "CASH";
            case 2 -> "CARD";
            case 3 -> "UPI";
            default -> "CASH";
        };

        if (!"CASH".equals(paymentMethod)) {
            System.out.println("💳 Processing simulated payment for " + type.getLabel() + " room...");
            System.out.println("✅ Payment Successful! Payment status set to PAID.");
        } else {
            System.out.println("💵 Cash payment chosen. Payment status set to PENDING (Pay at Counter).");
        }

        try {
            Booking booking = service.createBooking(guest, chosenRoomNum, checkIn, checkOut, paymentMethod, guestCount);
            System.out.println("\n🎉 SUCCESS: Booking reservation completed successfully!");
            printBookingInvoice(booking);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewBookingFlow() {
        System.out.println("\n--- View Booking Details ---");
        int bookingId = InputValidator.readInt(scanner, "Enter your Booking ID", 1000, 99999);
        Booking booking = service.getRepository().getBooking(bookingId);
        if (booking == null) {
            System.out.println("❌ Error: No booking found with ID: " + bookingId);
        } else {
            printBookingInvoice(booking);
        }
    }

    private void cancelBookingFlow() {
        System.out.println("\n--- Cancel Booking ---");
        int bookingId = InputValidator.readInt(scanner, "Enter Booking ID to cancel", 1000, 99999);
        try {
            service.cancelBooking(bookingId);
            System.out.println("✅ Booking ID " + bookingId + " has been successfully cancelled.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // ==========================================
    //            ADMIN PORTAL
    // ==========================================
    private void runAdminPortal() {
        System.out.println("\n🔐 Administrator Authentication Required");
        String password = InputValidator.readNonEmptyString(scanner, "Enter Admin Password");
        if (!ADMIN_PASSWORD.equals(password)) {
            System.out.println("❌ Authentication failed: Incorrect password.");
            return;
        }
        System.out.println("✅ Access Granted.");

        while (true) {
            System.out.println("\n---------------------------------------------");
            System.out.println("         📊 ADMINISTRATOR CONTROL PANEL      ");
            System.out.println("---------------------------------------------");
            System.out.println("  1. View All Rooms & Current Status");
            System.out.println("  2. View All Bookings (History)");
            System.out.println("  3. Check-In Guest (Check Room Status)");
            System.out.println("  4. Check-Out Guest & Generate Bill");
            System.out.println("  5. Set Room Maintenance Status");
            System.out.println("  6. Exit Admin Panel");
            System.out.println("---------------------------------------------");

            int choice = InputValidator.readInt(scanner, "Please select an option", 1, 6);
            switch (choice) {
                case 1 -> viewAllRooms();
                case 2 -> viewAllBookings();
                case 3 -> checkInFlow();
                case 4 -> checkOutFlow();
                case 5 -> updateMaintenanceFlow();
                case 6 -> {
                    return;
                }
            }
        }
    }

    private void viewAllRooms() {
        System.out.println("\n--- Hotel Room Status Report ---");
        System.out.println("=================================================");
        System.out.printf("%-10s %-12s %-15s %-10s%n", "Room #", "Type", "Status", "Rate/Night");
        System.out.println("-------------------------------------------------");
        Collection<Room> rooms = service.listAllRooms();
        for (Room r : rooms) {
            System.out.printf("%-10d %-12s %-15s ₹%-10.2f%n",
                    r.getRoomNumber(), r.getType().getLabel(), r.getStatus(), r.getType().nightlyRate());
        }
        System.out.println("=================================================");
    }

    private void viewAllBookings() {
        System.out.println("\n--- General Booking History Log ---");
        Collection<Booking> bookings = service.getRepository().getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No booking records found.");
            return;
        }
        System.out.println("=========================================================================");
        System.out.printf("%-6s %-15s %-8s %-12s %-12s %-10s %-8s%n",
                "ID", "Guest Name", "Room #", "Check-In", "Check-Out", "Total Bill", "Status");
        System.out.println("-------------------------------------------------------------------------");
        for (Booking b : bookings) {
            System.out.printf("%-6d %-15s %-8d %-12s %-12s ₹%-9.2f %-8s%n",
                    b.getId(),
                    b.getGuest().getName(),
                    b.getRoom().getRoomNumber(),
                    b.getCheckIn().format(DATE_FORMATTER),
                    b.getCheckOut().format(DATE_FORMATTER),
                    b.getTotal(),
                    b.getStatus()
            );
        }
        System.out.println("=========================================================================");
    }

    private void checkInFlow() {
        System.out.println("\n--- Guest Check-In Flow ---");
        int bookingId = InputValidator.readInt(scanner, "Enter Booking ID for Check-In", 1000, 99999);
        try {
            service.checkIn(bookingId);
            Booking booking = service.getRepository().getBooking(bookingId);
            System.out.println("\n✅ SUCCESS: Guest checked in successfully.");
            System.out.printf("Guest %s has entered room %d. Status updated to OCCUPIED.%n",
                    booking.getGuest().getName(), booking.getRoom().getRoomNumber());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void checkOutFlow() {
        System.out.println("\n--- Guest Check-Out Flow ---");
        int bookingId = InputValidator.readInt(scanner, "Enter Booking ID for Check-Out", 1000, 99999);
        Booking booking = service.getRepository().getBooking(bookingId);
        if (booking == null) {
            System.out.println("❌ Error: Booking not found.");
            return;
        }

        if (booking.getStatus() != BookingStatus.IN_HOUSE) {
            System.out.println("❌ Error: Booking status is not IN_HOUSE. Guest cannot be checked out.");
            return;
        }

        String paymentStatus = booking.getPaymentStatus();
        String paymentMethod = booking.getPaymentMethod();

        if ("PENDING".equalsIgnoreCase(paymentStatus)) {
            System.out.println("💵 Guest needs to pay outstanding balance of ₹" + booking.getTotal());
            System.out.println("Select settlement method:");
            System.out.println("  1. Cash");
            System.out.println("  2. Credit/Debit Card");
            System.out.println("  3. UPI");
            int settleChoice = InputValidator.readInt(scanner, "Select choice", 1, 3);
            paymentMethod = switch (settleChoice) {
                case 1 -> "CASH";
                case 2 -> "CARD";
                case 3 -> "UPI";
                default -> "CASH";
            };
            System.out.println("✅ Balance settled!");
        }

        try {
            Booking completedBooking = service.checkOut(bookingId, paymentMethod);
            System.out.println("\n✅ SUCCESS: Check-out completed. Room #" + completedBooking.getRoom().getRoomNumber() + " is now VACANT.");
            printFinalReceipt(completedBooking);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void updateMaintenanceFlow() {
        System.out.println("\n--- Update Room Status (Maintenance) ---");
        int roomNumber = InputValidator.readInt(scanner, "Enter Room Number", 100, 9999);
        Room room = service.getRepository().getRoom(roomNumber);
        if (room == null) {
            System.out.println("❌ Error: Room " + roomNumber + " does not exist.");
            return;
        }

        System.out.println("Current status: " + room.getStatus());
        System.out.println("Select new status:");
        System.out.println("  1. VACANT (Available for booking)");
        System.out.println("  2. OUT_OF_SERVICE (Maintenance)");
        int statusChoice = InputValidator.readInt(scanner, "Select status option", 1, 2);
        RoomStatus newStatus = (statusChoice == 1) ? RoomStatus.VACANT : RoomStatus.OUT_OF_SERVICE;

        try {
            service.updateRoomStatus(roomNumber, newStatus);
            System.out.println("✅ Room #" + roomNumber + " status updated to " + newStatus);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // ==========================================
    //            INVOICE PRINT HELPERS
    // ==========================================
    private void printBookingInvoice(Booking b) {
        System.out.println("\n=============================================");
        System.out.println("          🏨 GRAND HORIZON RESERVATION        ");
        System.out.println("=============================================");
        System.out.printf("  Booking ID      : %d%n", b.getId());
        System.out.printf("  Booking Status  : %s%n", b.getStatus());
        System.out.printf("  Guest Name      : %s%n", b.getGuest().getName());
        System.out.printf("  Contact Phone   : %s%n", b.getGuest().getPhoneNumber());
        System.out.printf("  Room Assigned   : Room #%d (%s)%n", b.getRoom().getRoomNumber(), b.getRoom().getType().getLabel());
        System.out.printf("  Check-In Date   : %s%n", b.getCheckIn().format(DATE_FORMATTER));
        System.out.printf("  Check-Out Date  : %s%n", b.getCheckOut().format(DATE_FORMATTER));
        System.out.printf("  Nights Stayed   : %d%n", b.getNights());
        System.out.printf("  Nightly Rate    : ₹%.2f%n", b.getNightlyRate());
        System.out.println("---------------------------------------------");
        System.out.printf("  Base Charge     : ₹%.2f%n", b.getBaseAmount());
        System.out.printf("  Stay Discount   : -₹%.2f%n", b.getDiscount());
        System.out.printf("  Tax (10%%)       : ₹%.2f%n", b.getTax());
        System.out.println("---------------------------------------------");
        System.out.printf("  Estimated Total : ₹%.2f%n", b.getTotal());
        System.out.printf("  Payment Status  : %s (%s)%n", b.getPaymentStatus(), b.getPaymentMethod());
        System.out.println("=============================================");
    }

    private void printFinalReceipt(Booking b) {
        System.out.println("\n=============================================");
        System.out.println("            🧾 OFFICIAL TAX INVOICE          ");
        System.out.println("         GRAND HORIZON LUXURY RESORT         ");
        System.out.println("=============================================");
        System.out.printf("  Invoice Number  : INV-%d%n", b.getId() + 3000);
        System.out.printf("  Booking Ref ID  : %d%n", b.getId());
        System.out.printf("  Guest Name      : %s%n", b.getGuest().getName());
        System.out.printf("  Contact Phone   : %s%n", b.getGuest().getPhoneNumber());
        System.out.printf("  Room Checked Out: Room #%d (%s)%n", b.getRoom().getRoomNumber(), b.getRoom().getType().getLabel());
        System.out.printf("  Check-In Date   : %s%n", b.getCheckIn().format(DATE_FORMATTER));
        System.out.printf("  Check-Out Date  : %s%n", b.getCheckOut().format(DATE_FORMATTER));
        System.out.printf("  Nights Billed   : %d%n", b.getNights());
        System.out.println("---------------------------------------------");
        System.out.printf("  Room Rate/Night : ₹%.2f%n", b.getNightlyRate());
        System.out.printf("  Subtotal        : ₹%.2f%n", b.getBaseAmount());
        if (b.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
            System.out.printf("  Long Stay Disc. : -₹%.2f%n", b.getDiscount());
        }
        System.out.printf("  State Tax (10%%) : ₹%.2f%n", b.getTax());
        System.out.println("---------------------------------------------");
        System.out.printf("  TOTAL PAID      : ₹%.2f%n", b.getTotal());
        System.out.printf("  Payment Receipt : PAID VIA %s%n", b.getPaymentMethod());
        System.out.println("=============================================");
        System.out.println("   Thank you for your stay! Safe travels. ✈️ ");
        System.out.println("=============================================");
    }

    private boolean validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("❌ Error: Check-Out date must be at least one day after Check-In date.");
            return false;
        }
        if (checkIn.isBefore(LocalDate.now())) {
            System.out.println("⚠️ Warning: Check-In date is in the past (" + checkIn + "). Creating a historical booking.");
        }
        return true;
    }
}
