package com.benchmark.pit.analytics.patterns.decorator;
import java.math.BigDecimal;
public final class BasePrice implements PriceComponent {
    private final BigDecimal value;
    public BasePrice(BigDecimal value) { this.value = value == null ? BigDecimal.ZERO : value; }
    @Override public BigDecimal cost() { return value; }
}
