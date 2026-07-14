package com.benchmark.pit.domain.employee.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class EmployeeException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public EmployeeException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "employee";
    }

    public EmployeeException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "employee";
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
