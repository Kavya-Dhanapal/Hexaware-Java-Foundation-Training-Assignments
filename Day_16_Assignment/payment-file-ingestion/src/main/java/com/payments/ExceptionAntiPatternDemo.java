package com.payments;

/**
 * Task 4: Demonstrates removing two common exception handling anti-patterns:
 * 1) Swallowed exception (empty catch block)
 * 2) Catching generic Exception too broadly
 */
public class ExceptionAntiPatternDemo {

    // BEFORE (Anti-patterns - DO NOT USE):
    // public double badParseAmount(String raw) {
    //     try {
    //         return Double.parseDouble(raw);
    //     } catch (Exception e) { // Anti-pattern 1: catching broad Exception (hides bugs like NullPointerException)
    //         // Anti-pattern 2: swallowed exception! No log, no rethrow, silent failure.
    //     }
    //     return 0.0;
    // }

    // AFTER (Clean, beginner-friendly best practice):
    public double safeParseAmount(String raw) throws InvalidAmountException {
        if (raw == null || raw.isBlank()) {
            throw new InvalidAmountException("Amount is missing or blank");
        }
        try {
            double amount = Double.parseDouble(raw.trim());
            if (amount <= 0) {
                throw new InvalidAmountException("Amount must be greater than zero: " + amount);
            }
            return amount;
        } catch (NumberFormatException nfe) {
            // Catch specific exception and chain the original NumberFormatException as the cause!
            throw new InvalidAmountException("Non-numeric amount: '" + raw + "'", nfe);
        }
    }
}
