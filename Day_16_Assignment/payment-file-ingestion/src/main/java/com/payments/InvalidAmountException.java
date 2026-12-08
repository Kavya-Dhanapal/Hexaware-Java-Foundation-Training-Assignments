package com.payments;

/**
 * Custom checked exception for invalid or non-numeric payment amounts.
 * Extends ValidationException to form a clean hierarchy:
 * PaymentException -> ValidationException -> InvalidAmountException
 */
public class InvalidAmountException extends ValidationException {
    public InvalidAmountException(String message) {
        super(message);
    }

    public InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}
