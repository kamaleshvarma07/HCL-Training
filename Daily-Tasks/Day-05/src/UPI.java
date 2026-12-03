public class UPI extends Payment implements Refundable {
    private final String upiId;

    public UPI(String payer, double amount, String upiId) {
        super(payer, amount);
        if (upiId == null || !upiId.matches("[A-Za-z0-9._-]+@[A-Za-z0-9.-]+")) {
            throw new IllegalArgumentException("UPI ID must have a valid name@provider format.");
        }
        this.upiId = upiId;
    }

    @Override
    public String getPaymentType() {
        return "UPI";
    }

    @Override
    public String getPaymentDetails() {
        return "UPI ID " + upiId;
    }

    @Override
    public String refund(double amount) {
        return PaymentRefunds.describe(this, amount);
    }
}
