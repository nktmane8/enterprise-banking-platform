package com.enterprisebanking.webhook.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WebhookEventTest {
    @Test
    void preservesExactPayloadBytesForDeterministicSignatureVerification() {
        byte[] payload = "{\"id\":\"evt-1\",\"amount\":\"10.00\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        WebhookEvent event = WebhookEvent.create(
                UUID.randomUUID(), "payment.succeeded", 1, Instant.parse("2026-12-19T10:00:00Z"),
                "payment", "payment-123", payload);

        payload[0] = 'X';
        byte[] returned = event.payload();
        returned[1] = 'X';

        assertArrayEquals("{\"id\":\"evt-1\",\"amount\":\"10.00\"}"
                .getBytes(java.nio.charset.StandardCharsets.UTF_8), event.payload());
    }

    @Test
    void rejectsInvalidEventMetadataAndEmptyOrOversizedPayloads() {
        Instant now = Instant.parse("2026-12-19T10:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> WebhookEvent.create(
                UUID.randomUUID(), "Payment Succeeded", 1, now, "payment", "payment-1", new byte[]{1}));
        assertThrows(IllegalArgumentException.class, () -> WebhookEvent.create(
                UUID.randomUUID(), "payment.succeeded", 0, now, "payment", "payment-1", new byte[]{1}));
        assertThrows(IllegalArgumentException.class, () -> WebhookEvent.create(
                UUID.randomUUID(), "payment.succeeded", 1, now, "payment", "payment-1", new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> WebhookEvent.create(
                UUID.randomUUID(), "payment.succeeded", 1, now, "payment", "payment-1",
                new byte[WebhookEvent.MAX_PAYLOAD_BYTES + 1]));
    }
}
