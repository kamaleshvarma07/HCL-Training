/** Shared validation for the exercise's simulated refund messages. */
final class PaymentRefunds {
    private PaymentRefunds() { }

    static String describe(Payment payment, double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > payment.getAmount()) {
            throw new IllegalArgumentException("Refund must be finite, positive, and no greater than the payment.");
        }
        return String.format("Simulated refund of $%.2f for %s; no money was moved.",
                amount, payment.getPaymentType());
    }
}
