package com.benchmark.pit.analytics.metrics.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class MetricsException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public MetricsException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "metrics";
    }

    public MetricsException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "metrics";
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
