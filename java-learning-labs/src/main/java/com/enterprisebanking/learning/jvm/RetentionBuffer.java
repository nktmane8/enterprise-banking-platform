package com.enterprisebanking.learning.jvm;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

/**
 * Small, deliberately single-threaded teaching example showing how a live
 * collection retains references and how a bound limits the retained count.
 *
 * This is not a production cache or a thread-safe collection.
 */
public final class RetentionBuffer<T> {

    private final int capacity;
    private final ArrayDeque<T> retained = new ArrayDeque<>();

    public RetentionBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    /**
     * Retains the new value and evicts the oldest value when already full.
     * The returned value is the evicted reference, or null when no eviction
     * was needed.
     */
    public T retain(T value) {
        Objects.requireNonNull(value, "value must not be null");
        T evicted = retained.size() == capacity ? retained.removeFirst() : null;
        retained.addLast(value);
        return evicted;
    }

    public int size() {
        return retained.size();
    }

    public int capacity() {
        return capacity;
    }

    /** Returns an immutable point-in-time view of the retained references. */
    public List<T> snapshot() {
        return List.copyOf(retained);
    }

    /** Removes this buffer's strong references to all retained values. */
    public void releaseAll() {
        retained.clear();
    }
}
