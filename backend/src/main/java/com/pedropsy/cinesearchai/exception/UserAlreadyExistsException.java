package com.pedropsy.cinesearchai.exception;

/**
 * Raised when a registration attempts to reuse an existing email.
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}