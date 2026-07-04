package src;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the Hotel Reservation System.
 * Drives a console-based, menu-driven interface that delegates to {@link HotelService}.
 */
public class Main {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Scanner           sc       = new Scanner(System.in);
    private static       HotelService      hotelService;

    public static void main(String[] args) throws Exception {
        // Force UTF-8 output so ₹ and other Unicode symbols render correctly on Windows
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        printBanner();
        hotelService = new HotelService();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ", 1, 6);
            switch (choice) {
                case 1 -> searchRooms();
                case 2 -> bookRoom();
                case 3 -> cancelReservation();
                case 4 -> viewReservation();
                case 5 -> viewAllReservations();
                case 6 -> {
                    System.out.println("\n  Thank you for using the Hotel Reservation System. Goodbye!\n");
                    running = false;
                }
            }
        }
        sc.close();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MENU HANDLERS
    // ══════════════════════════════════════════════════════════════════════════

    /** 1. Search available rooms by category */
    private static void searchRooms() {
        System.out.println("\n+------------------------------------------+");
        System.out.println("|         SEARCH AVAILABLE ROOMS          |");
        System.out.println("+------------------------------------------+");
        System.out.println("  1. Standard   (Rs.4,000 / night)");
        System.out.println("  2. Deluxe     (Rs.7,500 / night)");
        System.out.println("  3. Suite      (Rs.12,500 / night)");
        System.out.println("  4. All rooms");

        int cat = readInt("Select category (1-4): ", 1, 4);
        System.out.println();

        if (cat == 4) {
            // Show every room
            List<Room> all = hotelService.getAllRooms();
            if (all.isEmpty()) {
                System.out.println("  [i]  No rooms in the system.");
            } else {
                System.out.printf("  %-6s %-10s %-14s %s%n", "Room#", "Category", "Price/Night", "Status");
                System.out.println("  " + "-".repeat(50));
                for (Room r : all) {
                    System.out.println("  " + r);
                }
            }
        } else {
            Room.Category category = switch (cat) {
                case 1 -> Room.Category.STANDARD;
                case 2 -> Room.Category.DELUXE;
                default -> Room.Category.SUITE;
            };
            List<Room> available = hotelService.searchAvailableRooms(category);
            if (available.isEmpty()) {
                System.out.println("  [i]  No available " + category.name() + " rooms at the moment.");
            } else {
                System.out.println("  Available " + category.name() + " rooms:\n");
                System.out.printf("  %-6s %-10s %-14s%n", "Room#", "Category", "Price/Night");
                System.out.println("  " + "-".repeat(35));
                for (Room r : available) {
                    System.out.printf("  %-6d %-10s Rs.%.2f%n",
                            r.getRoomNumber(), r.getCategory().name(), r.getPricePerNight());
                }
            }
        }
        pressEnterToContinue();
    }

