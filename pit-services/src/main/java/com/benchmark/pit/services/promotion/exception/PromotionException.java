package com.benchmark.pit.services.promotion.exception;

/**
 * Domain-specific exception for mutation-rich error handling.
 */
public class PromotionException extends RuntimeException {

    private final int errorCode;
    private final String domain;

    public PromotionException(String message) {
        super(message);
        this.errorCode = 1000;
        this.domain = "promotion";
    }

    public PromotionException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 2000;
        this.domain = "promotion";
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
