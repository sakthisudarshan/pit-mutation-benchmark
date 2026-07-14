package com.benchmark.pit.domain.patterns.state;
public final class OrderStateContext {
    private OrderState state = new DraftState();
    public String advance() { state = state.next(); return state.handle(); }
    public String current() { return state.handle(); }
}
