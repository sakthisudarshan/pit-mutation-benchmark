package com.benchmark.pit.core.utility.impl;

import com.benchmark.pit.core.enums.UtilityStatus;
import com.benchmark.pit.core.utility.exception.UtilityException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Strong mutation-killing test with boundary and exception coverage.
 */
class UtilityStrategyCalculator0001StrongTest {

    private UtilityStrategyCalculator0001 subject;

    @BeforeEach
    void setUp() {
        subject = new UtilityStrategyCalculator0001(1);
    }

    @Test
    void processNullThrows() {
        assertThrows(UtilityException.class, () -> subject.process(null));
    }

    @Test
    void processEmptyReturnsTagged() {
        assertEquals(subject.getDomainTag() + ":empty", subject.process(""));
    }

    @Test
    void processBlankReturnsTagged() {
        assertEquals(subject.getDomainTag() + ":blank", subject.process("   "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "123", "!!!", ""})
    void validateRejectsInvalid(String input) {
        if (input.isEmpty()) {
            assertFalse(subject.validate(input));
        } else {
            assertFalse(subject.validate(input));
        }
    }

    @Test
    void validateAcceptsAlphanumeric() {
        assertTrue(subject.validate("order1x"));
    }

    @Test
    void calculateNegativeFactorThrows() {
        assertThrows(UtilityException.class,
                () -> subject.calculate(new BigDecimal("10"), -1));
    }

    @Test
    void calculateBelowMinimumReturnsZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(
                subject.calculate(new BigDecimal("0.001"), 1)));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "1, 1",
        "5, 5",
        "6, 8"
    })
    void fibonacciValues(int n, int expected) {
        assertEquals(expected, subject.fibonacci(n));
    }

    @Test
    void fibonacciNegativeThrows() {
        assertThrows(UtilityException.class, () -> subject.fibonacci(-1));
    }

    @Test
    void classifyAmountNull() {
        assertEquals(-1, subject.classifyAmount(null));
    }

    @Test
    void classifyAmountZero() {
        assertEquals(1, subject.classifyAmount(BigDecimal.ZERO));
    }

    @Test
    void classifyAmountNegative() {
        assertEquals(0, subject.classifyAmount(new BigDecimal("-1")));
    }

    @Test
    void routeAllStatuses() {
        for (UtilityStatus status : UtilityStatus.values()) {
            assertNotNull(subject.routeByStatus(status));
        }
    }

    @Test
    void routeNullStatus() {
        assertEquals("NULL_STATUS", subject.routeByStatus(null));
    }

    @Test
    void applyDiscountInvalidPercent() {
        assertThrows(UtilityException.class,
                () -> subject.applyDiscount(new BigDecimal("50"), 101));
    }

    @Test
    void daysBetweenNull() {
        assertEquals(-1L, subject.daysBetween(null, LocalDate.now()));
    }

    @Test
    void daysBetweenReversed() {
        LocalDate start = LocalDate.of(2024, 6, 10);
        LocalDate end = LocalDate.of(2024, 6, 1);
        assertEquals(9L, subject.daysBetween(start, end));
    }

    @Test
    void transformNullReturnsEmpty() {
        assertTrue(subject.transform(null).isEmpty());
    }

    @Test
    void transformFiltersBlanks() {
        List<String> result = subject.transform(java.util.Arrays.asList("  ", null, "ok"));
        assertEquals(1, result.size());
    }

    @Test
    void aggregateCountsSkipsNulls() {
        Map<String, Integer> counts = subject.aggregateCounts(
                java.util.Arrays.asList("A", null, "a", "  "));
        assertEquals(2, counts.get("a"));
    }

    @Test
    void computeRatioZeroDenominator() {
        assertTrue(Double.isNaN(subject.computeRatio(0.0, 0.0)));
        assertEquals(Double.POSITIVE_INFINITY, subject.computeRatio(1.0, 0.0));
    }

    @Test
    void complexPredicateBoundary() {
        assertTrue(subject.complexPredicate(0, 0, 0, false));
        assertTrue(subject.complexPredicate(1, 1, -1, true));
    }

    @Test
    void isEligibleRequiresVerification() {
        assertFalse(subject.isEligible(25, new BigDecimal("100"), false));
        assertTrue(subject.isEligible(25, new BigDecimal("100"), true));
    }

    @Test
    void allPositiveRequiresValues() {
        assertFalse(subject.allPositive());
        assertTrue(subject.allPositive(1, 2, 3));
        assertFalse(subject.allPositive(1, 0));
    }

    @Test
    void pitCanaryValue() {
        assertEquals(1 * 7 + 1, subject.pitCanary());
    }
}
