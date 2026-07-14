package com.benchmark.pit.workflow.patterns.state;
public final class CompletedState implements OrderState {
    @Override public String handle() { return "COMPLETED"; }
    @Override public OrderState next() { return this; }
}
