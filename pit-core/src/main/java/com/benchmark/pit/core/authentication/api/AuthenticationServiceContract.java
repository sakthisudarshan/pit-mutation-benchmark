package com.benchmark.pit.core.authentication.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service contract interface for authentication.
 */
public interface AuthenticationServiceContract {

    String process(String input);

    BigDecimal calculate(BigDecimal amount, int factor);

    boolean validate(String value);

    Optional<String> resolve(String key);

    List<String> transform(List<String> items);

    default int defaultPriority() {
        return 5;
    }
}
