package com.benchmark.pit.services.patterns.state;
public final class DraftState implements OrderState {
    @Override public String handle() { return "DRAFT"; }
    @Override public OrderState next() { return new SubmittedState(); }
}
