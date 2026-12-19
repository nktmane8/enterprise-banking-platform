package com.enterprisebanking.webhook.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record WebhookEvent(
        UUID id,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        String resourceType,
        String resourceId,
        byte[] payload) {

    public static final int MAX_PAYLOAD_BYTES = 1_048_576;
    private static final Pattern EVENT_TYPE =
            Pattern.compile("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)+");
    private static final Pattern RESOURCE_TYPE = Pattern.compile("[a-z][a-z0-9_-]{0,63}");

    public WebhookEvent {
        Objects.requireNonNull(id, "id must not be null");
        if (eventType == null || eventType.length() > 128
                || !EVENT_TYPE.matcher(eventType).matches()) {
            throw new IllegalArgumentException("eventType has an invalid format");
        }
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion must be positive");
        }
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        if (resourceType == null || !RESOURCE_TYPE.matcher(resourceType).matches()) {
            throw new IllegalArgumentException("resourceType has an invalid format");
        }
        if (resourceId == null || resourceId.isBlank() || resourceId.length() > 256
                || resourceId.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("resourceId must be non-blank and at most 256 characters");
        }
        if (payload == null || payload.length == 0 || payload.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("payload must contain between 1 byte and 1 MiB");
        }
        payload = payload.clone();
    }

    public static WebhookEvent create(
            UUID id,
            String eventType,
            int schemaVersion,
            Instant occurredAt,
            String resourceType,
            String resourceId,
            byte[] payload) {
        return new WebhookEvent(id, eventType, schemaVersion, occurredAt, resourceType, resourceId, payload);
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}
