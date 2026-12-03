public class Card extends Payment implements Refundable {
    private final String lastFourDigits;

    public Card(String payer, double amount, String lastFourDigits) {
        super(payer, amount);
        if (lastFourDigits == null || !lastFourDigits.matches("\\d{4}")) {
            throw new IllegalArgumentException("Card identifier must contain exactly four digits.");
        }
        this.lastFourDigits = lastFourDigits;
    }

    @Override
    public String getPaymentType() {
        return "Card";
    }

    @Override
    public String getPaymentDetails() {
        return "card ending in " + lastFourDigits;
    }

    @Override
    public String refund(double amount) {
        return PaymentRefunds.describe(this, amount);
    }
}
