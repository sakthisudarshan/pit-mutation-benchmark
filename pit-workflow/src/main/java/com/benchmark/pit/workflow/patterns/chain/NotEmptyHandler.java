package com.benchmark.pit.workflow.patterns.chain;
public final class NotEmptyHandler extends ValidationHandler {
    @Override protected boolean doCheck(String value) { return !value.isEmpty(); }
}
