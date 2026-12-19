package com.enterprisebanking.learning.generics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Immutable result of processing a synthetic batch.
 *
 * @param <T> item type carried by both accepted and rejected entries
 */
public final class BatchResult<T> {

    private final List<T> accepted;
    private final List<Rejection<T>> rejected;

    public BatchResult(
            Collection<? extends T> accepted,
            Collection<? extends Rejection<T>> rejected) {
        this.accepted = List.copyOf(Objects.requireNonNull(accepted, "accepted must not be null"));
        this.rejected = List.copyOf(Objects.requireNonNull(rejected, "rejected must not be null"));
    }

    public static <T> BatchResult<T> from(Collection<? extends T> accepted) {
        return new BatchResult<>(accepted, List.of());
    }

    /**
     * Maps accepted and rejected item values while preserving rejection codes.
     * The mapper consumes T and produces R, hence the ? super T / ? extends R variance.
     */
    public <R> BatchResult<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "mapper must not be null");
        List<R> mappedAccepted = new ArrayList<>(accepted.size());
        accepted.forEach(item -> mappedAccepted.add(mapper.apply(item)));
        List<Rejection<R>> mappedRejected = rejected.stream()
                .map(rejection -> new Rejection<>(
                        mapper.apply(rejection.item()), rejection.code()))
                .toList();
        return new BatchResult<>(mappedAccepted, mappedRejected);
    }

    /** Copies accepted values to a destination that can consume T or any supertype of T. */
    public void copyAcceptedTo(Collection<? super T> destination) {
        Objects.requireNonNull(destination, "destination must not be null");
        destination.addAll(accepted);
    }

    /**
     * Combines batches whose item types are subtypes of T.
     * This is useful when a caller needs one common supertype for heterogeneous results.
     */
    public static <T> BatchResult<T> combine(
            Collection<? extends BatchResult<? extends T>> batches) {
        Objects.requireNonNull(batches, "batches must not be null");
        List<T> combinedAccepted = new ArrayList<>();
        List<Rejection<T>> combinedRejected = new ArrayList<>();

        for (BatchResult<? extends T> batch : batches) {
            Objects.requireNonNull(batch, "batch must not be null");
            combinedAccepted.addAll(batch.accepted);
            for (Rejection<? extends T> rejection : batch.rejected) {
                combinedRejected.add(new Rejection<>(rejection.item(), rejection.code()));
            }
        }
        return new BatchResult<>(combinedAccepted, combinedRejected);
    }

    public void forEachAccepted(Consumer<? super T> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        accepted.forEach(consumer);
    }

    public List<T> accepted() {
        return accepted;
    }

    public List<Rejection<T>> rejected() {
        return rejected;
    }

    public record Rejection<T>(T item, String code) {
        public Rejection {
            Objects.requireNonNull(item, "rejected item must not be null");
            Objects.requireNonNull(code, "rejection code must not be null");
            if (code.isBlank()) {
                throw new IllegalArgumentException("rejection code must not be blank");
            }
        }
    }
}
