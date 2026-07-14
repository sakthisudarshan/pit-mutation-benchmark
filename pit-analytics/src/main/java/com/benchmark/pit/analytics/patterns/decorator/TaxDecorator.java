package com.benchmark.pit.analytics.patterns.decorator;
import java.math.BigDecimal;
public final class TaxDecorator extends PriceDecorator {
    private final BigDecimal rate;
    public TaxDecorator(PriceComponent wrapped, BigDecimal rate) { super(wrapped); this.rate = rate; }
    @Override public BigDecimal cost() {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0) return wrapped.cost();
        return wrapped.cost().multiply(BigDecimal.ONE.add(rate));
    }
}
