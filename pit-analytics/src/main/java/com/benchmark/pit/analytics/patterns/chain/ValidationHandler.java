package com.benchmark.pit.analytics.patterns.chain;
public abstract class ValidationHandler {
    private ValidationHandler next;
    public ValidationHandler linkWith(ValidationHandler n) { this.next = n; return n; }
    public boolean check(String value) {
        if (!doCheck(value)) return false;
        if (next == null) return true;
        return next.check(value);
    }
    protected abstract boolean doCheck(String value);
}
