package com.benchmark.pit.analytics.patterns.chain;
public final class LengthHandler extends ValidationHandler {
    @Override protected boolean doCheck(String value) { return value.length() >= 3 && value.length() <= 64; }
}
