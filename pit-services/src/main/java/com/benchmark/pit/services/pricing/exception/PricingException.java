package com.benchmark.pit.services.pricing.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class PricingException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public PricingException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "pricing";
    }

    public PricingException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "pricing";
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
