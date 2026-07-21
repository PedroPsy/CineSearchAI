package com.pedropsy.cinesearchai.exception;

/**
 * Raised when login credentials are invalid or missing.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}