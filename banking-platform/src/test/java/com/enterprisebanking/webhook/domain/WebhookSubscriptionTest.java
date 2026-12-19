package com.enterprisebanking.webhook.domain;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookSubscriptionTest {
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:00:00Z");

    @Test
    void createsAnImmutableActiveSubscriptionWithNormalizedEventTypes() {
        WebhookSubscription subscription = WebhookSubscription.create(
                UUID.randomUUID(), UUID.randomUUID(),
                URI.create("https://merchant.example.com/hooks/payments"),
                Set.of("payment.succeeded", "payment.failed"),
                "secret://webhooks/merchant-123/current", CREATED_AT);

        assertEquals(WebhookSubscriptionStatus.ACTIVE, subscription.status());
        assertEquals(Set.of("payment.succeeded", "payment.failed"), subscription.eventTypes());
        assertTrue(subscription.accepts("payment.succeeded"));
        assertTrue(!subscription.accepts("payment.pending"));
    }

    @Test
    void rejectsInsecureOrCredentialBearingEndpointUris() {
        UUID id = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> WebhookSubscription.create(
                id, owner, URI.create("http://merchant.example.com/hook"),
                Set.of("payment.succeeded"), "secret://merchant/1", CREATED_AT));
        assertThrows(IllegalArgumentException.class, () -> WebhookSubscription.create(
                id, owner, URI.create("https://user:password@merchant.example.com/hook"),
                Set.of("payment.succeeded"), "secret://merchant/1", CREATED_AT));
        assertThrows(IllegalArgumentException.class, () -> WebhookSubscription.create(
                id, owner, URI.create("https://merchant.example.com/hook?token=secret"),
                Set.of("payment.succeeded"), "secret://merchant/1", CREATED_AT));
    }

    @Test
    void rejectsInvalidEventTypesAndSecretReferences() {
        assertThrows(IllegalArgumentException.class, () -> WebhookSubscription.create(
                UUID.randomUUID(), UUID.randomUUID(), URI.create("https://merchant.example.com/hook"),
                Set.of("Payment Succeeded"), "secret://merchant/1", CREATED_AT));
        assertThrows(IllegalArgumentException.class, () -> WebhookSubscription.create(
                UUID.randomUUID(), UUID.randomUUID(), URI.create("https://merchant.example.com/hook"),
                Set.of("payment.succeeded"), " ", CREATED_AT));
    }

    @Test
    void disablingSubscriptionIsIdempotentAndDoesNotMutateOriginal() {
        WebhookSubscription active = WebhookSubscription.create(
                UUID.randomUUID(), UUID.randomUUID(), URI.create("https://merchant.example.com/hook"),
                Set.of("payment.succeeded"), "secret://merchant/1", CREATED_AT);

        WebhookSubscription disabled = active.disable(CREATED_AT.plusSeconds(1));

        assertEquals(WebhookSubscriptionStatus.ACTIVE, active.status());
        assertEquals(WebhookSubscriptionStatus.DISABLED, disabled.status());
        assertEquals(disabled, disabled.disable(CREATED_AT.plusSeconds(2)));
    }
}
