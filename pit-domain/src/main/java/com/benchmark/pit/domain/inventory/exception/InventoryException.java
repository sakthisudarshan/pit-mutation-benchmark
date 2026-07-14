package com.benchmark.pit.domain.inventory.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class InventoryException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public InventoryException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "inventory";
    }

    public InventoryException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "inventory";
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
