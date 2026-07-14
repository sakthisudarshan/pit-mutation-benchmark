package com.benchmark.pit.workflow.command.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class CommandException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public CommandException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "command";
    }

    public CommandException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "command";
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
