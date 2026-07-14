package com.benchmark.pit.core.authentication.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class AuthenticationException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public AuthenticationException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "authentication";
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "authentication";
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
