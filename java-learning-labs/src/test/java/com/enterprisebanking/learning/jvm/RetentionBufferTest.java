package com.enterprisebanking.learning.jvm;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetentionBufferTest {

    @Test
    void retainsOnlyTheConfiguredNumberOfStrongReferences() {
        RetentionBuffer<String> buffer = new RetentionBuffer<>(2);

        assertNull(buffer.retain("event-1"));
        assertNull(buffer.retain("event-2"));
        assertEquals("event-1", buffer.retain("event-3"));

        assertEquals(2, buffer.size());
        assertEquals(List.of("event-2", "event-3"), buffer.snapshot());
    }

    @Test
    void snapshotIsImmutableAndReleaseRemovesRetainedReferences() {
        RetentionBuffer<String> buffer = new RetentionBuffer<>(2);
        buffer.retain("customer-1");
        buffer.retain("customer-2");

        List<String> snapshot = buffer.snapshot();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("customer-3"));

        buffer.releaseAll();
        assertEquals(0, buffer.size());
        assertEquals(List.of("customer-1", "customer-2"), snapshot);
        assertEquals(List.of(), buffer.snapshot());
    }

    @Test
    void rejectsInvalidCapacityAndNullValues() {
        assertThrows(IllegalArgumentException.class, () -> new RetentionBuffer<>(0));
        assertThrows(NullPointerException.class, () -> new RetentionBuffer<String>(1).retain(null));
    }
}
