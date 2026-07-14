package com.benchmark.pit.core.validation.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ValidationException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ValidationException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "validation";
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "validation";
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
