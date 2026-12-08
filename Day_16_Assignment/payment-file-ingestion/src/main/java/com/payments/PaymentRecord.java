package com.payments;

/**
 * Represents one valid parsed payment row from the daily settlement CSV.
 */
public class PaymentRecord {
    private final String transactionId;
    private final String paymentMode;
    private final double amount;

    public PaymentRecord(String transactionId, String paymentMode, double amount) {
        this.transactionId = transactionId;
        this.paymentMode = paymentMode;
        this.amount = amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return String.format("%s | Mode: %-12s | Amount: %.2f", transactionId, paymentMode, amount);
    }
}
