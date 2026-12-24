package com.enterprisebanking.learning.jvm;

/**
 * Approximate Java-heap counters sampled from the current JVM.
 *
 * These values describe the Java heap only, not total process RSS or
 * container memory. A sample is observational and may change immediately.
 */
public record RuntimeHeapSnapshot(long usedBytes, long committedBytes, long maxBytes) {

    public static RuntimeHeapSnapshot capture() {
        Runtime runtime = Runtime.getRuntime();
        long committed = runtime.totalMemory();
        long free = runtime.freeMemory();
        long used = Math.max(0L, committed - free);
        return new RuntimeHeapSnapshot(used, committed, runtime.maxMemory());
    }

    public long freeCommittedBytes() {
        return Math.max(0L, committedBytes - usedBytes);
    }

    public long remainingHeapCapacityBytes() {
        return Math.max(0L, maxBytes - usedBytes);
    }
}
