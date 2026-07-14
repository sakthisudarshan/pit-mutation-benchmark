package com.benchmark.pit.analytics.patterns.observer;
import java.util.ArrayList;
import java.util.List;
public final class OrderSubject {
    private final List<OrderObserver> observers = new ArrayList<>();
    private String state = "NEW";
    public void subscribe(OrderObserver o) { if (o != null) observers.add(o); }
    public void setState(String state) {
        if (state == null || state.isBlank()) return;
        this.state = state;
        for (OrderObserver o : observers) o.onEvent(state);
    }
    public String getState() { return state; }
}
