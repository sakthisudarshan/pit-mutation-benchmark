package com.benchmark.pit.domain.patterns.chain;
public final class NotEmptyHandler extends ValidationHandler {
    @Override protected boolean doCheck(String value) { return !value.isEmpty(); }
}
