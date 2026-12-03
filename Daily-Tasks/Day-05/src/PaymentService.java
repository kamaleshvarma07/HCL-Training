/** Abstraction consumed by the demo; implementations can be swapped without type checks. */
public interface PaymentService {
    void pay(Payment payment);

    void pay(Payment payment, String reference);
}
