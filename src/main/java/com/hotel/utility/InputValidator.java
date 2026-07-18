package com.hotel.utility;

import com.hotel.model.RoomType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Handles all console input validations to prevent application crashes and invalid data.
 */
public class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s-]{10,15}$");

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("❌ Error: Input cannot be empty. Please try again.");
        }
    }

    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("❌ Error: Value must be between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: Please enter a valid integer.");
            }
        }
    }

    public static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (10-15 digits): ");
            String input = scanner.nextLine().trim();
            if (PHONE_PATTERN.matcher(input).matches()) {
                return input;
            }
            System.out.println("❌ Error: Invalid phone number format. Examples: 9876543210, +1 555-555-5555.");
        }
    }

    public static String readEmail(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = scanner.nextLine().trim();
            if (EMAIL_PATTERN.matcher(input).matches()) {
                return input;
            }
            System.out.println("❌ Error: Invalid email format. Example: guest@example.com.");
        }
    }

    public static LocalDate readDate(Scanner scanner, String prompt, DateTimeFormatter formatter) {
        while (true) {
            System.out.print(prompt + " (YYYY-MM-DD): ");
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("❌ Error: Invalid date format. Please use YYYY-MM-DD (e.g., 2026-08-01).");
            }
        }
    }

    public static RoomType readRoomType(Scanner scanner) {
        System.out.println("\n--- Select Room Type ---");
        RoomType[] types = RoomType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("%d. %s (Rate: ₹%.2f per night, Max Guests: %d)%n",
                    i + 1, types[i].getLabel(), types[i].nightlyRate(), types[i].getMaxCapacity());
        }
        int choice = readInt(scanner, "Choose room type option", 1, types.length);
        return types[choice - 1];
    }
}
