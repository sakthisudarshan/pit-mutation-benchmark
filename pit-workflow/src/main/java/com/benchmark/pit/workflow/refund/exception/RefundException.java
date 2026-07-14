package com.benchmark.pit.workflow.refund.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class RefundException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public RefundException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "refund";
    }

    public RefundException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "refund";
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
