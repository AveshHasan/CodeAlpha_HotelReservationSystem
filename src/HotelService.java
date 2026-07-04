package src;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business-logic layer for the Hotel Reservation System.
 * Handles room search, booking, cancellation, and payment orchestration.
 * Persists state through {@link FileHandler}.
 */
public class HotelService {

    private final List<Room>        rooms;
    private final List<Reservation> reservations;
    private final FileHandler       fileHandler;
    private final PaymentSimulator  paymentSimulator;

    /** Prefix used for auto-generated booking IDs (e.g. HR10001). */
    private static final String BOOKING_PREFIX = "HR";
    private static final int    BASE_ID        = 10001;

    public HotelService() {
        this.fileHandler      = new FileHandler();
        this.paymentSimulator = new PaymentSimulator();
        this.rooms            = new ArrayList<>(fileHandler.loadRooms());

        // Seed default room inventory if the data file was empty / missing
        if (rooms.isEmpty()) {
            seedRooms();
            fileHandler.saveRooms(rooms);
        }

        // Build roomNumber → Room map for reservation deserialization
        Map<Integer, Room> roomMap = rooms.stream()
                .collect(Collectors.toMap(Room::getRoomNumber, r -> r));
        this.reservations = new ArrayList<>(fileHandler.loadReservations(roomMap));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PUBLIC API
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Returns all rooms in the given category that are currently available.
     */
    public List<Room> searchAvailableRooms(Room.Category category) {
        return rooms.stream()
                .filter(r -> r.getCategory() == category && r.isAvailable())
                .sorted(Comparator.comparingInt(Room::getRoomNumber))
                .collect(Collectors.toList());
    }

    /**
     * Returns all rooms regardless of availability.
     */
    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }

    /**
     * Books a room for the specified guest and date range.
     *
     * @param guest    Guest making the booking.
     * @param roomNumber Target room number.
     * @param checkIn  Check-in date.
     * @param checkOut Check-out date.
     * @return The created {@link Reservation}, or {@code null} if booking failed.
     */
    public Reservation bookRoom(Guest guest, int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        // ── Validate dates ────────────────────────────────────────────────────
        if (!checkIn.isBefore(checkOut)) {
            System.out.println("  [!]  Check-out date must be after check-in date.");
            return null;
        }
        if (checkIn.isBefore(LocalDate.now())) {
            System.out.println("  [!]  Check-in date cannot be in the past.");
            return null;
        }

        // ── Find room ─────────────────────────────────────────────────────────
        Room room = findRoomByNumber(roomNumber);
        if (room == null) {
            System.out.println("  [!]  Room " + roomNumber + " does not exist.");
            return null;
        }
        if (!room.isAvailable()) {
            System.out.println("  [!]  Room " + roomNumber + " is not available.");
            return null;
        }

        // ── Simulate payment ──────────────────────────────────────────────────
        long   nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double amount = nights * room.getPricePerNight();
        boolean paid  = paymentSimulator.processPayment(guest.getName(), amount);

        Reservation.PaymentStatus status =
                paid ? Reservation.PaymentStatus.SUCCESS : Reservation.PaymentStatus.FAILED;

        // ── Create reservation ─────────────────────────────────────────────────
        String bookingId = generateBookingId();
        Reservation reservation = new Reservation(bookingId, guest, room, checkIn, checkOut, status);

        if (paid) {
            // Mark the room as unavailable and persist everything
            room.setAvailable(false);
            reservations.add(reservation);
            fileHandler.saveRooms(rooms);
            fileHandler.appendReservation(reservation);
        }

        return reservation;
    }

    /**
     * Cancels an existing reservation by booking ID.
     *
     * @param bookingId The ID of the reservation to cancel.
     * @return {@code true} if the reservation was found and cancelled.
     */
    public boolean cancelReservation(String bookingId) {
        Optional<Reservation> opt = reservations.stream()
                .filter(r -> r.getBookingId().equalsIgnoreCase(bookingId))
                .findFirst();

        if (opt.isEmpty()) {
            System.out.println("  [!]  Reservation " + bookingId + " not found.");
            return false;
        }

        Reservation reservation = opt.get();

        // Issue refund only if original payment was successful
        if (reservation.getPaymentStatus() == Reservation.PaymentStatus.SUCCESS) {
            paymentSimulator.processRefund(reservation.getGuest().getName(),
                    reservation.getTotalAmount());
        }

        // Free up the room
        reservation.getRoom().setAvailable(true);

        // Remove from in-memory list and re-persist
        reservations.remove(reservation);
        fileHandler.saveRooms(rooms);
        fileHandler.saveAllReservations(reservations);

        System.out.println("  [OK] Reservation " + bookingId + " cancelled successfully.");
        return true;
    }

    /**
     * Finds a reservation by booking ID.
     */
    public Reservation findReservationById(String bookingId) {
        return reservations.stream()
                .filter(r -> r.getBookingId().equalsIgnoreCase(bookingId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns all reservations sorted by booking ID.
     */
    public List<Reservation> getAllReservations() {
        return reservations.stream()
                .sorted(Comparator.comparing(Reservation::getBookingId))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private Room findRoomByNumber(int roomNumber) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst()
                .orElse(null);
    }

    private String generateBookingId() {
        return BOOKING_PREFIX + (BASE_ID + reservations.size());
    }

    /**
     * Seeds the default room inventory used when no rooms.txt exists.
     *
     * Room layout:
     *  101-105  →  Standard   ($50/night)
     *  201-205  →  Deluxe     ($90/night)
     *  301-304  →  Suite      ($150/night)
     */
    private void seedRooms() {
        // Standard rooms
        for (int i = 101; i <= 105; i++) {
            rooms.add(new Room(i, Room.Category.STANDARD, 4000.0, true));
        }
        // Deluxe rooms
        for (int i = 201; i <= 205; i++) {
            rooms.add(new Room(i, Room.Category.DELUXE, 7500.0, true));
        }
        // Suite rooms
        for (int i = 301; i <= 304; i++) {
            rooms.add(new Room(i, Room.Category.SUITE, 12500.0, true));
        }
    }
}
