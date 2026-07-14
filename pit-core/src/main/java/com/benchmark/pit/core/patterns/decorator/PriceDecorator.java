package com.benchmark.pit.core.patterns.decorator;
import java.math.BigDecimal;
public abstract class PriceDecorator implements PriceComponent {
    protected final PriceComponent wrapped;
    protected PriceDecorator(PriceComponent wrapped) { this.wrapped = wrapped; }
}
