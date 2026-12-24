package com.enterprisebanking.learning.sealed;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentOutcomeFormatterTest {

    @Test
    void formatsEveryPermittedOutcomeVariant() {
        assertEquals("Payment PAY-1 accepted at 2026-01-01T10:00:00Z",
                PaymentOutcomeFormatter.describe(
                        new AcceptedPayment("PAY-1", Instant.parse("2026-01-01T10:00:00Z"))));
        assertEquals("Payment PAY-2 rejected: LIMIT_EXCEEDED",
                PaymentOutcomeFormatter.describe(new RejectedPayment("PAY-2", "LIMIT_EXCEEDED")));
        assertEquals("Payment PAY-3 pending: PROVIDER_STATUS_UNKNOWN",
                PaymentOutcomeFormatter.describe(new PendingPayment("PAY-3", "PROVIDER_STATUS_UNKNOWN")));
    }

    @Test
    void rejectsNullAndInvalidOutcomeValues() {
        assertThrows(NullPointerException.class,
                () -> PaymentOutcomeFormatter.describe(null));
        assertThrows(IllegalArgumentException.class,
                () -> new RejectedPayment("PAY-1", " "));
        assertThrows(IllegalArgumentException.class,
                () -> new PendingPayment("", "AWAITING_RECONCILIATION"));
    }
}
