package com.benchmark.pit.analytics.patterns.builder;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
public final class InvoiceBuilder {
    private String customer;
    private final List<String> lines = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;
    public InvoiceBuilder customer(String c) { this.customer = c; return this; }
    public InvoiceBuilder line(String item, BigDecimal amount) {
        if (item != null && amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            lines.add(item); total = total.add(amount);
        }
        return this;
    }
    public BuiltInvoice build() {
        if (customer == null || customer.isBlank()) throw new IllegalStateException("customer required");
        return new BuiltInvoice(customer, List.copyOf(lines), total);
    }
}
