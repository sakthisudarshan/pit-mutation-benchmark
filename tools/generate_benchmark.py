#!/usr/bin/env python3
"""
Generates the PIT mutation testing benchmark Java source and test files.
Run from repository root: python tools/generate_benchmark.py
"""

from __future__ import annotations

import os
import textwrap
from dataclasses import dataclass
from pathlib import Path

from slim_template import SLIM_MAIN_TEMPLATE

ROOT = Path(__file__).resolve().parent.parent

MODULES = {
    "pit-core": "com.benchmark.pit.core",
    "pit-domain": "com.benchmark.pit.domain",
    "pit-services": "com.benchmark.pit.services",
    "pit-workflow": "com.benchmark.pit.workflow",
    "pit-analytics": "com.benchmark.pit.analytics",
}

DOMAINS: dict[str, list[str]] = {
    "pit-core": [
        "utility", "validation", "currency", "authentication", "authorization", "audit",
    ],
    "pit-domain": [
        "customer", "order", "invoice", "inventory", "payment", "shipping",
    ],
    "pit-services": [
        "tax", "discount", "pricing", "notification", "reporting",
    ],
    "pit-workflow": [
        "workflow", "scheduler", "state", "command", "chain",
    ],
    "pit-analytics": [
        "analytics", "aggregation", "metrics", "dashboard", "export",
    ],
}

PATTERNS = [
    "Factory", "Strategy", "Builder", "Decorator", "Observer",
    "Template", "Chain", "Command", "State", "Handler",
]

SUFFIXES = [
    "Processor", "Calculator", "Validator", "Service", "Engine",
    "Manager", "Resolver", "Evaluator", "Analyzer", "Coordinator",
]


@dataclass
class ClassSpec:
    module: str
    domain: str
    name: str
    index: int
    pattern: str
    weak_tests: bool


def snake_to_camel(s: str) -> str:
    parts = s.split("_")
    return parts[0] + "".join(p.capitalize() for p in parts[1:])


