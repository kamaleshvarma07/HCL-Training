public class Cash extends Payment implements Refundable {
    public Cash(String payer, double amount) {
        super(payer, amount);
    }

    @Override
    public String getPaymentType() {
        return "Cash";
    }

    @Override
    public String getPaymentDetails() {
        return "cash at the counter";
    }

    @Override
    public String refund(double amount) {
        return PaymentRefunds.describe(this, amount);
    }
}
