package com.benchmark.pit.core.authentication.impl;

import com.benchmark.pit.core.enums.AuthenticationStatus;
import com.benchmark.pit.core.authentication.exception.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exhaustive mutation-killing tests for AuthenticationStrategyCalculator0041.
 */
class AuthenticationStrategyCalculator0041Test {

    private AuthenticationStrategyCalculator0041 subject;

    @BeforeEach
    void setUp() {
        subject = new AuthenticationStrategyCalculator0041(41);
    }

    @Test
    void processNullThrows() {
        assertThatThrownBy(() -> subject.process(null))
                .isInstanceOf(AuthenticationException.class)
                .hasMessageContaining("null");
    }

    @Test
    void processEmptyReturnsTagged() {
        assertThat(subject.process("")).isEqualTo(subject.getDomainTag() + ":empty");
    }

    @Test
    void processBlankReturnsTagged() {
        assertThat(subject.process("   ")).isEqualTo(subject.getDomainTag() + ":blank");
    }

    @Test
    void processNormalInput() {
        String result = subject.process("  Sample41  ");
        assertThat(result).contains("sample41");
        assertThat(result).startsWith(subject.getDomainTag());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "123", "!!!"})
    void validateRejectsInvalid(String input) {
        assertThat(subject.validate(input)).isFalse();
    }

    @Test
    void validateRejectsNullAndEmpty() {
        assertThat(subject.validate(null)).isFalse();
        assertThat(subject.validate("")).isFalse();
    }

    @Test
    void validateAcceptsAlphanumeric() {
        assertThat(subject.validate("order41x")).isTrue();
    }

    @Test
    void calculateNegativeFactorThrows() {
        assertThatThrownBy(() -> subject.calculate(new BigDecimal("10"), -1))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void calculateBelowMinimumReturnsZero() {
        assertThat(subject.calculate(new BigDecimal("0.001"), 1)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculateNormalValue() {
        BigDecimal result = subject.calculate(new BigDecimal("100.00"), 2);
        assertThat(result).isGreaterThan(BigDecimal.ZERO);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "1, 1",
        "5, 5",
        "6, 8"
    })
    void fibonacciValues(int n, int expected) {
        assertThat(subject.fibonacci(n)).isEqualTo(expected);
    }

    @Test
    void fibonacciNegativeThrows() {
        assertThatThrownBy(() -> subject.fibonacci(-1)).isInstanceOf(AuthenticationException.class);
    }

    @Test
    void classifyAmountBoundaries() {
        assertThat(subject.classifyAmount(null)).isEqualTo(-1);
        assertThat(subject.classifyAmount(new BigDecimal("-1"))).isZero();
        assertThat(subject.classifyAmount(BigDecimal.ZERO)).isEqualTo(1);
        assertThat(subject.classifyAmount(new BigDecimal("50"))).isEqualTo(2);
        assertThat(subject.classifyAmount(new BigDecimal("500"))).isEqualTo(3);
        assertThat(subject.classifyAmount(new BigDecimal("5000"))).isEqualTo(4);
    }

    @Test
    void routeAllStatuses() {
        for (AuthenticationStatus status : AuthenticationStatus.values()) {
            assertThat(subject.routeByStatus(status)).isNotBlank();
        }
    }

    @Test
    void routeNullStatus() {
        assertThat(subject.routeByStatus(null)).isEqualTo("NULL_STATUS");
    }

    @Test
    void routePendingIsQueue() {
        assertThat(subject.routeByStatus(AuthenticationStatus.PENDING)).isEqualTo("QUEUE");
    }

    @Test
    void applyDiscountValid() {
        assertThat(subject.applyDiscount(new BigDecimal("100"), 10))
                .isEqualByComparingTo(new BigDecimal("90.00"));
    }

    @Test
    void applyDiscountInvalidPercent() {
        assertThatThrownBy(() -> subject.applyDiscount(new BigDecimal("50"), 101))
                .isInstanceOf(AuthenticationException.class);
        assertThatThrownBy(() -> subject.applyDiscount(new BigDecimal("50"), -1))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void applyDiscountNullPrice() {
        assertThatThrownBy(() -> subject.applyDiscount(null, 10))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void daysBetweenNull() {
        assertThat(subject.daysBetween(null, LocalDate.now())).isEqualTo(-1L);
        assertThat(subject.daysBetween(LocalDate.now(), null)).isEqualTo(-1L);
    }

    @Test
    void daysBetweenReversed() {
        LocalDate start = LocalDate.of(2024, 6, 10);
        LocalDate end = LocalDate.of(2024, 6, 1);
        assertThat(subject.daysBetween(start, end)).isEqualTo(9L);
    }

    @Test
    void daysBetweenForward() {
        assertThat(subject.daysBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 11))).isEqualTo(10L);
    }

    @Test
    void transformNullReturnsEmpty() {
        assertThat(subject.transform(null)).isEmpty();
    }

    @Test
    void transformEmptyReturnsEmpty() {
        assertThat(subject.transform(List.of())).isEmpty();
    }

    @Test
    void transformFiltersBlanks() {
        List<String> result = subject.transform(java.util.Arrays.asList("  ", null, "ok"));
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).contains("ok");
    }

    @Test
    void aggregateCountsSkipsNulls() {
        Map<String, Integer> counts = subject.aggregateCounts(
                java.util.Arrays.asList("A", null, "a", "  "));
        assertThat(counts.get("a")).isEqualTo(2);
    }

    @Test
    void aggregateCountsNullList() {
        assertThat(subject.aggregateCounts(null)).isEmpty();
    }

    @Test
    void computeRatioZeroDenominator() {
        assertThat(subject.computeRatio(0.0, 0.0)).isNaN();
        assertThat(subject.computeRatio(1.0, 0.0)).isPositive().isInfinite();
        assertThat(subject.computeRatio(-1.0, 0.0)).isNegative().isInfinite();
    }

    @Test
    void computeRatioNormal() {
        assertThat(subject.computeRatio(10.0, 2.0)).isEqualTo(5.0);
    }

    @Test
    void complexPredicateBoundaries() {
        assertThat(subject.complexPredicate(0, 0, 0, false)).isTrue();
        assertThat(subject.complexPredicate(1, 1, -1, true)).isTrue();
        assertThat(subject.complexPredicate(50, 50, 50, true)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
        "17, false",
        "18, true",
        "19, true",
        "64, true",
        "65, true",
        "66, false"
    })
    void validateAgeBoundaries(int age, boolean expected) {
        assertThat(subject.validateAge(age)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "0, false",
        "1, true",
        "999, true",
        "1000, true",
        "1001, false"
    })
    void validateQuantityBoundaries(int qty, boolean expected) {
        assertThat(subject.validateQuantity(qty)).isEqualTo(expected);
    }

    @Test
    void isEligibleBoundaries() {
        assertThat(subject.isEligible(17, new BigDecimal("100"), true)).isFalse();
        assertThat(subject.isEligible(25, new BigDecimal("100"), false)).isFalse();
        assertThat(subject.isEligible(25, null, true)).isFalse();
        assertThat(subject.isEligible(25, new BigDecimal("49"), true)).isFalse();
        assertThat(subject.isEligible(25, new BigDecimal("100"), true)).isTrue();
    }

    @Test
    void allPositiveBoundaries() {
        assertThat(subject.allPositive()).isFalse();
        assertThat(subject.allPositive(1, 2, 3)).isTrue();
        assertThat(subject.allPositive(1, 0)).isFalse();
        assertThat(subject.allPositive((int[]) null)).isFalse();
    }

    @Test
    void evaluateScorePremiumVsStandard() {
        int premium = subject.evaluateScore(10, 5, true);
        int standard = subject.evaluateScore(10, 5, false);
        assertThat(premium).isGreaterThan(standard);
    }

    @Test
    void evaluateScoreClamped() {
        assertThat(subject.evaluateScore(0, 0, false)).isZero();
        assertThat(subject.evaluateScore(10000, 10000, true)).isEqualTo(1000);
    }

    @Test
    void sumNestedZero() {
        assertThat(subject.sumNested(0)).isZero();
        assertThat(subject.sumNested(-1)).isZero();
    }

    @Test
    void sumNestedPositive() {
        assertThat(subject.sumNested(3)).isGreaterThan(0);
    }

    @Test
    void resolveEmpty() {
        assertThat(subject.resolve(null)).isEmpty();
        assertThat(subject.resolve("  ")).isEmpty();
    }

    @Test
    void resolvePresent() {
        assertThat(subject.resolve("key")).isPresent();
    }

    @Test
    void adjustDateTimeNull() {
        assertThat(subject.adjustDateTime(null, 1, 0)).isNull();
    }

    @Test
    void adjustDateTimeAfterHours() {
        LocalDateTime base = LocalDateTime.of(2024, 3, 1, 17, 0);
        LocalDateTime result = subject.adjustDateTime(base, 2, 0);
        assertThat(result.getHour()).isEqualTo(9);
    }

    @Test
    void matchesEmailPattern() {
        assertThat(subject.matchesEmailPattern("user@example.com")).isTrue();
        assertThat(subject.matchesEmailPattern("invalid")).isFalse();
        assertThat(subject.matchesEmailPattern(null)).isFalse();
        assertThat(subject.matchesEmailPattern("")).isFalse();
    }

    @Test
    void isLeapYearBoundaries() {
        assertThat(subject.isLeapYear(2000)).isTrue();
        assertThat(subject.isLeapYear(1900)).isFalse();
        assertThat(subject.isLeapYear(2024)).isTrue();
        assertThat(subject.isLeapYear(2023)).isFalse();
    }

    @Test
    void compareAmounts() {
        assertThat(subject.compareAmounts(new BigDecimal("10"), new BigDecimal("5"))).isPositive();
        assertThat(subject.compareAmounts(new BigDecimal("5"), new BigDecimal("10"))).isNegative();
        assertThat(subject.compareAmounts(new BigDecimal("5"), new BigDecimal("5"))).isZero();
        assertThat(subject.compareAmounts(null, new BigDecimal("5"))).isEqualTo(-99);
    }

    @Test
    void pitCanaryValue() {
        assertThat(subject.pitCanary()).isEqualTo(41 * 7 + 41);
    }

    @Test
    void mockitoSanityForPipeline() {
        @SuppressWarnings("unchecked")
        Function<String, String> fn = Mockito.mock(Function.class);
        Mockito.when(fn.apply("x")).thenReturn("mocked");
        assertThat(fn.apply("x")).isEqualTo("mocked");
        Mockito.verify(fn).apply("x");
    }
}
