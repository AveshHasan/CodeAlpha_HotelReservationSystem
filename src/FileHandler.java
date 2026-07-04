package src;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles all File I/O operations for the Hotel Reservation System.
 * Reads and writes room inventory and reservation records to flat CSV files.
 */
public class FileHandler {

    private static final String DATA_DIR          = "data";
    private static final String ROOMS_FILE        = DATA_DIR + File.separator + "rooms.txt";
    private static final String RESERVATIONS_FILE = DATA_DIR + File.separator + "reservations.txt";

    public FileHandler() {
        // Ensure the data directory exists
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ROOMS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Writes the full list of rooms to rooms.txt (overwrites existing file).
     */
    public void saveRooms(List<Room> rooms) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            pw.println("# roomNumber,category,pricePerNight,available");
            for (Room r : rooms) {
                pw.println(r.toCsvLine());
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error writing rooms: " + e.getMessage());
        }
    }

    /**
     * Loads rooms from rooms.txt.  Returns an empty list if the file does not exist.
     */
    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) return rooms;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try {
                    rooms.add(Room.fromCsvLine(line));
                } catch (Exception e) {
                    System.err.println("[FileHandler] Skipping malformed room line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error reading rooms: " + e.getMessage());
        }
        return rooms;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // RESERVATIONS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Appends a single reservation record to reservations.txt.
     */
    public void appendReservation(Reservation reservation) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RESERVATIONS_FILE, true))) {
            pw.println(reservation.toCsvLine());
        } catch (IOException e) {
            System.err.println("[FileHandler] Error appending reservation: " + e.getMessage());
        }
    }

    /**
     * Rewrites the entire reservations.txt with the provided list.
     * Used when a reservation is cancelled (so we can omit it).
     */
    public void saveAllReservations(List<Reservation> reservations) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RESERVATIONS_FILE))) {
            pw.println("# bookingId,guest(name|email|phone),roomNumber,checkIn,checkOut,paymentStatus");
            for (Reservation r : reservations) {
                pw.println(r.toCsvLine());
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error saving reservations: " + e.getMessage());
        }
    }

    /**
     * Loads all reservations from reservations.txt.
     * Requires a map of roomNumber → Room to re-link room objects.
     */
    public List<Reservation> loadReservations(Map<Integer, Room> roomMap) {
        List<Reservation> reservations = new ArrayList<>();
        File file = new File(RESERVATIONS_FILE);
        if (!file.exists()) return reservations;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try {
                    // Format: bookingId,name|email|phone,roomNumber,checkIn,checkOut,paymentStatus
                    //
                    // Because guest name could theoretically contain commas we split carefully.
                    // Fields: [0]=bookingId, [1]=guestToken, [2]=roomNumber,
                    //         [3]=checkIn, [4]=checkOut, [5]=paymentStatus
                    String[] parts = line.split(",", 6);
                    String         bookingId     = parts[0].trim();
                    Guest          guest         = Guest.fromCsvToken(parts[1].trim());
                    int            roomNumber    = Integer.parseInt(parts[2].trim());
                    LocalDate      checkIn       = LocalDate.parse(parts[3].trim());
                    LocalDate      checkOut      = LocalDate.parse(parts[4].trim());
                    Reservation.PaymentStatus ps =
                            Reservation.PaymentStatus.valueOf(parts[5].trim());

                    Room room = roomMap.get(roomNumber);
                    if (room == null) {
                        System.err.println("[FileHandler] Room " + roomNumber
                                + " not found in map; skipping reservation " + bookingId);
                        continue;
                    }
                    reservations.add(new Reservation(bookingId, guest, room, checkIn, checkOut, ps));
                } catch (Exception e) {
                    System.err.println("[FileHandler] Skipping malformed reservation line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error reading reservations: " + e.getMessage());
        }
        return reservations;
    }
}
