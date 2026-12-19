package com.enterprisebanking.webhook.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Creates and verifies version-one webhook signatures over the exact HTTP body bytes.
 *
 * <p>The signed message is the ASCII epoch-second timestamp, a period, and the
 * unmodified request body. Callers must enforce request-size and secret-storage
 * policies at the HTTP/configuration boundary.</p>
 */
public final class WebhookSignatureService {

    private static final String SIGNATURE_VERSION = "v1=";
    private static final int SHA_256_HEX_LENGTH = 64;
    private static final int MINIMUM_SECRET_LENGTH_BYTES = 32;
    private static final Pattern EPOCH_SECONDS = Pattern.compile("[0-9]+");
    private static final Pattern SHA_256_HEX = Pattern.compile("[0-9a-f]{64}");

    private final Clock clock;
    private final Duration allowedClockSkew;

    public WebhookSignatureService(Clock clock, Duration allowedClockSkew) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.allowedClockSkew = Objects.requireNonNull(
                allowedClockSkew, "allowedClockSkew must not be null");
        if (allowedClockSkew.isZero() || allowedClockSkew.isNegative()) {
            throw new IllegalArgumentException("allowedClockSkew must be positive");
        }
    }

    /**
     * Returns a header value in the form {@code v1=<lowercase-hex-hmac>}.
     */
    public String sign(byte[] secret, Instant timestamp, byte[] rawBody) {
        validateSecret(secret);
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(rawBody, "rawBody must not be null");

        if (timestamp.getEpochSecond() < 0) {
            throw new IllegalArgumentException("timestamp must not be before the Unix epoch");
        }
        String timestampHeader = Long.toString(timestamp.getEpochSecond());
        return SIGNATURE_VERSION + HexFormat.of().formatHex(
                calculateMac(secret, timestampHeader, rawBody));
    }

    /**
     * Verifies the signature and timestamp window. Invalid untrusted headers
     * return {@code false}; invalid local secret configuration is an exception.
     */
    public boolean verify(
            byte[] secret,
            String timestampHeader,
            byte[] rawBody,
            String signatureHeader) {
        validateSecret(secret);
        if (timestampHeader == null
                || rawBody == null
                || signatureHeader == null
                || !EPOCH_SECONDS.matcher(timestampHeader).matches()) {
            return false;
        }

        final long epochSeconds;
        final Instant signedAt;
        try {
            epochSeconds = Long.parseLong(timestampHeader);
            if (!Long.toString(epochSeconds).equals(timestampHeader)) {
                return false;
            }
            signedAt = Instant.ofEpochSecond(epochSeconds);
        } catch (NumberFormatException | DateTimeException exception) {
            return false;
        }

        try {
            Instant now = clock.instant();
            if (signedAt.isBefore(now.minus(allowedClockSkew))
                    || signedAt.isAfter(now.plus(allowedClockSkew))) {
                return false;
            }
        } catch (DateTimeException exception) {
            return false;
        }

        if (!signatureHeader.startsWith(SIGNATURE_VERSION)) {
            return false;
        }

        String suppliedHex = signatureHeader.substring(SIGNATURE_VERSION.length());
        if (suppliedHex.length() != SHA_256_HEX_LENGTH
                || !SHA_256_HEX.matcher(suppliedHex).matches()) {
            return false;
        }

        byte[] suppliedMac;
        try {
            suppliedMac = HexFormat.of().parseHex(suppliedHex);
        } catch (IllegalArgumentException exception) {
            return false;
        }

        byte[] expectedMac = calculateMac(secret, timestampHeader, rawBody);
        return MessageDigest.isEqual(expectedMac, suppliedMac);
    }

    private static byte[] calculateMac(byte[] secret, String timestampHeader, byte[] rawBody) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            mac.update(timestampHeader.getBytes(StandardCharsets.US_ASCII));
            mac.update((byte) '.');
            mac.update(rawBody);
            return mac.doFinal();
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("HmacSHA256 is unavailable", exception);
        }
    }

    private static void validateSecret(byte[] secret) {
        Objects.requireNonNull(secret, "secret must not be null");
        if (secret.length < MINIMUM_SECRET_LENGTH_BYTES) {
            throw new IllegalArgumentException(
                    "Webhook signing secret must contain at least 32 bytes");
        }
    }
}
