public class Main {
    public static void main(String[] args) {
        PaymentService service = new DemoPaymentService();

        // Each variable has the abstract type Payment; overridden methods resolve at runtime.
        Payment[] payments = {
                new Card("Ari", 48.50, "4242"),
                new UPI("Bea", 19.25, "bea@example"),
                new Cash("Chen", 7.00)
        };

        System.out.println("Payment hierarchy demo (simulated only)");
        for (Payment payment : payments) {
            service.pay(payment); // Runtime polymorphism and overridden subtype behavior.
        }

        System.out.println("Overloaded pay() demo");
        service.pay(payments[0], "ORDER-1001");

        System.out.println("Refundable interface demo");
        Refundable refundable = (Refundable) payments[1];
        System.out.println(refundable.refund(5.00));
    }
}
