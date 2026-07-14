package com.benchmark.pit.services.patterns.strategy;
import java.math.BigDecimal;
public final class PremiumPricingStrategy implements PricingStrategy {
    @Override public BigDecimal apply(BigDecimal base) {
        if (base == null) return BigDecimal.ZERO;
        return base.multiply(new BigDecimal("1.25"));
    }
    @Override public String name() { return "PREMIUM"; }
}
