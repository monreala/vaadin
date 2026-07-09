package org.example.service;

/**
 * Thrown by {@link RentalService} when a business rule is violated. The message
 * is safe to show directly to the user (the presenter turns it into a Vaadin
 * notification).
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
