package com.benchmark.pit.analytics.patterns.strategy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PricingStrategyTest {
    @Test
    void standardStrategyAppliesMarkup() {
        PricingContext ctx = new PricingContext(new StandardPricingStrategy());
        assertEquals(0, new BigDecimal("105.00").compareTo(ctx.price(new BigDecimal("100"))));
    }

    @Test
    void premiumStrategyAppliesHigherMarkup() {
        PricingContext ctx = new PricingContext(new PremiumPricingStrategy());
        assertEquals(0, new BigDecimal("125.00").compareTo(ctx.price(new BigDecimal("100"))));
    }

    @Test
    void discountStrategyReducesPrice() {
        PricingContext ctx = new PricingContext(new DiscountPricingStrategy(10));
        assertEquals(0, new BigDecimal("90.00").compareTo(ctx.price(new BigDecimal("100"))));
    }

    @Test
    void nullBaseReturnsZero() {
        assertEquals(BigDecimal.ZERO, new StandardPricingStrategy().apply(null));
    }

    @ParameterizedTest
    @CsvSource({"100, 0, 100.00", "100, 50, 50.00"})
    void discountParameterized(String base, int pct, String expected) {
        DiscountPricingStrategy strategy = new DiscountPricingStrategy(pct);
        assertEquals(0, new BigDecimal(expected).compareTo(strategy.apply(new BigDecimal(base))));
    }

    @Test
    void contextSwitchStrategy() {
        PricingContext ctx = new PricingContext(new StandardPricingStrategy());
        assertEquals("STANDARD", ctx.strategyName());
        ctx.setStrategy(new PremiumPricingStrategy());
        assertEquals("PREMIUM", ctx.strategyName());
    }
}
