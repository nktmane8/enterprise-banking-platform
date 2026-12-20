package com.enterprisebanking.learning.functional;

import java.util.Objects;

/** Decision produced by a synthetic in-memory transfer policy. */
public record TransferDecision(String reference, Outcome outcome, String reasonCode) {

    public enum Outcome {
        APPROVED,
        REJECTED
    }

    public TransferDecision {
        Objects.requireNonNull(reference, "reference must not be null");
        Objects.requireNonNull(outcome, "outcome must not be null");
        Objects.requireNonNull(reasonCode, "reasonCode must not be null");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (outcome == Outcome.REJECTED && reasonCode.isBlank()) {
            throw new IllegalArgumentException("rejected decision requires a reason code");
        }
        if (outcome == Outcome.APPROVED && !reasonCode.isEmpty()) {
            throw new IllegalArgumentException("approved decision must not have a rejection code");
        }
    }

    public static TransferDecision approved(String reference) {
        return new TransferDecision(reference, Outcome.APPROVED, "");
    }

    public static TransferDecision rejected(String reference, String reasonCode) {
        return new TransferDecision(reference, Outcome.REJECTED, reasonCode);
    }
}
