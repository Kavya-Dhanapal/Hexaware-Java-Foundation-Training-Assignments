package com.payments;

/**
 * Base checked exception for all payment ingestion and processing errors.
 */
public class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}
