package com.benchmark.pit.analytics.patterns.template;
import java.util.ArrayList;
import java.util.List;
public abstract class ReportTemplate {
    public final String generate() {
        List<String> sections = new ArrayList<>();
        sections.add(header());
        sections.addAll(body());
        sections.add(footer());
        return String.join("\n", sections);
    }
    protected abstract String header();
    protected abstract List<String> body();
    protected String footer() { return "END"; }
}
