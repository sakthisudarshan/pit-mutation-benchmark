package com.benchmark.pit.core.utility.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class UtilityException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public UtilityException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "utility";
    }

    public UtilityException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "utility";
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
