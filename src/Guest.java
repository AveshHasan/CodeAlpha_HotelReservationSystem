package src;

/**
 * Represents a hotel guest with personal details.
 */
public class Guest {

    private final String name;
    private final String email;
    private final String phone;

    public Guest(String name, String email, String phone) {
        this.name  = name;
        this.email = email;
        this.phone = phone;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    // ── CSV Persistence ───────────────────────────────────────────────────────

    /**
     * Returns a pipe-delimited string for embedding inside a reservation CSV line.
     *   name|email|phone
     */
    public String toCsvToken() {
        return name + "|" + email + "|" + phone;
    }

    /**
     * Parses a pipe-delimited token back into a Guest.
     */
    public static Guest fromCsvToken(String token) {
        String[] parts = token.split("\\|");
        return new Guest(parts[0].trim(), parts[1].trim(), parts[2].trim());
    }

    @Override
    public String toString() {
        return String.format("Name: %-20s  Email: %-25s  Phone: %s", name, email, phone);
    }
}
