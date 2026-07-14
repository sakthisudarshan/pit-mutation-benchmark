package com.benchmark.pit.core.enums;

/**
 * Status enumeration for the authentication domain.
 */
public enum AuthenticationStatus {
    PENDING,
    ACTIVE,
    SUSPENDED,
    COMPLETED,
    CANCELLED,
    FAILED,
    UNKNOWN;

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == FAILED;
    }

    public boolean isActive() {
        return this == ACTIVE || this == PENDING;
    }

    public AuthenticationStatus next() {
        return switch (this) {
            case PENDING -> ACTIVE;
            case ACTIVE -> COMPLETED;
            case SUSPENDED -> ACTIVE;
            case COMPLETED -> COMPLETED;
            case CANCELLED -> CANCELLED;
            case FAILED -> PENDING;
            case UNKNOWN -> PENDING;
        };
    }

    public int priority() {
        return switch (this) {
            case FAILED -> 0;
            case CANCELLED -> 1;
            case PENDING -> 2;
            case SUSPENDED -> 3;
            case ACTIVE -> 4;
            case COMPLETED -> 5;
            case UNKNOWN -> -1;
        };
    }
}
