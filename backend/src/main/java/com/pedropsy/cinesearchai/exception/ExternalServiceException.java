package com.pedropsy.cinesearchai.exception;

/**
 * Signals failures when the external movie provider cannot be reached or returns invalid data.
 */
public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
