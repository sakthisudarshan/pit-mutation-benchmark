package com.benchmark.pit.analytics.reporting.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ReportingException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ReportingException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "reporting";
    }

    public ReportingException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "reporting";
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
