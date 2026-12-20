package com.enterprisebanking.learning.streams;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionAnalyticsTest {

    private static final List<TransactionRecord> RECORDS = List.of(
            record("TX-001", "ACC-1", TransactionRecord.Type.DEBIT,
                    TransactionRecord.Status.SETTLED, "10.25"),
            record("TX-002", "ACC-1", TransactionRecord.Type.DEBIT,
                    TransactionRecord.Status.PENDING, "20.00"),
            record("TX-003", "ACC-1", TransactionRecord.Type.CREDIT,
                    TransactionRecord.Status.SETTLED, "100.00"),
            record("TX-004", "ACC-2", TransactionRecord.Type.DEBIT,
                    TransactionRecord.Status.SETTLED, "5.75"),
            record("TX-005", "ACC-2", TransactionRecord.Type.DEBIT,
                    TransactionRecord.Status.SETTLED, "5.75"),
            record("TX-006", "ACC-3", TransactionRecord.Type.DEBIT,
                    TransactionRecord.Status.FAILED, "50.00"));

    @Test
    void groupsOnlySettledDebitsAndKeepsAccountKeysSorted() {
        Map<String, List<TransactionRecord>> grouped =
                TransactionAnalytics.settledDebitsByAccount(RECORDS);

        assertEquals(List.of("ACC-1", "ACC-2"), List.copyOf(grouped.keySet()));
        assertEquals(List.of("TX-001"), transactionIds(grouped.get("ACC-1")));
        assertEquals(List.of("TX-004", "TX-005"), transactionIds(grouped.get("ACC-2")));
    }

    @Test
    void groupsAndReducesExactAmountsPerAccount() {
        Map<String, BigDecimal> totals =
                TransactionAnalytics.settledDebitTotalsByAccount(RECORDS);

        assertMoney("10.25", totals.get("ACC-1"));
        assertMoney("11.50", totals.get("ACC-2"));
        assertTrue(!totals.containsKey("ACC-3"));
        assertThrows(UnsupportedOperationException.class,
                () -> totals.put("ACC-4", new BigDecimal("1.00")));
    }

    @Test
    void countsEveryStatusIncludingOnlyStatusesPresent() {
        Map<TransactionRecord.Status, Long> counts =
                TransactionAnalytics.countByStatus(RECORDS);

        assertEquals(4L, counts.get(TransactionRecord.Status.SETTLED));
        assertEquals(1L, counts.get(TransactionRecord.Status.PENDING));
        assertEquals(1L, counts.get(TransactionRecord.Status.FAILED));
        assertThrows(UnsupportedOperationException.class,
                () -> counts.put(TransactionRecord.Status.SETTLED, 0L));
    }

    @Test
    void partitionsSettledRecordsAtInclusiveThreshold() {
        Map<Boolean, List<TransactionRecord>> partitions =
                TransactionAnalytics.partitionSettledByAmount(
                        RECORDS, new BigDecimal("10.25"));

        assertEquals(List.of("TX-001", "TX-003"),
                transactionIds(partitions.get(true)));
        assertEquals(List.of("TX-004", "TX-005"),
                transactionIds(partitions.get(false)));
        assertEquals(2, partitions.size());
        assertThrows(UnsupportedOperationException.class,
                () -> partitions.get(true).add(RECORDS.get(0)));
    }

    @Test
    void returnsTopDebitsWithDeterministicTieBreakAndImmutableResult() {
        List<TransactionRecord> top =
                TransactionAnalytics.topSettledDebits(RECORDS, 2);

        assertEquals(List.of("TX-001", "TX-004"), transactionIds(top));
        assertThrows(UnsupportedOperationException.class, () -> top.add(RECORDS.get(0)));
        assertEquals(List.of(), TransactionAnalytics.topSettledDebits(RECORDS, 0));
    }

    @Test
    void reduceAndCustomCollectorProduceSameExactTotal() {
        BigDecimal reduced = TransactionAnalytics.totalSettledDebitAmount(RECORDS);
        TransactionAmountSummary summary =
                TransactionAnalytics.summarizeSettledDebits(RECORDS);

        assertMoney("21.75", reduced);
        assertMoney("21.75", summary.totalAmount());
        assertEquals(3L, summary.transactionCount());
    }

    @Test
    void customCollectorCombinesParallelPartitionsCorrectly() {
        TransactionAmountSummary sequential = RECORDS.stream()
                .collect(TransactionAnalytics.settledDebitSummaryCollector());
        TransactionAmountSummary parallel = RECORDS.parallelStream()
                .collect(TransactionAnalytics.settledDebitSummaryCollector());

        assertEquals(sequential, parallel);
        assertMoney("21.75", parallel.totalAmount());
        assertEquals(3L, parallel.transactionCount());
    }

    @Test
    void emptyInputProducesIdentityResults() {
        assertTrue(TransactionAnalytics.settledDebitTotalsByAccount(List.of()).isEmpty());
        assertTrue(TransactionAnalytics.countByStatus(List.of()).isEmpty());
        assertMoney("0", TransactionAnalytics.totalSettledDebitAmount(List.of()));
        assertEquals(new TransactionAmountSummary(BigDecimal.ZERO, 0L),
                TransactionAnalytics.summarizeSettledDebits(List.of()));
    }

    @Test
    void rejectsNullCollectionsAndNullElementsAtBoundary() {
        assertThrows(NullPointerException.class,
                () -> TransactionAnalytics.countByStatus(null));
        assertThrows(NullPointerException.class,
                () -> TransactionAnalytics.countByStatus(Arrays.asList(RECORDS.get(0), null)));
    }

    @Test
    void validatesThresholdAndLimit() {
        assertThrows(NullPointerException.class,
                () -> TransactionAnalytics.partitionSettledByAmount(RECORDS, null));
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalytics.partitionSettledByAmount(
                        RECORDS, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalytics.topSettledDebits(RECORDS, -1));
    }

    @Test
    void transactionRecordRejectsInvalidDomainValues() {
        assertThrows(IllegalArgumentException.class,
                () -> record(" ", "ACC-1", TransactionRecord.Type.DEBIT,
                        TransactionRecord.Status.SETTLED, "1.00"));
        assertThrows(IllegalArgumentException.class,
                () -> record("TX-1", " ", TransactionRecord.Type.DEBIT,
                        TransactionRecord.Status.SETTLED, "1.00"));
        assertThrows(IllegalArgumentException.class,
                () -> record("TX-1", "ACC-1", TransactionRecord.Type.DEBIT,
                        TransactionRecord.Status.SETTLED, "0.00"));
        assertThrows(NullPointerException.class,
                () -> new TransactionRecord("TX-1", "ACC-1",
                        TransactionRecord.Type.DEBIT, TransactionRecord.Status.SETTLED,
                        null, Instant.parse("2026-01-01T00:00:00Z")));
    }

    private static TransactionRecord record(
            String transactionId,
            String accountId,
            TransactionRecord.Type type,
            TransactionRecord.Status status,
            String amount) {

        return new TransactionRecord(
                transactionId,
                accountId,
                type,
                status,
                new BigDecimal(amount),
                Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static List<String> transactionIds(List<TransactionRecord> records) {
        return records.stream().map(TransactionRecord::transactionId).toList();
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
