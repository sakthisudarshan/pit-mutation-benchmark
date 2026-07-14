package com.benchmark.pit.workflow.shipping.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ShippingException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ShippingException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "shipping";
    }

    public ShippingException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "shipping";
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
