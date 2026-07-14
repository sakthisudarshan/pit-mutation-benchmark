package com.benchmark.pit.services.notification.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class NotificationException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public NotificationException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "notification";
    }

    public NotificationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "notification";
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
