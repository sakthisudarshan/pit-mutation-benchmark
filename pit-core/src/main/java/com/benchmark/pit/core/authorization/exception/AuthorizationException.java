package com.benchmark.pit.core.authorization.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class AuthorizationException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public AuthorizationException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "authorization";
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "authorization";
    }

    public int getErrorCode() {
        return errorCode;
    }

    public String getDomain() {
        return domain;
    }

    public boolean isRecoverable() {
        return errorCode < 2000;
    }
}
