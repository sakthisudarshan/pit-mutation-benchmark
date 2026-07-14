package com.benchmark.pit.services.patterns.state;
public final class CompletedState implements OrderState {
    @Override public String handle() { return "COMPLETED"; }
    @Override public OrderState next() { return this; }
}
