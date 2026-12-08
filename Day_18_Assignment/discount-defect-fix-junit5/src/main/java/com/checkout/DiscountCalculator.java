package com.checkout;

/**
 * FIXED DiscountCalculator:
 * Business Rule:
 * - A customer can enter both a coupon and a loyalty reward, but discounts must NOT stack (no double discount).
 * - Only the higher single discount percentage applies.
 * - Maximum discount amount is capped at $50.00.
 */
public class DiscountCalculator {

    public static final double MAX_DISCOUNT_CAP = 50.00;

    public double calculatePayable(double cartTotal, double couponPercent, double loyaltyPercent) {
        if (cartTotal <= 0) {
            throw new IllegalArgumentException("Cart total must be positive");
        }
        if (couponPercent < 0 || couponPercent > 100 || loyaltyPercent < 0 || loyaltyPercent > 100) {
            throw new IllegalArgumentException("Discount percentages must be between 0 and 100");
        }

        // FIX: Pick the single best discount rather than applying both coupon and loyalty discounts
        double effectivePercent = Math.max(couponPercent, loyaltyPercent);
        double discountAmount = cartTotal * (effectivePercent / 100.0);

        // Enforce maximum discount cap ($50.00)
        if (discountAmount > MAX_DISCOUNT_CAP) {
            discountAmount = MAX_DISCOUNT_CAP;
        }

        return Math.round((cartTotal - discountAmount) * 100.0) / 100.0;
    }
}
