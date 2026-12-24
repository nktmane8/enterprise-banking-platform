package com.enterprisebanking.learning.sealed;

/**
 * Closed set of outcomes for the synthetic payment exercise.
 * Adding a new outcome is an intentional API evolution.
 */
public sealed interface PaymentOutcome
        permits AcceptedPayment, RejectedPayment, PendingPayment {

    String reference();
}
