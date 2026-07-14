package com.benchmark.pit.domain.product.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class ProductException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public ProductException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "product";
    }

    public ProductException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "product";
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
