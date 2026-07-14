package com.benchmark.pit.domain.customer.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class CustomerException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public CustomerException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "customer";
    }

    public CustomerException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "customer";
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
