import java.util.Objects;

/** Prints simulated payment requests; it never contacts a payment provider. */
public class DemoPaymentService implements PaymentService {
    @Override
    public void pay(Payment payment) {
        Objects.requireNonNull(payment, "payment");
        System.out.printf("Simulated %s payment: %s pays $%.2f using %s.%n",
                payment.getPaymentType(), payment.getPayer(), payment.getAmount(),
                payment.getPaymentDetails());
    }

    /** Overload: adds a caller-supplied reference to the same simulated operation. */
    @Override
    public void pay(Payment payment, String reference) {
        Objects.requireNonNull(payment, "payment");
        String cleanReference = Objects.requireNonNull(reference, "reference").trim();
        if (cleanReference.isEmpty()) {
            throw new IllegalArgumentException("Reference must not be blank.");
        }
        System.out.printf("Reference %s: ", cleanReference);
        pay(payment);
    }
}
