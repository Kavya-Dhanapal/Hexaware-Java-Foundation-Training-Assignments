package com.payments;

/**
 * Checked exception thrown when an input row fails field validation.
 */
public class ValidationException extends PaymentException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
