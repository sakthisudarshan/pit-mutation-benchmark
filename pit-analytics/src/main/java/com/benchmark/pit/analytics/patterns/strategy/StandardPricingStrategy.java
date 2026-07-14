package com.benchmark.pit.analytics.patterns.strategy;
import java.math.BigDecimal;
public final class StandardPricingStrategy implements PricingStrategy {
    @Override public BigDecimal apply(BigDecimal base) {
        if (base == null) return BigDecimal.ZERO;
        return base.multiply(new BigDecimal("1.05"));
    }
    @Override public String name() { return "STANDARD"; }
}
