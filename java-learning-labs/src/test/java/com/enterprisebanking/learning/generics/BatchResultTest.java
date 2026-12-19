package com.enterprisebanking.learning.generics;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BatchResultTest {

    @Test
    void acceptsSubtypeCollectionsThroughExtendsProducer() {
        List<Integer> source = List.of(10, 20, 30);

        BatchResult<Number> result = BatchResult.from(source);

        assertEquals(List.of(10, 20, 30), result.accepted());
        assertEquals(List.of(), result.rejected());
    }

    @Test
    void copiesValuesIntoSupertypeConsumer() {
        BatchResult<String> result = BatchResult.from(List.of("TRANSFER-1", "TRANSFER-2"));
        List<Object> destination = new ArrayList<>();

        result.copyAcceptedTo(destination);

        assertEquals(List.of("TRANSFER-1", "TRANSFER-2"), destination);
    }

    @Test
    void mapsAcceptedAndRejectedValuesWithProducerAndConsumerVariance() {
        BatchResult<String> source = new BatchResult<>(
                List.of("125.50", "200.00"),
                List.of(new BatchResult.Rejection<>("invalid-amount", "INVALID_AMOUNT")));

        BatchResult<BigDecimal> mapped = source.map(BigDecimal::new);

        assertEquals(List.of(new BigDecimal("125.50"), new BigDecimal("200.00")),
                mapped.accepted());
        assertEquals(new BigDecimal("invalid-amount"), mapped.rejected().getFirst().item());
        assertEquals("INVALID_AMOUNT", mapped.rejected().getFirst().code());
    }

    @Test
    void combinesHeterogeneousBatchesIntoCommonSupertype() {
        BatchResult<Integer> integerBatch = BatchResult.from(List.of(1, 2));
        BatchResult<Double> decimalBatch = BatchResult.from(List.of(3.5, 4.5));

        BatchResult<Number> combined = BatchResult.combine(List.of(integerBatch, decimalBatch));

        assertEquals(List.of(1, 2, 3.5, 4.5), combined.accepted());
    }

    @Test
    void preservesRejectedItemsWhenCombiningHeterogeneousBatches() {
        BatchResult<Integer> first = new BatchResult<>(
                List.of(1),
                List.of(new BatchResult.Rejection<>(-1, "NEGATIVE")));
        BatchResult<Double> second = new BatchResult<>(
                List.of(2.5),
                List.of(new BatchResult.Rejection<>(0.0, "ZERO")));

        BatchResult<Number> combined = BatchResult.combine(List.of(first, second));

        assertEquals(2, combined.rejected().size());
        assertEquals(-1, combined.rejected().get(0).item());
        assertEquals(0.0, combined.rejected().get(1).item());
    }

    @Test
    void exposesUnmodifiableDefensiveCopies() {
        List<String> accepted = new ArrayList<>(List.of("TRANSFER-3"));
        List<BatchResult.Rejection<String>> rejected = new ArrayList<>(
                List.of(new BatchResult.Rejection<>("TRANSFER-4", "INVALID")));

        BatchResult<String> result = new BatchResult<>(accepted, rejected);
        accepted.add("TRANSFER-5");
        rejected.clear();

        assertEquals(List.of("TRANSFER-3"), result.accepted());
        assertEquals(1, result.rejected().size());
        assertThrows(UnsupportedOperationException.class,
                () -> result.accepted().add("TRANSFER-6"));
        assertThrows(UnsupportedOperationException.class,
                () -> result.rejected().clear());
    }

    @Test
    void validatesNullsAndBlankRejectionCodes() {
        assertThrows(NullPointerException.class, () -> new BatchResult<>(null, List.of()));
        assertThrows(NullPointerException.class, () -> new BatchResult<>(List.of(), null));
        assertThrows(NullPointerException.class,
                () -> new BatchResult.Rejection<String>(null, "INVALID"));
        assertThrows(IllegalArgumentException.class,
                () -> new BatchResult.Rejection<>("TRANSFER-7", " "));
        assertThrows(NullPointerException.class,
                () -> BatchResult.from(java.util.Arrays.asList("TRANSFER-8", null)));
    }

    @Test
    void combinesEmptyBatchesWithoutLosingGenericType() {
        BatchResult<Number> combined = BatchResult.combine(List.of(
                BatchResult.<Integer>from(List.of()),
                BatchResult.<Double>from(List.of())));

        assertEquals(Map.of("accepted", 0, "rejected", 0),
                Map.of("accepted", combined.accepted().size(),
                        "rejected", combined.rejected().size()));
    }
}
