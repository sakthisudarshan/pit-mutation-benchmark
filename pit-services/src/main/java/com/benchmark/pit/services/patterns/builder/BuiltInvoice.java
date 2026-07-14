package com.benchmark.pit.services.patterns.builder;
import java.math.BigDecimal;
import java.util.List;
public record BuiltInvoice(String customer, List<String> lines, BigDecimal total) {}
