package com.schoolfees;

/**
 * Custom functional interface for a fee discount rule.
 * Takes a fee amount (Double) and returns the discounted fee amount (Double).
 */
@FunctionalInterface
public interface DiscountRule {
    double applyDiscount(double currentFee);

    /**
     * Default method to safely clamp a discounted fee so it never goes below 0.0.
     */
    default double applySafely(double currentFee) {
        double discounted = applyDiscount(currentFee);
        return Math.max(0.0, discounted);
    }
}
