package com.wasac.billing.common.exception;

/** Thrown when a business rule or validation constraint is violated. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
