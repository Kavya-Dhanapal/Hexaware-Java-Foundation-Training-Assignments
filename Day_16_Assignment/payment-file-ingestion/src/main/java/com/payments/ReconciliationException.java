package com.payments;

/**
 * Checked exception thrown when a payment record fails settlement/reconciliation checks.
 */
public class ReconciliationException extends PaymentException {
    public ReconciliationException(String message) {
        super(message);
    }

    public ReconciliationException(String message, Throwable cause) {
        super(message, cause);
    }
}
