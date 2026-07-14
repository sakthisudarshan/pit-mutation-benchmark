package com.benchmark.pit.analytics.export.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ExportException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ExportException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "export";
    }

    public ExportException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "export";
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
