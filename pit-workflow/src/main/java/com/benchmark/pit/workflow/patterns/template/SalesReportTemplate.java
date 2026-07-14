package com.benchmark.pit.workflow.patterns.template;
import java.util.List;
public final class SalesReportTemplate extends ReportTemplate {
    @Override protected String header() { return "SALES REPORT"; }
    @Override protected List<String> body() { return List.of("row1", "row2", "row3"); }
}
