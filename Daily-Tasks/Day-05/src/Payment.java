import java.util.Objects;

/** Base type for a payment demonstration; it does not process real payments. */
public abstract class Payment {
    private final String payer;
    private final double amount;

    protected Payment(String payer, double amount) {
        this.payer = Objects.requireNonNull(payer, "payer").trim();
        if (this.payer.isEmpty()) {
            throw new IllegalArgumentException("Payer name must not be blank.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be a finite value greater than zero.");
        }
        this.amount = amount;
    }

    public final String getPayer() {
        return payer;
    }

    public final double getAmount() {
        return amount;
    }

    public abstract String getPaymentType();

    public abstract String getPaymentDetails();
}
