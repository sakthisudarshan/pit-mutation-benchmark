package com.benchmark.pit.analytics.patterns.strategy;
import java.math.BigDecimal;
public final class PricingContext {
    private PricingStrategy strategy;
    public PricingContext(PricingStrategy strategy) { this.strategy = strategy; }
    public void setStrategy(PricingStrategy strategy) { this.strategy = strategy; }
    public BigDecimal price(BigDecimal base) { return strategy.apply(base); }
    public String strategyName() { return strategy.name(); }
}
