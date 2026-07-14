package com.benchmark.pit.workflow.patterns.chain;
public final class NotNullHandler extends ValidationHandler {
    @Override protected boolean doCheck(String value) { return value != null; }
}
