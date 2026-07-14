package com.benchmark.pit.analytics.patterns.chain;
public final class NotNullHandler extends ValidationHandler {
    @Override protected boolean doCheck(String value) { return value != null; }
}
