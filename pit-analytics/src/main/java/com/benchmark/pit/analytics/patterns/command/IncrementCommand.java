package com.benchmark.pit.analytics.patterns.command;
public final class IncrementCommand implements WorkflowCommand {
    private final CounterReceiver receiver;
    private int previous;
    public IncrementCommand(CounterReceiver receiver) { this.receiver = receiver; }
    @Override public boolean execute() { previous = receiver.get(); receiver.increment(); return true; }
    @Override public void undo() { receiver.set(previous); }
}
