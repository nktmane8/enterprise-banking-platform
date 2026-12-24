package com.enterprisebanking.learning.sealed;

public record RejectedPayment(String reference, String reasonCode)
        implements PaymentOutcome {

    public RejectedPayment {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        if (reasonCode == null || reasonCode.isBlank()) {
            throw new IllegalArgumentException("reasonCode must not be blank");
        }
    }
}
