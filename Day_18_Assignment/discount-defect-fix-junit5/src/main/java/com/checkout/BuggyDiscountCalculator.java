package com.checkout;

/**
 * BEFORE FIX (preserved for reference so you can compare the defect):
 * Bug: When both a coupon and a loyalty reward are provided, the discount was
 * applied twice (stacking them instead of applying only the single best discount).
 */
public class BuggyDiscountCalculator {

    private static final double MAX_DISCOUNT_CAP = 50.00;

    public double calculatePayable(double cartTotal, double couponPercent, double loyaltyPercent) {
        if (cartTotal <= 0) {
            throw new IllegalArgumentException("Cart total must be positive");
        }
        if (couponPercent < 0 || loyaltyPercent < 0) {
            throw new IllegalArgumentException("Discount percentages cannot be negative");
        }

        // DEFECT: Adds couponPercent + loyaltyPercent together (applying discounts twice!)
        double combinedPercent = couponPercent + loyaltyPercent;
        double discountAmount = cartTotal * (combinedPercent / 100.0);

        if (discountAmount > MAX_DISCOUNT_CAP) {
            discountAmount = MAX_DISCOUNT_CAP;
        }
        return cartTotal - discountAmount;
    }
}
