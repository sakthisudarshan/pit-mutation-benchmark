package com.benchmark.pit.analytics.patterns.decorator;
import java.math.BigDecimal;
public abstract class PriceDecorator implements PriceComponent {
    protected final PriceComponent wrapped;
    protected PriceDecorator(PriceComponent wrapped) { this.wrapped = wrapped; }
}
