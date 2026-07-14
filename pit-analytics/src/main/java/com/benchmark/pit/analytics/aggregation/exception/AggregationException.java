package com.benchmark.pit.analytics.aggregation.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class AggregationException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public AggregationException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "aggregation";
    }

    public AggregationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "aggregation";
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
