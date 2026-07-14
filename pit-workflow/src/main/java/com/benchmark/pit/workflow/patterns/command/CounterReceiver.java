package com.benchmark.pit.workflow.patterns.command;
public final class CounterReceiver {
    private int value;
    public void increment() { value++; }
    public void set(int v) { value = v; }
    public int get() { return value; }
}
