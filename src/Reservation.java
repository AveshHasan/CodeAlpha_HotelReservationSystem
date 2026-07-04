package src;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a hotel reservation linking a Guest to a Room for a date range.
 * Tracks booking ID, payment status, and the total charged amount.
 */
public class Reservation {

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED
    }

    private final String        bookingId;
    private final Guest         guest;
    private final Room          room;
    private final LocalDate     checkIn;
    private final LocalDate     checkOut;
    private final double        totalAmount;
    private       PaymentStatus paymentStatus;

    public Reservation(String bookingId,
                       Guest guest,
                       Room room,
                       LocalDate checkIn,
                       LocalDate checkOut,
                       PaymentStatus paymentStatus) {
        this.bookingId     = bookingId;
        this.guest         = guest;
        this.room          = room;
        this.checkIn       = checkIn;
        this.checkOut      = checkOut;
        this.paymentStatus = paymentStatus;
        long nights        = ChronoUnit.DAYS.between(checkIn, checkOut);
        this.totalAmount   = nights * room.getPricePerNight();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String        getBookingId()     { return bookingId; }
    public Guest         getGuest()         { return guest; }
    public Room          getRoom()          { return room; }
    public LocalDate     getCheckIn()       { return checkIn; }
    public LocalDate     getCheckOut()      { return checkOut; }
    public double        getTotalAmount()   { return totalAmount; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // ── Persistence ───────────────────────────────────────────────────────────

    /**
     * CSV format:
     *  bookingId,guestToken,roomNumber,checkIn,checkOut,paymentStatus
     */
    public String toCsvLine() {
        return bookingId + ","
                + guest.toCsvToken() + ","
                + room.getRoomNumber() + ","
                + checkIn.toString() + ","
                + checkOut.toString() + ","
                + paymentStatus.name();
    }

    // ── Display ───────────────────────────────────────────────────────────────

    public String toDetailedString() {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return "\n" +
               "+==================================================+\n" +
               "|          BOOKING CONFIRMATION                    |\n" +
               "+==================================================+\n" +
               String.format("|  Booking ID     : %-30s |%n", bookingId) +
               String.format("|  Guest Name     : %-30s |%n", guest.getName()) +
               String.format("|  Email          : %-30s |%n", guest.getEmail()) +
               String.format("|  Phone          : %-30s |%n", guest.getPhone()) +
               String.format("|  Room No.       : %-30s |%n", room.getRoomNumber() + " (" + room.getCategory().name() + ")") +
               String.format("|  Check-in       : %-30s |%n", checkIn.toString()) +
               String.format("|  Check-out      : %-30s |%n", checkOut.toString()) +
               String.format("|  Nights         : %-30s |%n", nights) +
               String.format("|  Total Amount   : %-30s |%n", String.format("Rs.%.2f", totalAmount)) +
               String.format("|  Payment Status : %-30s |%n", paymentStatus.name()) +
               "+==================================================+";
    }

    @Override
    public String toString() {
        return String.format("[%s] %-20s | Room %d | %s -> %s | Rs.%.2f | %s",
                bookingId,
                guest.getName(),
                room.getRoomNumber(),
                checkIn,
                checkOut,
                totalAmount,
                paymentStatus.name());
    }
}
