package com.benchmark.pit.analytics.patterns.strategy;
import java.math.BigDecimal;
public final class DiscountPricingStrategy implements PricingStrategy {
    private final int percent;
    public DiscountPricingStrategy(int percent) { this.percent = percent; }
    @Override public BigDecimal apply(BigDecimal base) {
        if (base == null) return BigDecimal.ZERO;
        if (percent < 0 || percent > 100) return base;
        return base.multiply(BigDecimal.valueOf(100 - percent))
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
    }
    @Override public String name() { return "DISCOUNT"; }
}
