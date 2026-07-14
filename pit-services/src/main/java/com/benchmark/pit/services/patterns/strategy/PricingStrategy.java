package com.benchmark.pit.services.patterns.strategy;
import java.math.BigDecimal;
public interface PricingStrategy {
    BigDecimal apply(BigDecimal base);
    String name();
}
