package com.enterprisebanking.learning.collections;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferReferenceIndexTest {

    @Test
    void registersNewReferenceAndReturnsOriginalForSameFingerprint() {
        TransferReferenceIndex index = new TransferReferenceIndex();
        UUID originalTransferId = UUID.randomUUID();

        assertTrue(index.register("IDEMP-1001", "sha256:synthetic-payload-a", originalTransferId));
        assertFalse(index.register("IDEMP-1001", "sha256:synthetic-payload-a", UUID.randomUUID()));

        TransferReferenceIndex.Registration registration =
                index.find("IDEMP-1001").orElseThrow();
        assertEquals(originalTransferId, registration.transferId());
        assertEquals(TransferReferenceIndex.Status.IN_PROGRESS, registration.status());
    }

    @Test
    void rejectsReusingReferenceWithDifferentPayloadFingerprint() {
        TransferReferenceIndex index = new TransferReferenceIndex();
        index.register("IDEMP-1002", "sha256:payload-a", UUID.randomUUID());

        assertThrows(IdempotencyConflictException.class,
                () -> index.register("IDEMP-1002", "sha256:payload-b", UUID.randomUUID()));
    }

    @Test
    void completionIsIdempotentAndPreservesRegistrationIdentity() {
        TransferReferenceIndex index = new TransferReferenceIndex();
        UUID transferId = UUID.randomUUID();
        index.register("IDEMP-1003", "sha256:payload-c", transferId);

        TransferReferenceIndex.Registration first = index.complete("IDEMP-1003");
        TransferReferenceIndex.Registration second = index.complete("IDEMP-1003");

        assertEquals(first, second);
        assertEquals(transferId, second.transferId());
        assertEquals(TransferReferenceIndex.Status.COMPLETED, second.status());
    }

    @Test
    void rejectsCompletionForUnknownReference() {
        TransferReferenceIndex index = new TransferReferenceIndex();

        assertThrows(IllegalArgumentException.class,
                () -> index.complete("IDEMP-MISSING"));
    }

    @Test
    void snapshotIsAnImmutableCopy() {
        TransferReferenceIndex index = new TransferReferenceIndex();
        index.register("IDEMP-1004", "sha256:payload-d", UUID.randomUUID());

        Map<String, TransferReferenceIndex.Registration> snapshot = index.snapshot();

        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.put("IDEMP-OTHER",
                        new TransferReferenceIndex.Registration(
                                "sha256:other", UUID.randomUUID(),
                                TransferReferenceIndex.Status.IN_PROGRESS)));
        index.register("IDEMP-1005", "sha256:payload-e", UUID.randomUUID());
        assertEquals(1, snapshot.size());
        assertEquals(2, index.size());
    }

    @Test
    void concurrentRegistrationAllowsOnlyOneWinnerForSameKeyAndPayload() throws Exception {
        TransferReferenceIndex index = new TransferReferenceIndex();
        int contenders = 32;
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < contenders; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return index.register(
                            "IDEMP-CONCURRENT",
                            "sha256:same-payload",
                            UUID.randomUUID());
                }));
            }

            ready.await();
            start.countDown();

            long winners = 0;
            for (Future<Boolean> result : results) {
                if (result.get(5, TimeUnit.SECONDS)) {
                    winners++;
                }
            }

            assertEquals(1L, winners);
            assertEquals(1, index.size());
            assertEquals(TransferReferenceIndex.Status.IN_PROGRESS,
                    index.find("IDEMP-CONCURRENT").orElseThrow().status());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void validatesKeysFingerprintsAndTransferIds() {
        TransferReferenceIndex index = new TransferReferenceIndex();

        assertThrows(NullPointerException.class,
                () -> index.register(null, "sha256:payload", UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,
                () -> index.register(" ", "sha256:payload", UUID.randomUUID()));
        assertThrows(NullPointerException.class,
                () -> index.register("IDEMP-1006", null, UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,
                () -> index.register("IDEMP-1006", " ", UUID.randomUUID()));
        assertThrows(NullPointerException.class,
                () -> index.register("IDEMP-1006", "sha256:payload", null));
        assertFalse(index.find("IDEMP-UNKNOWN").isPresent());
    }
}