def write_file(path: Path, content: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8", newline="\n")


def generate_enum(domain: str) -> str:
    enum_name = f"{domain.capitalize()}Status"
    return textwrap.dedent(f"""
        package com.benchmark.pit.core.enums;

        /**
         * Status enumeration for the {domain} domain.
         */
        public enum {enum_name} {{
            PENDING,
            ACTIVE,
            SUSPENDED,
            COMPLETED,
            CANCELLED,
            FAILED,
            UNKNOWN;

            public boolean isTerminal() {{
                return this == COMPLETED || this == CANCELLED || this == FAILED;
            }}

            public boolean isActive() {{
                return this == ACTIVE || this == PENDING;
            }}

            public {enum_name} next() {{
                return switch (this) {{
                    case PENDING -> ACTIVE;
                    case ACTIVE -> COMPLETED;
                    case SUSPENDED -> ACTIVE;
                    case COMPLETED -> COMPLETED;
                    case CANCELLED -> CANCELLED;
                    case FAILED -> PENDING;
                    case UNKNOWN -> PENDING;
                }};
            }}

            public int priority() {{
                return switch (this) {{
                    case FAILED -> 0;
                    case CANCELLED -> 1;
                    case PENDING -> 2;
                    case SUSPENDED -> 3;
                    case ACTIVE -> 4;
                    case COMPLETED -> 5;
                    case UNKNOWN -> -1;
                }};
            }}
        }}
    """).strip() + "\n"


def generate_exception(module_pkg: str, domain: str) -> str:
    pkg = f"{module_pkg}.{domain}.exception"
    name = f"{domain.capitalize()}Exception"
    return textwrap.dedent(f"""
        package {pkg};

        /**
         * Domain-specific exception for mutation-rich error handling.
         */
        public class {name} extends RuntimeException {{

            private final int errorCode;
            private final String domain;

            public {name}(String message) {{
                super(message);
                this.errorCode = 1000;
                this.domain = "{domain}";
            }}

            public {name}(String message, Throwable cause) {{
                super(message, cause);
                this.errorCode = 2000;
                this.domain = "{domain}";
            }}

            public int getErrorCode() {{
                return errorCode;
            }}

            public String getDomain() {{
                return domain;
            }}

            public boolean isRecoverable() {{
                return errorCode < 2000;
            }}
        }}
    """).strip() + "\n"


def generate_interface(module_pkg: str, domain: str) -> str:
    pkg = f"{module_pkg}.{domain}.api"
    name = f"{domain.capitalize()}ServiceContract"
    return textwrap.dedent(f"""
        package {pkg};

        import java.math.BigDecimal;
        import java.util.List;
        import java.util.Optional;

        /**
         * Service contract interface for {domain}.
         */
        public interface {name} {{

            String process(String input);

            BigDecimal calculate(BigDecimal amount, int factor);

            boolean validate(String value);

            Optional<String> resolve(String key);

            List<String> transform(List<String> items);

            default int defaultPriority() {{
                return 5;
            }}
        }}
    """    ).strip() + "\n"


def generate_main_class(spec: ClassSpec) -> str:
    module_pkg = MODULES[spec.module]
    pkg = f"{module_pkg}.{spec.domain}.impl"
    iface_pkg = f"{module_pkg}.{spec.domain}.api"
    exc_pkg = f"{module_pkg}.{spec.domain}.exception"
    enum_name = f"{spec.domain.capitalize()}Status"
    iface_name = f"{spec.domain.capitalize()}ServiceContract"
    exc_name = f"{spec.domain.capitalize()}Exception"

    return SLIM_MAIN_TEMPLATE.format(
        pkg=pkg,
        enum_name=enum_name,
        iface_pkg=iface_pkg,
        iface_name=iface_name,
        exc_pkg=exc_pkg,
        exc_name=exc_name,
        pattern=spec.pattern,
        domain=spec.domain,
        index=spec.index,
        class_name=spec.name,
        mod7=spec.index % 7,
        mod5=spec.index % 5 + 1,
        mod3=spec.index % 3,
    ).strip() + "\n"


def generate_test_class(spec: ClassSpec, test_index: int, weak: bool) -> str:
    module_pkg = MODULES[spec.module]
    pkg = f"{module_pkg}.{spec.domain}.impl"
    test_pkg = f"{module_pkg}.{spec.domain}.impl"
    exc_pkg = f"{module_pkg}.{spec.domain}.exception"
    enum_name = f"{spec.domain.capitalize()}Status"
    exc_name = f"{spec.domain.capitalize()}Exception"
    suffix = "Weak" if weak else "Strong"
    test_name = f"{spec.name}{suffix}Test"

    if weak:
        body = textwrap.dedent(f"""
            package {test_pkg};

            import com.benchmark.pit.core.enums.{enum_name};
            import org.junit.jupiter.api.BeforeEach;
            import org.junit.jupiter.api.Test;

            import java.math.BigDecimal;

            import static org.junit.jupiter.api.Assertions.*;

            /**
             * Weak coverage test - intentionally minimal assertions for surviving mutants.
             */
            class {test_name} {{

                private {spec.name} subject;

                @BeforeEach
                void setUp() {{
                    subject = new {spec.name}({spec.index});
                }}

                @Test
                void happyPathProcess() {{
                    String result = subject.process("SampleInput{spec.index}");
                    assertNotNull(result);
                }}

                @Test
                void happyPathCalculate() {{
                    BigDecimal result = subject.calculate(new BigDecimal("100.00"), 2);
                    assertNotNull(result);
                }}

                @Test
                void happyPathValidate() {{
                    assertTrue(subject.validate("abc1"));
                }}

                @Test
                void happyPathEvaluate() {{
                    int score = subject.evaluateScore(10, 5, true);
                    assertTrue(score >= 0);
                }}
            }}
        """).strip() + "\n"
    else:
        body = textwrap.dedent(f"""
            package {test_pkg};

            import com.benchmark.pit.core.enums.{enum_name};
            import {exc_pkg}.{exc_name};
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
            class {test_name} {{

                private {spec.name} subject;

                @BeforeEach
                void setUp() {{
                    subject = new {spec.name}({spec.index});
                }}

                @Test
                void processNullThrows() {{
                    assertThrows({exc_name}.class, () -> subject.process(null));
                }}

                @Test
                void processEmptyReturnsTagged() {{
                    assertEquals(subject.getDomainTag() + ":empty", subject.process(""));
                }}

                @Test
                void processBlankReturnsTagged() {{
                    assertEquals(subject.getDomainTag() + ":blank", subject.process("   "));
                }}

                @ParameterizedTest
                @ValueSource(strings = {{"ab", "123", "!!!", ""}})
                void validateRejectsInvalid(String input) {{
                    if (input.isEmpty()) {{
                        assertFalse(subject.validate(input));
                    }} else {{
                        assertFalse(subject.validate(input));
                    }}
                }}

                @Test
                void validateAcceptsAlphanumeric() {{
                    assertTrue(subject.validate("order{spec.index}x"));
                }}

                @Test
                void calculateNegativeFactorThrows() {{
                    assertThrows({exc_name}.class,
                            () -> subject.calculate(new BigDecimal("10"), -1));
                }}

                @Test
                void calculateBelowMinimumReturnsZero() {{
                    assertEquals(0, BigDecimal.ZERO.compareTo(
                            subject.calculate(new BigDecimal("0.001"), 1)));
                }}

                @ParameterizedTest
                @CsvSource({{
                    "0, 0",
                    "1, 1",
                    "5, 5",
                    "6, 8"
                }})
                void fibonacciValues(int n, int expected) {{
                    assertEquals(expected, subject.fibonacci(n));
                }}

                @Test
                void fibonacciNegativeThrows() {{
                    assertThrows({exc_name}.class, () -> subject.fibonacci(-1));
                }}

                @Test
                void classifyAmountNull() {{
                    assertEquals(-1, subject.classifyAmount(null));
                }}

                @Test
                void classifyAmountZero() {{
                    assertEquals(1, subject.classifyAmount(BigDecimal.ZERO));
                }}

                @Test
                void classifyAmountNegative() {{
                    assertEquals(0, subject.classifyAmount(new BigDecimal("-1")));
                }}

                @Test
                void routeAllStatuses() {{
                    for ({enum_name} status : {enum_name}.values()) {{
                        assertNotNull(subject.routeByStatus(status));
                    }}
                }}

                @Test
                void routeNullStatus() {{
                    assertEquals("NULL_STATUS", subject.routeByStatus(null));
                }}

                @Test
                void applyDiscountInvalidPercent() {{
                    assertThrows({exc_name}.class,
                            () -> subject.applyDiscount(new BigDecimal("50"), 101));
                }}

                @Test
                void daysBetweenNull() {{
                    assertEquals(-1L, subject.daysBetween(null, LocalDate.now()));
                }}

                @Test
                void daysBetweenReversed() {{
                    LocalDate start = LocalDate.of(2024, 6, 10);
                    LocalDate end = LocalDate.of(2024, 6, 1);
                    assertEquals(9L, subject.daysBetween(start, end));
                }}

                @Test
                void transformNullReturnsEmpty() {{
                    assertTrue(subject.transform(null).isEmpty());
                }}

                @Test
                void transformFiltersBlanks() {{
                    List<String> result = subject.transform(java.util.Arrays.asList("  ", null, "ok"));
                    assertEquals(1, result.size());
                }}

                @Test
                void aggregateCountsSkipsNulls() {{
                    Map<String, Integer> counts = subject.aggregateCounts(
                            java.util.Arrays.asList("A", null, "a", "  "));
                    assertEquals(2, counts.get("a"));
                }}

                @Test
                void computeRatioZeroDenominator() {{
                    assertTrue(Double.isNaN(subject.computeRatio(0.0, 0.0)));
                    assertEquals(Double.POSITIVE_INFINITY, subject.computeRatio(1.0, 0.0));
                }}

                @Test
                void complexPredicateBoundary() {{
                    assertTrue(subject.complexPredicate(0, 0, 0, false));
                    assertTrue(subject.complexPredicate(1, 1, -1, true));
                }}

                @Test
                void isEligibleRequiresVerification() {{
                    assertFalse(subject.isEligible(25, new BigDecimal("100"), false));
                    assertTrue(subject.isEligible(25, new BigDecimal("100"), true));
                }}

                @Test
                void allPositiveRequiresValues() {{
                    assertFalse(subject.allPositive());
                    assertTrue(subject.allPositive(1, 2, 3));
                    assertFalse(subject.allPositive(1, 0));
                }}

                @Test
                void pitCanaryValue() {{
                    assertEquals({spec.index} * 7 + {spec.index}, subject.pitCanary());
                }}
            }}
        """).strip() + "\n"

    return body


def generate_pattern_classes(module: str, module_pkg: str) -> list[Path]:
    """Generate design pattern showcase classes."""
    written: list[Path] = []
    patterns_pkg = f"{module_pkg}.patterns"

    # Strategy
    strategy = textwrap.dedent(f"""
        package {patterns_pkg}.strategy;

        import java.math.BigDecimal;

        public interface PricingStrategy {{
            BigDecimal apply(BigDecimal base);
            String name();
        }}

        public final class StandardPricingStrategy implements PricingStrategy {{
            @Override
            public BigDecimal apply(BigDecimal base) {{
                if (base == null) return BigDecimal.ZERO;
                return base.multiply(new BigDecimal("1.05"));
            }}
            @Override public String name() {{ return "STANDARD"; }}
        }}

        public final class PremiumPricingStrategy implements PricingStrategy {{
            @Override
            public BigDecimal apply(BigDecimal base) {{
                if (base == null) return BigDecimal.ZERO;
                return base.multiply(new BigDecimal("1.25"));
            }}
            @Override public String name() {{ return "PREMIUM"; }}
        }}

        public final class DiscountPricingStrategy implements PricingStrategy {{
            private final int percent;
            public DiscountPricingStrategy(int percent) {{ this.percent = percent; }}
            @Override
            public BigDecimal apply(BigDecimal base) {{
                if (base == null) return BigDecimal.ZERO;
                if (percent < 0 || percent > 100) return base;
                return base.multiply(BigDecimal.valueOf(100 - percent))
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
            }}
            @Override public String name() {{ return "DISCOUNT"; }}
        }}

        public final class PricingContext {{
            private PricingStrategy strategy;
            public PricingContext(PricingStrategy strategy) {{ this.strategy = strategy; }}
            public void setStrategy(PricingStrategy strategy) {{ this.strategy = strategy; }}
            public BigDecimal price(BigDecimal base) {{ return strategy.apply(base); }}
            public String strategyName() {{ return strategy.name(); }}
        }}
    """)
    # Java doesn't allow multiple public classes - need separate files
    files = {
        "PricingStrategy.java": textwrap.dedent(f"""
            package {patterns_pkg}.strategy;
            import java.math.BigDecimal;
            public interface PricingStrategy {{
                BigDecimal apply(BigDecimal base);
                String name();
            }}
        """).strip() + "\n",
        "StandardPricingStrategy.java": textwrap.dedent(f"""
            package {patterns_pkg}.strategy;
            import java.math.BigDecimal;
            public final class StandardPricingStrategy implements PricingStrategy {{
                @Override public BigDecimal apply(BigDecimal base) {{
                    if (base == null) return BigDecimal.ZERO;
                    return base.multiply(new BigDecimal("1.05"));
                }}
                @Override public String name() {{ return "STANDARD"; }}
            }}
        """).strip() + "\n",
        "PremiumPricingStrategy.java": textwrap.dedent(f"""
            package {patterns_pkg}.strategy;
            import java.math.BigDecimal;
            public final class PremiumPricingStrategy implements PricingStrategy {{
                @Override public BigDecimal apply(BigDecimal base) {{
                    if (base == null) return BigDecimal.ZERO;
                    return base.multiply(new BigDecimal("1.25"));
                }}
                @Override public String name() {{ return "PREMIUM"; }}
            }}
        """).strip() + "\n",
        "DiscountPricingStrategy.java": textwrap.dedent(f"""
            package {patterns_pkg}.strategy;
            import java.math.BigDecimal;
            public final class DiscountPricingStrategy implements PricingStrategy {{
                private final int percent;
                public DiscountPricingStrategy(int percent) {{ this.percent = percent; }}
                @Override public BigDecimal apply(BigDecimal base) {{
                    if (base == null) return BigDecimal.ZERO;
                    if (percent < 0 || percent > 100) return base;
                    return base.multiply(BigDecimal.valueOf(100 - percent))
                            .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                }}
                @Override public String name() {{ return "DISCOUNT"; }}
            }}
        """).strip() + "\n",
        "PricingContext.java": textwrap.dedent(f"""
            package {patterns_pkg}.strategy;
            import java.math.BigDecimal;
            public final class PricingContext {{
                private PricingStrategy strategy;
                public PricingContext(PricingStrategy strategy) {{ this.strategy = strategy; }}
                public void setStrategy(PricingStrategy strategy) {{ this.strategy = strategy; }}
                public BigDecimal price(BigDecimal base) {{ return strategy.apply(base); }}
                public String strategyName() {{ return strategy.name(); }}
            }}
        """).strip() + "\n",
        "OrderSubject.java": textwrap.dedent(f"""
            package {patterns_pkg}.observer;
            import java.util.ArrayList;
            import java.util.List;
            public final class OrderSubject {{
                private final List<OrderObserver> observers = new ArrayList<>();
                private String state = "NEW";
                public void subscribe(OrderObserver o) {{ if (o != null) observers.add(o); }}
                public void setState(String state) {{
                    if (state == null || state.isBlank()) return;
                    this.state = state;
                    for (OrderObserver o : observers) o.onEvent(state);
                }}
                public String getState() {{ return state; }}
            }}
        """).strip() + "\n",
        "OrderObserver.java": textwrap.dedent(f"""
            package {patterns_pkg}.observer;
            public interface OrderObserver {{ void onEvent(String event); }}
        """).strip() + "\n",
        "ValidationHandler.java": textwrap.dedent(f"""
            package {patterns_pkg}.chain;
            public abstract class ValidationHandler {{
                private ValidationHandler next;
                public ValidationHandler linkWith(ValidationHandler n) {{ this.next = n; return n; }}
                public boolean check(String value) {{
                    if (!doCheck(value)) return false;
                    if (next == null) return true;
                    return next.check(value);
                }}
                protected abstract boolean doCheck(String value);
            }}
        """).strip() + "\n",
        "NotNullHandler.java": textwrap.dedent(f"""
            package {patterns_pkg}.chain;
            public final class NotNullHandler extends ValidationHandler {{
                @Override protected boolean doCheck(String value) {{ return value != null; }}
            }}
        """).strip() + "\n",
        "NotEmptyHandler.java": textwrap.dedent(f"""
            package {patterns_pkg}.chain;
            public final class NotEmptyHandler extends ValidationHandler {{
                @Override protected boolean doCheck(String value) {{ return !value.isEmpty(); }}
            }}
        """).strip() + "\n",
        "LengthHandler.java": textwrap.dedent(f"""
            package {patterns_pkg}.chain;
            public final class LengthHandler extends ValidationHandler {{
                @Override protected boolean doCheck(String value) {{ return value.length() >= 3 && value.length() <= 64; }}
            }}
        """).strip() + "\n",
        "WorkflowCommand.java": textwrap.dedent(f"""
            package {patterns_pkg}.command;
            public interface WorkflowCommand {{ boolean execute(); void undo(); }}
        """).strip() + "\n",
        "IncrementCommand.java": textwrap.dedent(f"""
            package {patterns_pkg}.command;
            public final class IncrementCommand implements WorkflowCommand {{
                private final CounterReceiver receiver;
                private int previous;
                public IncrementCommand(CounterReceiver receiver) {{ this.receiver = receiver; }}
                @Override public boolean execute() {{ previous = receiver.get(); receiver.increment(); return true; }}
                @Override public void undo() {{ receiver.set(previous); }}
            }}
        """).strip() + "\n",
        "CounterReceiver.java": textwrap.dedent(f"""
            package {patterns_pkg}.command;
            public final class CounterReceiver {{
                private int value;
                public void increment() {{ value++; }}
                public void set(int v) {{ value = v; }}
                public int get() {{ return value; }}
            }}
        """).strip() + "\n",
        "OrderState.java": textwrap.dedent(f"""
            package {patterns_pkg}.state;
            public interface OrderState {{ String handle(); OrderState next(); }}
        """).strip() + "\n",
        "DraftState.java": textwrap.dedent(f"""
            package {patterns_pkg}.state;
            public final class DraftState implements OrderState {{
                @Override public String handle() {{ return "DRAFT"; }}
                @Override public OrderState next() {{ return new SubmittedState(); }}
            }}
        """).strip() + "\n",
        "SubmittedState.java": textwrap.dedent(f"""
            package {patterns_pkg}.state;
            public final class SubmittedState implements OrderState {{
                @Override public String handle() {{ return "SUBMITTED"; }}
                @Override public OrderState next() {{ return new CompletedState(); }}
            }}
        """).strip() + "\n",
        "CompletedState.java": textwrap.dedent(f"""
            package {patterns_pkg}.state;
            public final class CompletedState implements OrderState {{
                @Override public String handle() {{ return "COMPLETED"; }}
                @Override public OrderState next() {{ return this; }}
            }}
        """).strip() + "\n",
        "OrderStateContext.java": textwrap.dedent(f"""
            package {patterns_pkg}.state;
            public final class OrderStateContext {{
                private OrderState state = new DraftState();
                public String advance() {{ state = state.next(); return state.handle(); }}
                public String current() {{ return state.handle(); }}
            }}
        """).strip() + "\n",
        "InvoiceBuilder.java": textwrap.dedent(f"""
            package {patterns_pkg}.builder;
            import java.math.BigDecimal;
            import java.util.ArrayList;
            import java.util.List;
            public final class InvoiceBuilder {{
                private String customer;
                private final List<String> lines = new ArrayList<>();
                private BigDecimal total = BigDecimal.ZERO;
                public InvoiceBuilder customer(String c) {{ this.customer = c; return this; }}
                public InvoiceBuilder line(String item, BigDecimal amount) {{
                    if (item != null && amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {{
                        lines.add(item); total = total.add(amount);
                    }}
                    return this;
                }}
                public BuiltInvoice build() {{
                    if (customer == null || customer.isBlank()) throw new IllegalStateException("customer required");
                    return new BuiltInvoice(customer, List.copyOf(lines), total);
                }}
            }}
        """).strip() + "\n",
        "BuiltInvoice.java": textwrap.dedent(f"""
            package {patterns_pkg}.builder;
            import java.math.BigDecimal;
            import java.util.List;
            public record BuiltInvoice(String customer, List<String> lines, BigDecimal total) {{}}
        """).strip() + "\n",
        "PriceComponent.java": textwrap.dedent(f"""
            package {patterns_pkg}.decorator;
            import java.math.BigDecimal;
            public interface PriceComponent {{ BigDecimal cost(); }}
        """).strip() + "\n",
        "BasePrice.java": textwrap.dedent(f"""
            package {patterns_pkg}.decorator;
            import java.math.BigDecimal;
            public final class BasePrice implements PriceComponent {{
                private final BigDecimal value;
                public BasePrice(BigDecimal value) {{ this.value = value == null ? BigDecimal.ZERO : value; }}
                @Override public BigDecimal cost() {{ return value; }}
            }}
        """).strip() + "\n",
        "PriceDecorator.java": textwrap.dedent(f"""
            package {patterns_pkg}.decorator;
            import java.math.BigDecimal;
            public abstract class PriceDecorator implements PriceComponent {{
                protected final PriceComponent wrapped;
                protected PriceDecorator(PriceComponent wrapped) {{ this.wrapped = wrapped; }}
            }}
        """).strip() + "\n",
        "TaxDecorator.java": textwrap.dedent(f"""
            package {patterns_pkg}.decorator;
            import java.math.BigDecimal;
            public final class TaxDecorator extends PriceDecorator {{
                private final BigDecimal rate;
                public TaxDecorator(PriceComponent wrapped, BigDecimal rate) {{ super(wrapped); this.rate = rate; }}
                @Override public BigDecimal cost() {{
                    if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0) return wrapped.cost();
                    return wrapped.cost().multiply(BigDecimal.ONE.add(rate));
                }}
            }}
        """).strip() + "\n",
        "ReportTemplate.java": textwrap.dedent(f"""
            package {patterns_pkg}.template;
            import java.util.ArrayList;
            import java.util.List;
            public abstract class ReportTemplate {{
                public final String generate() {{
                    List<String> sections = new ArrayList<>();
                    sections.add(header());
                    sections.addAll(body());
                    sections.add(footer());
                    return String.join("\\n", sections);
                }}
                protected abstract String header();
                protected abstract List<String> body();
                protected String footer() {{ return "END"; }}
            }}
        """).strip() + "\n",
        "SalesReportTemplate.java": textwrap.dedent(f"""
            package {patterns_pkg}.template;
            import java.util.List;
            public final class SalesReportTemplate extends ReportTemplate {{
                @Override protected String header() {{ return "SALES REPORT"; }}
                @Override protected List<String> body() {{ return List.of("row1", "row2", "row3"); }}
            }}
        """).strip() + "\n",
        "ServiceFactory.java": textwrap.dedent(f"""
            package {patterns_pkg}.factory;
            public interface ServiceFactory<T> {{ T create(String type); }}
        """).strip() + "\n",
        "NotificationServiceFactory.java": textwrap.dedent(f"""
            package {patterns_pkg}.factory;
            public final class NotificationServiceFactory implements ServiceFactory<String> {{
                @Override public String create(String type) {{
                    if (type == null) return "DEFAULT";
                    return switch (type.toUpperCase()) {{
                        case "EMAIL" -> "EmailNotification";
                        case "SMS" -> "SmsNotification";
                        case "PUSH" -> "PushNotification";
                        default -> "UnknownNotification";
                    }};
                }}
            }}
        """).strip() + "\n",
    }

    subdirs = {
        "PricingStrategy.java": "strategy",
        "StandardPricingStrategy.java": "strategy",
        "PremiumPricingStrategy.java": "strategy",
        "DiscountPricingStrategy.java": "strategy",
        "PricingContext.java": "strategy",
        "OrderObserver.java": "observer",
        "OrderSubject.java": "observer",
        "ValidationHandler.java": "chain",
        "NotNullHandler.java": "chain",
        "NotEmptyHandler.java": "chain",
        "LengthHandler.java": "chain",
        "WorkflowCommand.java": "command",
        "IncrementCommand.java": "command",
        "CounterReceiver.java": "command",
        "OrderState.java": "state",
        "DraftState.java": "state",
        "SubmittedState.java": "state",
        "CompletedState.java": "state",
        "OrderStateContext.java": "state",
        "InvoiceBuilder.java": "builder",
        "BuiltInvoice.java": "builder",
        "PriceComponent.java": "decorator",
        "BasePrice.java": "decorator",
        "PriceDecorator.java": "decorator",
        "TaxDecorator.java": "decorator",
        "ReportTemplate.java": "template",
        "SalesReportTemplate.java": "template",
        "ServiceFactory.java": "factory",
        "NotificationServiceFactory.java": "factory",
    }

    for fname, content in files.items():
        sub = subdirs[fname]
        p = ROOT / module / "src" / "main" / "java" / patterns_pkg.replace(".", "/") / sub / fname
        write_file(p, content)
        written.append(p)

    return written


def generate_pattern_tests(module: str, module_pkg: str) -> None:
    patterns_pkg = f"{module_pkg}.patterns.strategy"
    test_pkg = patterns_pkg
    test_content = textwrap.dedent(f"""
        package {test_pkg};

        import org.junit.jupiter.api.Test;
        import org.junit.jupiter.params.ParameterizedTest;
        import org.junit.jupiter.params.provider.CsvSource;

        import java.math.BigDecimal;

        import static org.junit.jupiter.api.Assertions.*;

        class PricingStrategyTest {{
            @Test
            void standardStrategyAppliesMarkup() {{
                PricingContext ctx = new PricingContext(new StandardPricingStrategy());
                assertEquals(0, new BigDecimal("105.00").compareTo(ctx.price(new BigDecimal("100"))));
            }}

            @Test
            void premiumStrategyAppliesHigherMarkup() {{
                PricingContext ctx = new PricingContext(new PremiumPricingStrategy());
                assertEquals(0, new BigDecimal("125.00").compareTo(ctx.price(new BigDecimal("100"))));
            }}

            @Test
            void discountStrategyReducesPrice() {{
                PricingContext ctx = new PricingContext(new DiscountPricingStrategy(10));
                assertEquals(0, new BigDecimal("90.00").compareTo(ctx.price(new BigDecimal("100"))));
            }}

            @Test
            void nullBaseReturnsZero() {{
                assertEquals(BigDecimal.ZERO, new StandardPricingStrategy().apply(null));
            }}

            @ParameterizedTest
            @CsvSource({{"100, 0, 100.00", "100, 50, 50.00"}})
            void discountParameterized(String base, int pct, String expected) {{
                DiscountPricingStrategy strategy = new DiscountPricingStrategy(pct);
                assertEquals(0, new BigDecimal(expected).compareTo(strategy.apply(new BigDecimal(base))));
            }}

            @Test
            void contextSwitchStrategy() {{
                PricingContext ctx = new PricingContext(new StandardPricingStrategy());
                assertEquals("STANDARD", ctx.strategyName());
                ctx.setStrategy(new PremiumPricingStrategy());
                assertEquals("PREMIUM", ctx.strategyName());
            }}
        }}
    """).strip() + "\n"
    test_path = (
        ROOT / module / "src" / "test" / "java"
        / test_pkg.replace(".", "/") / "PricingStrategyTest.java"
    )
    write_file(test_path, test_content)


def all_domains() -> list[str]:
    seen: set[str] = set()
    result: list[str] = []
    for domains in DOMAINS.values():
        for d in domains:
            if d not in seen:
                seen.add(d)
                result.append(d)
    return result


def generate_core_foundation() -> None:
    """Shared enums and base types in pit-core."""
    enum_dir = ROOT / "pit-core" / "src" / "main" / "java" / "com" / "benchmark" / "pit" / "core" / "enums"
    for domain in all_domains():
        write_file(enum_dir / f"{domain.capitalize()}Status.java", generate_enum(domain))

    # Base types
    base_pkg = "com.benchmark.pit.core.base"
    write_file(
        ROOT / "pit-core" / "src" / "main" / "java" / "com" / "benchmark" / "pit" / "core" / "base" / "Identifiable.java",
        textwrap.dedent("""
            package com.benchmark.pit.core.base;
            public interface Identifiable<T> {
                T getId();
                void setId(T id);
                default boolean hasId() { return getId() != null; }
            }
        """).strip() + "\n",
    )
    write_file(
        ROOT / "pit-core" / "src" / "main" / "java" / "com" / "benchmark" / "pit" / "core" / "base" / "AuditableEntity.java",
        textwrap.dedent("""
            package com.benchmark.pit.core.base;
            import java.time.LocalDateTime;
            public abstract class AuditableEntity implements Identifiable<Long> {
                private Long id;
                private LocalDateTime createdAt;
                private LocalDateTime updatedAt;
                private String createdBy;
                private String updatedBy;

                protected AuditableEntity() {
                    this.createdAt = LocalDateTime.now();
                    this.updatedAt = this.createdAt;
                }

                @Override public Long getId() { return id; }
                @Override public void setId(Long id) { this.id = id; }

                public LocalDateTime getCreatedAt() { return createdAt; }
                public void setCreatedAt(LocalDateTime createdAt) {
                    if (createdAt != null) this.createdAt = createdAt;
                }
                public LocalDateTime getUpdatedAt() { return updatedAt; }
                public void touch(String user) {
                    if (user == null || user.isBlank()) return;
                    this.updatedAt = LocalDateTime.now();
                    this.updatedBy = user;
                }
                public String getCreatedBy() { return createdBy; }
                public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
                public String getUpdatedBy() { return updatedBy; }

                public boolean isStale(int days) {
                    if (updatedAt == null || days < 0) return true;
                    return updatedAt.isBefore(LocalDateTime.now().minusDays(days));
                }
            }
        """).strip() + "\n",
    )


PER_DOMAIN_COUNT: dict[str, int] = {
    "pit-core": 9,
    "pit-domain": 10,
    "pit-services": 9,
    "pit-workflow": 9,
    "pit-analytics": 10,
}


def build_specs() -> list[ClassSpec]:
    specs: list[ClassSpec] = []
    idx = 0
    for module, domains in DOMAINS.items():
        per_domain = PER_DOMAIN_COUNT[module]
        for domain in domains:
            for j in range(per_domain):
                pattern = PATTERNS[idx % len(PATTERNS)]
                suffix = SUFFIXES[idx % len(SUFFIXES)]
                name = f"{domain.capitalize()}{pattern}{suffix}{idx:04d}"
                specs.append(ClassSpec(
                    module=module,
                    domain=domain,
                    name=name,
                    index=idx,
                    pattern=pattern,
                    weak_tests=idx % 3 == 0,
                ))
                idx += 1
    return specs


def main() -> None:
    print("Generating PIT mutation benchmark sources...")
    generate_core_foundation()

    specs = build_specs()
    main_count = 0
    test_count = 0

    for spec in specs:
        module_pkg = MODULES[spec.module]
        main_path = (
            ROOT / spec.module / "src" / "main" / "java"
            / module_pkg.replace(".", "/") / spec.domain / "impl" / f"{spec.name}.java"
        )
        write_file(main_path, generate_main_class(spec))
        main_count += 1

        # Interface and exception
        iface_path = (
            ROOT / spec.module / "src" / "main" / "java"
            / module_pkg.replace(".", "/") / spec.domain / "api"
            / f"{spec.domain.capitalize()}ServiceContract.java"
        )
        if not iface_path.exists():
            write_file(iface_path, generate_interface(module_pkg, spec.domain))
            main_count += 1

        exc_path = (
            ROOT / spec.module / "src" / "main" / "java"
            / module_pkg.replace(".", "/") / spec.domain / "exception"
            / f"{spec.domain.capitalize()}Exception.java"
        )
        if not exc_path.exists():
            write_file(exc_path, generate_exception(module_pkg, spec.domain))
            main_count += 1

        # Tests - always weak + strong for reachability
        for ti, weak in enumerate([True, False]):
            test_path = (
                ROOT / spec.module / "src" / "test" / "java"
                / module_pkg.replace(".", "/") / spec.domain / "impl"
                / f"{spec.name}{'Weak' if weak else 'Strong'}Test.java"
            )
            write_file(test_path, generate_test_class(spec, ti, weak))
            test_count += 1

        # Extra parameterized test for every 2nd class
        if spec.index % 2 == 0:
            extra_test_path = (
                ROOT / spec.module / "src" / "test" / "java"
                / module_pkg.replace(".", "/") / spec.domain / "impl"
                / f"{spec.name}ExtraTest.java"
            )
            write_file(extra_test_path, generate_extra_test(spec))
            test_count += 1

    # Pattern classes per module
    for module, module_pkg in MODULES.items():
        generate_pattern_classes(module, module_pkg)
        generate_pattern_tests(module, module_pkg)
        test_count += 5

    print(f"Generated {main_count} main classes, {test_count} test classes from {len(specs)} specs")
    print("Done.")


def generate_extra_test(spec: ClassSpec) -> str:
    module_pkg = MODULES[spec.module]
    test_pkg = f"{module_pkg}.{spec.domain}.impl"
    return textwrap.dedent(f"""
        package {test_pkg};

        import org.junit.jupiter.params.ParameterizedTest;
        import org.junit.jupiter.params.provider.CsvSource;
        import java.math.BigDecimal;
        import static org.junit.jupiter.api.Assertions.*;

        class {spec.name}ExtraTest {{
            private final {spec.name} subject = new {spec.name}({spec.index});

            @ParameterizedTest
            @CsvSource({{
                "10, 5, false, 10",
                "10, 5, true, 35",
                "0, 0, false, 0",
                "500, 10, true, 1000"
            }})
            void evaluateScoreParameterized(int base, int mod, boolean premium, int minExpected) {{
                int score = subject.evaluateScore(base, mod, premium);
                assertTrue(score >= minExpected || score == 0);
            }}

            @ParameterizedTest
            @CsvSource({{
                "100, 0, 100.00",
                "100, 10, 90.00",
                "50, 50, 25.00"
            }})
            void discountParameterized(String price, int pct, String expected) {{
                BigDecimal result = subject.applyDiscount(new BigDecimal(price), pct);
                assertEquals(0, new BigDecimal(expected).compareTo(result));
            }}
        }}
    """).strip() + "\n"


if __name__ == "__main__":
    main()
