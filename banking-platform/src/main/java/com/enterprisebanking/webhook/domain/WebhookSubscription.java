package com.enterprisebanking.webhook.domain;

import java.net.URI;
import java.time.Instant;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.regex.Pattern;

public record WebhookSubscription(
        UUID id,
        UUID ownerId,
        URI endpoint,
        Set<String> eventTypes,
        String secretReference,
        WebhookSubscriptionStatus status,
        long version,
        Instant createdAt,
        Instant updatedAt) {

    private static final Pattern SECRET_REFERENCE = Pattern.compile("(?:secret|vault)://[^\\\\s]+|arn:aws:secretsmanager:[^\\\\s]+");
    private static final Pattern EVENT_TYPE =
            Pattern.compile("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)+");
    private static final int MAX_EVENT_TYPES = 50;
    private static final int MAX_ENDPOINT_LENGTH = 2048;
    private static final int MAX_SECRET_REFERENCE_LENGTH = 512;

    public WebhookSubscription {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(ownerId, "ownerId must not be null");
        validateEndpoint(endpoint);
        Objects.requireNonNull(eventTypes, "eventTypes must not be null");
        if (eventTypes.isEmpty() || eventTypes.size() > MAX_EVENT_TYPES) {
            throw new IllegalArgumentException("eventTypes must contain between 1 and 50 values");
        }
        TreeSet<String> normalizedTypes = new TreeSet<>();
        for (String eventType : eventTypes) {
            if (eventType == null || !EVENT_TYPE.matcher(eventType).matches()
                    || eventType.length() > 128) {
                throw new IllegalArgumentException("event type has an invalid format");
            }
            normalizedTypes.add(eventType);
        }
        eventTypes = Collections.unmodifiableSet(normalizedTypes);
        if (secretReference == null || secretReference.isBlank()
                || secretReference.length() > MAX_SECRET_REFERENCE_LENGTH
                || !SECRET_REFERENCE.matcher(secretReference).matches()) {
            throw new IllegalArgumentException("secretReference must be a valid secret-store reference");
        }
        Objects.requireNonNull(status, "status must not be null");
        if (version < 0) {
            throw new IllegalArgumentException("version must not be negative");
        }
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("updatedAt must not be before createdAt");
        }
    }

    public static WebhookSubscription create(
            UUID id,
            UUID ownerId,
            URI endpoint,
            Set<String> eventTypes,
            String secretReference,
            Instant createdAt) {
        return new WebhookSubscription(id, ownerId, endpoint, eventTypes, secretReference,
                WebhookSubscriptionStatus.ACTIVE, 0L, createdAt, createdAt);
    }

    public boolean accepts(String eventType) {
        return status == WebhookSubscriptionStatus.ACTIVE && eventTypes.contains(eventType);
    }

    public WebhookSubscription disable(Instant disabledAt) {
        Objects.requireNonNull(disabledAt, "disabledAt must not be null");
        if (status == WebhookSubscriptionStatus.DISABLED) {
            return this;
        }
        if (disabledAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException("disabledAt must not be before updatedAt");
        }
        return new WebhookSubscription(id, ownerId, endpoint, eventTypes, secretReference,
                WebhookSubscriptionStatus.DISABLED, version + 1, createdAt, disabledAt);
    }

    private static void validateEndpoint(URI endpoint) {
        Objects.requireNonNull(endpoint, "endpoint must not be null");
        if (!"https".equals(endpoint.getScheme())
                || endpoint.getHost() == null
                || endpoint.getHost().isBlank()
                || endpoint.getUserInfo() != null
                || endpoint.getQuery() != null
                || endpoint.getFragment() != null
                || endpoint.toString().length() > MAX_ENDPOINT_LENGTH) {
            throw new IllegalArgumentException(
                    "endpoint must be an HTTPS URI without user information, query or fragment");
        }
    }
}
