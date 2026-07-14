package com.benchmark.pit.workflow.payment.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class PaymentException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public PaymentException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "payment";
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "payment";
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
