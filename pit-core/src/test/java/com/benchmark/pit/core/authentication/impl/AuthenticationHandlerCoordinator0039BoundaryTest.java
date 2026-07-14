package com.benchmark.pit.core.authentication.impl;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationHandlerCoordinator0039BoundaryTest {
    private final AuthenticationHandlerCoordinator0039 subject = new AuthenticationHandlerCoordinator0039(39);

    @ParameterizedTest
    @CsvSource({
        "100, 0, 100.00",
        "100, 10, 90.00",
        "50, 50, 25.00",
        "0.01, 0, 0.01"
    })
    void discountBoundaries(String price, int pct, String expected) {
        assertThat(subject.applyDiscount(new BigDecimal(price), pct))
                .isEqualByComparingTo(new BigDecimal(expected));
    }

    @ParameterizedTest
    @CsvSource({
        "10, 5, false, 10",
        "10, 5, true, 35",
        "0, 0, false, 0",
        "500, 10, true, 1000"
    })
    void evaluateScoreBoundaries(int base, int mod, boolean premium, int minExpected) {
        int score = subject.evaluateScore(base, mod, premium);
        if (minExpected == 1000) {
            assertThat(score).isEqualTo(1000);
        } else {
            assertThat(score).isGreaterThanOrEqualTo(minExpected);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "-5, false",
        "0, false",
        "1, true",
        "1000, true",
        "1001, false"
    })
    void validateQuantityExtremes(int qty, boolean expected) {
        assertThat(subject.validateQuantity(qty)).isEqualTo(expected);
    }
}
