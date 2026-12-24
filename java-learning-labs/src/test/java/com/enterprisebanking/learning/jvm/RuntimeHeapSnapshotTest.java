package com.enterprisebanking.learning.jvm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RuntimeHeapSnapshotTest {

    @Test
    void capturesNonNegativeHeapCounters() {
        RuntimeHeapSnapshot snapshot = RuntimeHeapSnapshot.capture();

        assertTrue(snapshot.usedBytes() >= 0);
        assertTrue(snapshot.committedBytes() > 0);
        assertTrue(snapshot.maxBytes() > 0);
        assertTrue(snapshot.freeCommittedBytes() >= 0);
        assertTrue(snapshot.remainingHeapCapacityBytes() >= 0);
    }

    @Test
    void reportsAvailableCapacityWithoutNegativeValues() {
        RuntimeHeapSnapshot synthetic = new RuntimeHeapSnapshot(150, 200, 300);

        assertTrue(synthetic.freeCommittedBytes() == 50);
        assertTrue(synthetic.remainingHeapCapacityBytes() == 150);
    }
}
