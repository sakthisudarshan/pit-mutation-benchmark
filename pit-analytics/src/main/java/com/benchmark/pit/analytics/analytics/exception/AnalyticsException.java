package com.benchmark.pit.analytics.analytics.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class AnalyticsException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public AnalyticsException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "analytics";
    }

    public AnalyticsException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "analytics";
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
