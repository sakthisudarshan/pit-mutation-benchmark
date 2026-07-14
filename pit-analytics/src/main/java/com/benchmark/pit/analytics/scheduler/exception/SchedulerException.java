package com.benchmark.pit.analytics.scheduler.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class SchedulerException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public SchedulerException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "scheduler";
    }

    public SchedulerException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "scheduler";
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
