package com.benchmark.pit.services.tax.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class TaxException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public TaxException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "tax";
    }

    public TaxException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "tax";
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
