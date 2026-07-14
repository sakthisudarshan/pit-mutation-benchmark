package com.benchmark.pit.core.currency.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class CurrencyException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public CurrencyException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "currency";
    }

    public CurrencyException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "currency";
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
