package com.benchmark.pit.services.discount.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class DiscountException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public DiscountException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "discount";
    }

    public DiscountException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "discount";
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
