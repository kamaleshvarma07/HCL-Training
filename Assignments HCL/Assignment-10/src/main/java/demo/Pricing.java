package demo;

interface Discount {
    int savings(int cents);
}

class TenPercent implements Discount {
    public int savings(int cents) {
        return cents / 10;
    }
}

class FixedCoupon implements Discount {
    public int savings(int cents) {
        return Math.min(500, cents);
    }
}

record Pricing(Discount discount) {
    int total(int cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Negative price");
        }
        return cents - discount.savings(cents);
    }
}
