package com.benchmark.pit.services.patterns.state;
public final class SubmittedState implements OrderState {
    @Override public String handle() { return "SUBMITTED"; }
    @Override public OrderState next() { return new CompletedState(); }
}
