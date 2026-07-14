package com.benchmark.pit.analytics.audit.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class AuditException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public AuditException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "audit";
    }

    public AuditException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "audit";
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
