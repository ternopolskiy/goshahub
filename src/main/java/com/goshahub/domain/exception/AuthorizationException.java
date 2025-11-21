package com.goshahub.domain.exception;

/**
 * Exception thrown when authorization fails.
 */
public class AuthorizationException extends RuntimeException {
    public AuthorizationException(String message) {
        super(message);
    }
}
