package com.benchmark.pit.workflow.state.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class StateException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public StateException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "state";
    }

    public StateException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "state";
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