    /** 2. Book a room */
    private static void bookRoom() {
        System.out.println("\n+------------------------------------------+");
        System.out.println("|              BOOK A ROOM                |");
        System.out.println("+------------------------------------------+");

        // Guest details
        String name  = readNonEmpty("  Guest Name  : ");
        String email = readNonEmpty("  Email       : ");
        String phone = readNonEmpty("  Phone       : ");
        Guest guest  = new Guest(name, email, phone);

        // Room selection — show all available rooms first
        System.out.println("\n  -- Available Rooms ---------------------------------");
        List<Room> all = hotelService.getAllRooms();
        boolean anyAvailable = false;
        for (Room r : all) {
            if (r.isAvailable()) {
                System.out.printf("  Room %-4d | %-8s | Rs.%.2f/night%n",
                        r.getRoomNumber(), r.getCategory().name(), r.getPricePerNight());
                anyAvailable = true;
            }
        }
        if (!anyAvailable) {
            System.out.println("  [i]  No rooms available for booking right now.");
            pressEnterToContinue();
            return;
        }
        System.out.println("  " + "-".repeat(48));

        int roomNumber = readInt("  Enter Room Number to book: ", 100, 400);

        // Dates
        LocalDate checkIn  = readDate("  Check-in date  (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("  Check-out date (yyyy-MM-dd): ");

        // Execute booking
        System.out.println();
        Reservation reservation = hotelService.bookRoom(guest, roomNumber, checkIn, checkOut);

        if (reservation != null) {
            System.out.println(reservation.toDetailedString());
        } else {
            System.out.println("\n  [FAILED] Booking could not be completed. Please review the details and try again.");
        }
        pressEnterToContinue();
    }

    /** 3. Cancel a reservation */
    private static void cancelReservation() {
        System.out.println("\n+------------------------------------------+");
        System.out.println("|           CANCEL RESERVATION            |");
        System.out.println("+------------------------------------------+");

        String bookingId = readNonEmpty("  Enter Booking ID (e.g. HR10001): ").toUpperCase();
        System.out.println();
        hotelService.cancelReservation(bookingId);
        pressEnterToContinue();
    }

    /** 4. View a single booking's details */
    private static void viewReservation() {
        System.out.println("\n+------------------------------------------+");
        System.out.println("|           VIEW BOOKING DETAILS          |");
        System.out.println("+------------------------------------------+");

        String bookingId  = readNonEmpty("  Enter Booking ID: ").toUpperCase();
        Reservation found = hotelService.findReservationById(bookingId);

        if (found == null) {
            System.out.println("\n  [!]  Reservation " + bookingId + " not found.");
        } else {
            System.out.println(found.toDetailedString());
        }
        pressEnterToContinue();
    }

    /** 5. View all reservations */
    private static void viewAllReservations() {
        System.out.println("\n+------------------------------------------+");
        System.out.println("|          ALL RESERVATION HISTORY        |");
        System.out.println("+------------------------------------------+");

        List<Reservation> all = hotelService.getAllReservations();
        if (all.isEmpty()) {
            System.out.println("  [i]  No reservations on record.");
        } else {
            System.out.printf("  %-10s %-20s %-6s %-12s %-12s %-10s %s%n",
                    "BookingID", "Guest", "Room", "Check-in", "Check-out", "Amount", "Payment");
            System.out.println("  " + "-".repeat(90));
            for (Reservation r : all) {
                System.out.printf("  %-10s %-20s %-6d %-12s %-12s Rs.%-9.2f %s%n",
                        r.getBookingId(),
                        r.getGuest().getName(),
                        r.getRoom().getRoomNumber(),
                        r.getCheckIn(),
                        r.getCheckOut(),
                        r.getTotalAmount(),
                        r.getPaymentStatus().name());
            }
        }
        pressEnterToContinue();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private static void printBanner() {
        System.out.println();
        System.out.println("  +======================================================+");
        System.out.println("  |       HOTEL RESERVATION SYSTEM                       |");
        System.out.println("  |       CodeAlpha Java Internship Project               |");
        System.out.println("  +======================================================+");
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println("\n  ================ MAIN MENU ================");
        System.out.println("    1.  Search Available Rooms");
        System.out.println("    2.  Book a Room");
        System.out.println("    3.  Cancel Reservation");
        System.out.println("    4.  View Booking Details");
        System.out.println("    5.  View All Reservations");
        System.out.println("    6.  Exit");
        System.out.println("  ===========================================");
    }

    /**
     * Reads an integer within [min, max] from stdin; re-prompts on invalid input.
     */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("  [!]  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [!]  Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Reads a non-empty trimmed string from stdin; re-prompts if blank.
     */
    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("  [!]  Input cannot be empty.");
        }
    }

    /**
     * Reads a date string in yyyy-MM-dd format; re-prompts on parse error.
     */
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(sc.nextLine().trim(), DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("  [!]  Invalid date format. Please use yyyy-MM-dd (e.g. 2026-07-15).");
            }
        }
    }

    private static void pressEnterToContinue() {
        System.out.print("\n  Press ENTER to return to the main menu...");
        sc.nextLine();
    }
}
