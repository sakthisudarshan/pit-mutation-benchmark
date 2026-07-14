package com.benchmark.pit.services.order.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class OrderException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public OrderException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "order";
    }

    public OrderException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "order";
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
