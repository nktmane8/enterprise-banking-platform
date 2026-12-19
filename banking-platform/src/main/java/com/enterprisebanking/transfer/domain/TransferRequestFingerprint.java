package com.enterprisebanking.transfer.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * SHA-256 digest of business-significant transfer fields. This digest
 * distinguishes a safe replay from reuse of a key for a different command.
 */
public record TransferRequestFingerprint(String value) {
    public TransferRequestFingerprint {
        Objects.requireNonNull(value, "fingerprint must not be null");
        if (!value.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Fingerprint must be a lowercase SHA-256 hex digest");
        }
    }

    public static TransferRequestFingerprint from(TransferRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        String canonical = String.join("\n",
                "transfer-request:v1",
                request.initiatedBy().value().toString(),
                request.sourceAccountId().value().toString(),
                request.sourceCurrency().getCurrencyCode(),
                request.destinationAccountId().value().toString(),
                request.destinationCurrency().getCurrencyCode(),
                request.amount().value().stripTrailingZeros().toPlainString(),
                request.amount().currency().getCurrencyCode());
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8));
            return new TransferRequestFingerprint(HexFormat.of().formatHex(hash));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
