package src;

/**
 * Represents a hotel room with its attributes.
 * Stores room number, category, price per night, and availability status.
 */
public class Room {

    public enum Category {
        STANDARD, DELUXE, SUITE;

        public static Category fromString(String s) {
            switch (s.trim().toUpperCase()) {
                case "STANDARD": return STANDARD;
                case "DELUXE":   return DELUXE;
                case "SUITE":    return SUITE;
                default: throw new IllegalArgumentException("Unknown category: " + s);
            }
        }

        public double defaultPrice() {
            switch (this) {
                case STANDARD: return 4000.0;
                case DELUXE:   return 7500.0;
                case SUITE:    return 12500.0;
                default:       return 0.0;
            }
        }
    }

    private final int    roomNumber;
    private final Category category;
    private final double pricePerNight;
    private boolean      available;

    public Room(int roomNumber, Category category, double pricePerNight, boolean available) {
        this.roomNumber    = roomNumber;
        this.category      = category;
        this.pricePerNight = pricePerNight;
        this.available     = available;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int      getRoomNumber()    { return roomNumber; }
    public Category getCategory()      { return category; }
    public double   getPricePerNight() { return pricePerNight; }
    public boolean  isAvailable()      { return available; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setAvailable(boolean available) { this.available = available; }

    // ── Utility ──────────────────────────────────────────────────────────────

    /**
     * Returns a CSV line suitable for writing to rooms.txt:
     *   roomNumber,CATEGORY,pricePerNight,available
     */
    public String toCsvLine() {
        return roomNumber + "," + category.name() + "," + pricePerNight + "," + available;
    }

    /**
     * Parses a CSV line from rooms.txt back into a Room object.
     */
    public static Room fromCsvLine(String line) {
        String[] parts = line.split(",");
        int    roomNumber    = Integer.parseInt(parts[0].trim());
        Category category    = Category.fromString(parts[1].trim());
        double pricePerNight = Double.parseDouble(parts[2].trim());
        boolean available    = Boolean.parseBoolean(parts[3].trim());
        return new Room(roomNumber, category, pricePerNight, available);
    }

    @Override
    public String toString() {
        return String.format("Room %-4d | %-8s | Rs.%.2f/night | %s",
                roomNumber,
                category.name(),
                pricePerNight,
                available ? "Available" : "Booked");
    }
}
