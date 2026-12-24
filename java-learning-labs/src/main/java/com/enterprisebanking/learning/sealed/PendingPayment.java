package com.enterprisebanking.learning.sealed;

public record PendingPayment(String reference, String statusReason)
        implements PaymentOutcome {

    public PendingPayment {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (statusReason == null || statusReason.isBlank()) {
            throw new IllegalArgumentException("statusReason must not be blank");
        }
    }
}
