package com.benchmark.pit.analytics.dashboard.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class DashboardException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public DashboardException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "dashboard";
    }

    public DashboardException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "dashboard";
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
