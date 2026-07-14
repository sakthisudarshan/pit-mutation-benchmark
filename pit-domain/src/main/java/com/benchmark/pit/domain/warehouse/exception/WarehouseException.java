package com.benchmark.pit.domain.warehouse.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class WarehouseException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public WarehouseException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "warehouse";
    }

    public WarehouseException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "warehouse";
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
