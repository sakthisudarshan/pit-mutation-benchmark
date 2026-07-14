package com.benchmark.pit.workflow.patterns.strategy;
import java.math.BigDecimal;
public interface PricingStrategy {
    BigDecimal apply(BigDecimal base);
    String name();
}
