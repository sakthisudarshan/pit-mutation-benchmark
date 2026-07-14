package com.benchmark.pit.domain.patterns.strategy;
import java.math.BigDecimal;
public interface PricingStrategy {
    BigDecimal apply(BigDecimal base);
    String name();
}
