package com.benchmark.pit.workflow.chain.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ChainException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ChainException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "chain";
    }

    public ChainException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "chain";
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
