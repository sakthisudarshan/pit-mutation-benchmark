package com.benchmark.pit.core.patterns.state;
public final class DraftState implements OrderState {
    @Override public String handle() { return "DRAFT"; }
    @Override public OrderState next() { return new SubmittedState(); }
}
