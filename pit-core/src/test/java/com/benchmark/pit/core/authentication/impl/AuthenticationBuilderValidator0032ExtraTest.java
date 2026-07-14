package com.benchmark.pit.core.authentication.impl;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationBuilderValidator0032ExtraTest {
    private final AuthenticationBuilderValidator0032 subject = new AuthenticationBuilderValidator0032(32);

    @ParameterizedTest
    @CsvSource({
        "10, 5, false, 10",
        "10, 5, true, 35",
        "0, 0, false, 0",
        "500, 10, true, 1000"
    })
    void evaluateScoreParameterized(int base, int mod, boolean premium, int minExpected) {
        int score = subject.evaluateScore(base, mod, premium);
        assertTrue(score >= minExpected || score == 0);
    }

    @ParameterizedTest
    @CsvSource({
        "100, 0, 100.00",
        "100, 10, 90.00",
        "50, 50, 25.00"
    })
    void discountParameterized(String price, int pct, String expected) {
        BigDecimal result = subject.applyDiscount(new BigDecimal(price), pct);
        assertEquals(0, new BigDecimal(expected).compareTo(result));
    }
}
