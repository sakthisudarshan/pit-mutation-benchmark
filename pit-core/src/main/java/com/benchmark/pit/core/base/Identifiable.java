package com.benchmark.pit.core.base;
public interface Identifiable<T> {
    T getId();
    void setId(T id);
    default boolean hasId() { return getId() != null; }
}
