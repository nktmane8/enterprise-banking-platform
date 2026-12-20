package com.enterprisebanking.learning.streams;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/**
 * Stream API examples over an in-memory snapshot of synthetic transaction records.
 *
 * <p>This class demonstrates querying and aggregation. It does not authorize,
 * reserve, persist, settle or execute a financial transaction.</p>
 */
public final class TransactionAnalytics {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private static final Comparator<TransactionRecord> TOP_DEBITS_ORDER =
            Comparator.comparing(TransactionRecord::amount)
                    .reversed()
                    .thenComparing(TransactionRecord::transactionId);

    private TransactionAnalytics() {
    }

    /**
     * Groups settled debit records by account. Account keys are sorted and each
     * returned list is immutable and retains source encounter order.
     */
    public static Map<String, List<TransactionRecord>> settledDebitsByAccount(
            List<TransactionRecord> records) {

        Map<String, List<TransactionRecord>> grouped = snapshot(records).stream()
                .filter(TransactionAnalytics::isSettledDebit)
                .collect(Collectors.groupingBy(
                        TransactionRecord::accountId,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                List::copyOf)));

        return Collections.unmodifiableMap(grouped);
    }

    /**
     * Uses groupingBy with a downstream reducing collector to calculate exact
     * BigDecimal debit totals. The returned map is sorted by account ID.
     */
    public static Map<String, BigDecimal> settledDebitTotalsByAccount(
            List<TransactionRecord> records) {

        Map<String, BigDecimal> totals = snapshot(records).stream()
                .filter(TransactionAnalytics::isSettledDebit)
                .collect(Collectors.groupingBy(
                        TransactionRecord::accountId,
                        TreeMap::new,
                        Collectors.reducing(
                                ZERO,
                                TransactionRecord::amount,
                                BigDecimal::add)));

        return Collections.unmodifiableMap(totals);
    }

    /** Counts records by status using an EnumMap-backed grouping collector. */
    public static Map<TransactionRecord.Status, Long> countByStatus(
            List<TransactionRecord> records) {

        Map<TransactionRecord.Status, Long> counts = snapshot(records).stream()
                .collect(Collectors.groupingBy(
                        TransactionRecord::status,
                        () -> new EnumMap<>(TransactionRecord.Status.class),
                        Collectors.counting()));

        return Collections.unmodifiableMap(counts);
    }

    /**
     * Partitions settled records by whether amount is greater than or equal to
     * the supplied positive threshold. Both Boolean keys are always present.
     */
    public static Map<Boolean, List<TransactionRecord>> partitionSettledByAmount(
            List<TransactionRecord> records,
            BigDecimal threshold) {

        Objects.requireNonNull(threshold, "threshold must not be null");
        if (threshold.signum() <= 0) {
            throw new IllegalArgumentException("threshold must be greater than zero");
        }

        Map<Boolean, List<TransactionRecord>> partitions = snapshot(records).stream()
                .filter(record -> record.status() == TransactionRecord.Status.SETTLED)
                .collect(Collectors.partitioningBy(
                        record -> record.amount().compareTo(threshold) >= 0));

        return Map.of(
                true, List.copyOf(partitions.get(true)),
                false, List.copyOf(partitions.get(false)));
    }

    /**
     * Returns the largest settled debits first. Equal amounts are ordered by
     * transaction ID so results are deterministic.
     */
    public static List<TransactionRecord> topSettledDebits(
            List<TransactionRecord> records,
            int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException("limit must not be negative");
        }

        return snapshot(records).stream()
                .filter(TransactionAnalytics::isSettledDebit)
                .sorted(TOP_DEBITS_ORDER)
                .limit(limit)
                .toList();
    }

    /** Uses reduce for an immutable BigDecimal aggregation. */
    public static BigDecimal totalSettledDebitAmount(List<TransactionRecord> records) {
        return snapshot(records).stream()
                .filter(TransactionAnalytics::isSettledDebit)
                .map(TransactionRecord::amount)
                .reduce(ZERO, BigDecimal::add);
    }

    /**
     * Uses a custom non-concurrent collector. Each parallel partition receives
     * its own accumulator; the combiner merges partial totals and counts.
     */
    public static TransactionAmountSummary summarizeSettledDebits(
            List<TransactionRecord> records) {

        return snapshot(records).stream().collect(settledDebitSummaryCollector());
    }

    /**
     * Exposed for the lesson so the same collector can be compared on
     * sequential and parallel streams. It deliberately declares no
     * CONCURRENT characteristic.
     */
    public static Collector<TransactionRecord, ?, TransactionAmountSummary>
    settledDebitSummaryCollector() {

        Supplier<AmountAccumulator> supplier = AmountAccumulator::new;
        BiConsumer<AmountAccumulator, TransactionRecord> accumulator = (state, record) -> {
            Objects.requireNonNull(record, "stream must not contain null records");
            if (isSettledDebit(record)) {
                state.add(record.amount());
            }
        };
        BinaryOperator<AmountAccumulator> combiner = (left, right) -> {
            left.merge(right);
            return left;
        };
        Function<AmountAccumulator, TransactionAmountSummary> finisher =
                AmountAccumulator::finish;

        return Collector.of(supplier, accumulator, combiner, finisher);
    }

    private static boolean isSettledDebit(TransactionRecord record) {
        return record.type() == TransactionRecord.Type.DEBIT
                && record.status() == TransactionRecord.Status.SETTLED;
    }

    private static List<TransactionRecord> snapshot(List<TransactionRecord> records) {
        Objects.requireNonNull(records, "records must not be null");
        return List.copyOf(records);
    }

    private static final class AmountAccumulator {
        private BigDecimal total = ZERO;
        private long count;

        private void add(BigDecimal amount) {
            total = total.add(amount);
            count = Math.addExact(count, 1L);
        }

        private void merge(AmountAccumulator other) {
            total = total.add(other.total);
            count = Math.addExact(count, other.count);
        }

        private TransactionAmountSummary finish() {
            return new TransactionAmountSummary(total, count);
        }
    }
}
