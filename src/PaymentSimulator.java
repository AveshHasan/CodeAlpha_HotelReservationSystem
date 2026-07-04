package src;

import java.util.Random;

/**
 * Simulates a payment gateway for hotel bookings.
 * In a real system this would integrate with a payment provider (Stripe, PayPal, etc.).
 * Here it uses a random success/failure outcome to mimic real-world behaviour.
 */
public class PaymentSimulator {

    /** Success probability (90 % success rate to make demos realistic). */
    private static final double SUCCESS_RATE = 0.90;

    private final Random random;

    public PaymentSimulator() {
        this.random = new Random();
    }

    /**
     * Processes a simulated payment for the given amount.
     *
     * @param guestName  Name of the guest (used for logging).
     * @param amount     Total amount to charge in USD.
     * @return {@code true} if the payment succeeded, {@code false} otherwise.
     */
    public boolean processPayment(String guestName, double amount) {
        System.out.println("\n  [Processing] Payment of Rs." + String.format("%.2f", amount)
                + " for " + guestName + " ...");

        // Simulate network latency
        try { Thread.sleep(1200); } catch (InterruptedException ignored) {}

        boolean success = random.nextDouble() < SUCCESS_RATE;

        if (success) {
            System.out.println("  [SUCCESS] Payment of Rs." + String.format("%.2f", amount) + " SUCCESSFUL!");
        } else {
            System.out.println("  [FAILED]  Payment FAILED! Please try again or use a different payment method.");
        }
        return success;
    }

    /**
     * Issues a refund for a cancelled reservation.
     *
     * @param guestName Name of the guest.
     * @param amount    Amount to refund.
     * @return {@code true} always (refunds never fail in this simulation).
     */
    public boolean processRefund(String guestName, double amount) {
        System.out.println("\n  [Processing] Refund of Rs." + String.format("%.2f", amount)
                + " to " + guestName + " ...");

        try { Thread.sleep(800); } catch (InterruptedException ignored) {}

        System.out.println("  [SUCCESS] Refund of Rs." + String.format("%.2f", amount) + " issued successfully.");
        return true;
    }
}
