package com.enterprisebanking.webhook.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookSignatureServiceTest {

    private static final byte[] SECRET =
            "01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8);
    private static final Instant NOW = Instant.ofEpochSecond(1_790_000_000L);
    private static final byte[] BODY =
            "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}"
                    .getBytes(StandardCharsets.UTF_8);

    private final WebhookSignatureService service = new WebhookSignatureService(
            Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofMinutes(5));

    @Test
    void createsDeterministicVersionOneSignatureOverTimestampAndExactBodyBytes() {
        assertEquals(
                "v1=45c9e72db45853c3866df0fa029ccbd5f2b0f47da431e6b7b687a89b4907a0cf",
                service.sign(SECRET, NOW, BODY));
    }

    @Test
    void acceptsAValidSignatureWithinTheClockSkewWindow() {
        String signature = service.sign(SECRET, NOW, BODY);

        assertTrue(service.verify(SECRET, Long.toString(NOW.getEpochSecond()), BODY, signature));
    }

    @Test
    void rejectsBodyChangesEvenWhenJsonWouldBeSemanticallyEquivalent() {
        String signature = service.sign(SECRET, NOW, BODY);
        byte[] changedBody = "{ \"id\": \"evt_123\", \"type\": \"payment.succeeded\" }"
                .getBytes(StandardCharsets.UTF_8);

        assertFalse(service.verify(
                SECRET, Long.toString(NOW.getEpochSecond()), changedBody, signature));
    }

    @Test
    void rejectsTimestampsOutsideTheAllowedClockSkewWindow() {
        String signature = service.sign(SECRET, NOW.minus(Duration.ofMinutes(6)), BODY);

        assertFalse(service.verify(
                SECRET,
                Long.toString(NOW.minus(Duration.ofMinutes(6)).getEpochSecond()),
                BODY,
                signature));
    }

    @Test
    void rejectsFutureTimestampsOutsideTheAllowedClockSkewWindow() {
        Instant future = NOW.plus(Duration.ofMinutes(6));
        String signature = service.sign(SECRET, future, BODY);

        assertFalse(service.verify(SECRET, Long.toString(future.getEpochSecond()), BODY, signature));
    }

    @Test
    void rejectsMalformedTimestampAndSignatureHeadersWithoutThrowing() {
        assertFalse(service.verify(SECRET, "not-a-timestamp", BODY, "v1=abcd"));
        assertFalse(service.verify(SECRET, "01790000000", BODY, "v1=abcd"));
        assertFalse(service.verify(SECRET, Long.toString(NOW.getEpochSecond()), BODY, "v2=abcd"));
        assertFalse(service.verify(SECRET, Long.toString(NOW.getEpochSecond()), BODY, "v1=xyz"));
    }

    @Test
    void rejectsSignatureGeneratedWithAnotherSecret() {
        byte[] anotherSecret =
                "11234567890123456789012345678901".getBytes(StandardCharsets.UTF_8);
        String signature = service.sign(anotherSecret, NOW, BODY);

        assertFalse(service.verify(SECRET, Long.toString(NOW.getEpochSecond()), BODY, signature));
    }

    @Test
    void requiresAtLeastThirtyTwoSecretBytesWhenSigningOrVerifying() {
        byte[] weakSecret = "too-short".getBytes(StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> service.sign(weakSecret, NOW, BODY));
        assertThrows(IllegalArgumentException.class,
                () -> service.verify(weakSecret, Long.toString(NOW.getEpochSecond()), BODY, "v1=abcd"));
    }

    @Test
    void rejectsAValidSignatureWhenTheTimestampHeaderIsChanged() {
        String signature = service.sign(SECRET, NOW, BODY);

        assertFalse(service.verify(
                SECRET, Long.toString(NOW.plusSeconds(1).getEpochSecond()), BODY, signature));
    }

    @Test
    void rejectsPreEpochTimestampsWhenSigning() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sign(SECRET, Instant.ofEpochSecond(-1), BODY));
    }

    @Test
    void rejectsNullBodyDuringVerification() {
        assertFalse(service.verify(SECRET, Long.toString(NOW.getEpochSecond()), null, "v1=abcd"));
    }
}
