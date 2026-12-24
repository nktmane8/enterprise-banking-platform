package com.enterprisebanking.learning.sealed;

import java.util.Objects;

/**
 * Formats each permitted payment outcome using Java 17 instanceof patterns.
 */
public final class PaymentOutcomeFormatter {

    private PaymentOutcomeFormatter() {
    }

    public static String describe(PaymentOutcome outcome) {
        Objects.requireNonNull(outcome, "outcome must not be null");

        if (outcome instanceof AcceptedPayment accepted) {
            return "Payment " + accepted.reference() + " accepted at " + accepted.acceptedAt();
        }
        if (outcome instanceof RejectedPayment rejected) {
            return "Payment " + rejected.reference() + " rejected: " + rejected.reasonCode();
        }
        if (outcome instanceof PendingPayment pending) {
            return "Payment " + pending.reference() + " pending: " + pending.statusReason();
        }

        // Defensive guard: protects this method if the hierarchy is deliberately evolved.
        throw new IllegalStateException("Unsupported payment outcome: " + outcome.getClass().getName());
    }
}
