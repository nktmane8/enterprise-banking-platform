package com.enterprisebanking.outbox;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxDispatchSchedulerTest {

    @Test
    void createsUniqueWorkerIdentityAndDispatchesConfiguredBatch() {
        OutboxDispatchService service = mock(OutboxDispatchService.class);
        OutboxDispatchScheduler first = new OutboxDispatchScheduler(
                service, "worker-pod", 25, Duration.ofSeconds(30));
        OutboxDispatchScheduler second = new OutboxDispatchScheduler(
                service, "worker-pod", 25, Duration.ofSeconds(30));
        when(service.dispatchBatch(anyString(), eq(25), eq(Duration.ofSeconds(30))))
                .thenReturn(new DispatchBatchResult(0, 0, 0, 0));

        first.dispatchDueEvents();
        second.dispatchDueEvents();

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(service, org.mockito.Mockito.times(2))
                .dispatchBatch(captor.capture(), eq(25), eq(Duration.ofSeconds(30)));
        assertNotEquals(captor.getAllValues().get(0), captor.getAllValues().get(1));
        org.junit.jupiter.api.Assertions.assertTrue(
                captor.getAllValues().stream().allMatch(id -> id.startsWith("worker-pod:")));
    }

    @Test
    void rejectsInvalidWorkerPrefixBatchSizeAndLease() {
        OutboxDispatchService service = mock(OutboxDispatchService.class);

        assertThrows(IllegalArgumentException.class,
                () -> new OutboxDispatchScheduler(service, " ", 1, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxDispatchScheduler(service, "worker", 0, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxDispatchScheduler(service, "worker", 1_001, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxDispatchScheduler(service, "worker", 1, Duration.ZERO));
    }
}
