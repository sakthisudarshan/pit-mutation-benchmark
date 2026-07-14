package com.benchmark.pit.core.patterns.strategy;
import java.math.BigDecimal;
public interface PricingStrategy {
    BigDecimal apply(BigDecimal base);
    String name();
}
