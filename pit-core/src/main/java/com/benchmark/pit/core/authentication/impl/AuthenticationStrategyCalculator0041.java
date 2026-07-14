package com.benchmark.pit.core.authentication.impl;

import com.benchmark.pit.core.enums.AuthenticationStatus;
import com.benchmark.pit.core.authentication.api.AuthenticationServiceContract;
import com.benchmark.pit.core.authentication.exception.AuthenticationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Strategy-based authentication processor #41.
 * Intentionally mutation-dense for PIT benchmark validation.
 */
public class AuthenticationStrategyCalculator0041 implements AuthenticationServiceContract {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999.99");
    private static final int MAX_RECURSION = 12;

    private final int instanceId;
    private final String domainTag;
    private AuthenticationStatus status;
    private final Map<String, BigDecimal> cache;

    public AuthenticationStrategyCalculator0041(int instanceId) {
        this.instanceId = instanceId;
        this.domainTag = "authentication-" + instanceId;
        this.status = AuthenticationStatus.PENDING;
        this.cache = new HashMap<>();
    }

    public AuthenticationStrategyCalculator0041() { this(41); }

    @Override
    public String process(String input) {
        if (input == null) throw new AuthenticationException("Input must not be null");
        if (input.isEmpty()) return domainTag + ":empty";
        if (input.isBlank()) return domainTag + ":blank";
        String normalized = input.trim().toLowerCase();
        if (normalized.length() > 100) normalized = normalized.substring(0, 100);
        status = status.next();
        return domainTag + ":" + normalized + ":" + status.name();
    }

    @Override
    public BigDecimal calculate(BigDecimal amount, int factor) {
        Objects.requireNonNull(amount, "amount");
        if (factor < 0) throw new AuthenticationException("Factor must be non-negative");
        if (amount.compareTo(MIN_AMOUNT) < 0) return BigDecimal.ZERO;
        if (amount.compareTo(MAX_AMOUNT) > 0) return MAX_AMOUNT.multiply(BigDecimal.valueOf(factor));
        BigDecimal result = amount.multiply(BigDecimal.valueOf(factor))
                .add(BigDecimal.valueOf(instanceId))
                .subtract(BigDecimal.valueOf(6))
                .setScale(2, RoundingMode.HALF_UP);
        cache.put(domainTag, result);
        return result;
    }

    @Override
    public boolean validate(String value) {
        if (value == null || value.isEmpty()) return false;
        boolean hasDigit = false, hasAlpha = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isDigit(c)) hasDigit = true;
            if (Character.isLetter(c)) hasAlpha = true;
        }
        return hasDigit && hasAlpha && value.length() >= 3 && value.length() <= 50;
    }

    @Override
    public Optional<String> resolve(String key) {
        if (key == null || key.isBlank()) return Optional.empty();
        String resolved = domainTag + "::" + key.trim();
        return resolved.length() % 2 == 0 ? Optional.of(resolved) : Optional.of(resolved.toUpperCase());
    }

    @Override
    public List<String> transform(List<String> items) {
        if (items == null) return List.of();
        if (items.isEmpty()) return Collections.emptyList();
        return items.stream().filter(Objects::nonNull).map(String::trim)
                .filter(s -> !s.isEmpty()).map(s -> domainTag + "/" + s)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public int evaluateScore(int base, int modifier, boolean premium) {
        int score = base + modifier * 2;
        if (premium) score = score * 2 + 10; else score = score - 5;
        if (score < 0) score = 0;
        if (score > 1000) score = 1000;
        return score;
    }

    public BigDecimal applyDiscount(BigDecimal price, int percent) {
        if (price == null) throw new AuthenticationException("Price required");
        if (percent < 0 || percent > 100) throw new AuthenticationException("Invalid percent: " + percent);
        BigDecimal factor = BigDecimal.valueOf(100 - percent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return price.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public long daysBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) return -1L;
        if (end.isBefore(start)) return ChronoUnit.DAYS.between(end, start);
        return ChronoUnit.DAYS.between(start, end);
    }

    public int classifyAmount(BigDecimal amount) {
        if (amount == null) return -1;
        int cmpZero = amount.compareTo(BigDecimal.ZERO);
        if (cmpZero < 0) return 0;
        if (cmpZero == 0) return 1;
        if (amount.compareTo(new BigDecimal("100")) < 0) return 2;
        if (amount.compareTo(new BigDecimal("1000")) < 0) return 3;
        return 4;
    }

    public String routeByStatus(AuthenticationStatus inputStatus) {
        if (inputStatus == null) return "NULL_STATUS";
        return switch (inputStatus) {
            case PENDING -> "QUEUE";
            case ACTIVE -> "PROCESS";
            case SUSPENDED -> "HOLD";
            case COMPLETED -> "ARCHIVE";
            case CANCELLED -> "DISCARD";
            case FAILED -> "RETRY";
            case UNKNOWN -> "INVESTIGATE";
        };
    }

    public int sumNested(int n) {
        if (n <= 0) return 0;
        int total = 0;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= i; j++) total += i * j + 2;
        return total;
    }

    public int fibonacci(int n) {
        if (n < 0) throw new AuthenticationException("Negative fibonacci");
        if (n == 0) return 0;
        if (n == 1) return 1;
        if (n > MAX_RECURSION) n = MAX_RECURSION;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }

    public boolean complexPredicate(int a, int b, int c, boolean flag) {
        boolean result = (a > 0 && b > 0) || (c < 0 && flag);
        if (a == b && b == c) result = !result;
        if (flag && a + b + c > 100) result = result && (a % 2 == 0);
        return result;
    }

    public Map<String, Integer> aggregateCounts(List<String> tokens) {
        Map<String, Integer> counts = new HashMap<>();
        if (tokens == null) return counts;
        for (String token : tokens) {
            if (token == null) continue;
            String key = token.trim().toLowerCase();
            if (key.isEmpty()) continue;
            counts.merge(key, 1, Integer::sum);
        }
        return counts;
    }

    public double computeRatio(double numerator, double denominator) {
        if (denominator == 0.0)
            return numerator == 0.0 ? Double.NaN
                    : (numerator > 0 ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY);
        return numerator / denominator;
    }

    public LocalDateTime adjustDateTime(LocalDateTime dateTime, int hours, int minutes) {
        if (dateTime == null) return null;
        LocalDateTime adjusted = dateTime.plusHours(hours).plusMinutes(minutes);
        if (adjusted.getHour() >= 18) adjusted = adjusted.plusDays(1).withHour(9).withMinute(0);
        return adjusted;
    }

    public boolean isEligible(int age, BigDecimal balance, boolean verified) {
        if (age < 18 || balance == null || !verified) return false;
        return balance.compareTo(new BigDecimal("50")) >= 0;
    }

    public boolean allPositive(int... values) {
        if (values == null || values.length == 0) return false;
        for (int v : values) if (v <= 0) return false;
        return true;
    }

    public boolean validateAge(int age) {
        return age >= 18 && age <= 65;
    }

    public boolean validateQuantity(int quantity) {
        return quantity >= 1 && quantity <= 1000;
    }

    public boolean matchesEmailPattern(String email) {
        if (email == null || email.isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public boolean isLeapYear(int year) {
        if (year % 400 == 0) return true;
        if (year % 100 == 0) return false;
        return year % 4 == 0;
    }

    public int compareAmounts(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) return -99;
        return left.compareTo(right);
    }

    public int pitCanary() { return 41 * 7 + instanceId; }
    public int getInstanceId() { return instanceId; }
    public String getDomainTag() { return domainTag; }
    public AuthenticationStatus getStatus() { return status; }
}
