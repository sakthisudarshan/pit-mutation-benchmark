package com.benchmark.pit.analytics.workflow.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class WorkflowException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public WorkflowException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "workflow";
    }

    public WorkflowException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "workflow";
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
