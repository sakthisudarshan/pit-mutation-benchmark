package com.benchmark.pit.analytics.patterns.strategy;
import java.math.BigDecimal;
public interface PricingStrategy {
    BigDecimal apply(BigDecimal base);
    String name();
}
