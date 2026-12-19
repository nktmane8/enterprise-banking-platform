package com.enterprisebanking.webhook.persistence;

import com.enterprisebanking.webhook.domain.WebhookEvent;
import com.enterprisebanking.webhook.domain.WebhookSubscription;
import com.enterprisebanking.webhook.domain.WebhookSubscriptionStatus;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.sql.Timestamp;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JdbcWebhookPersistenceRepository {
    private static final RowMapper<WebhookSubscription> SUBSCRIPTION_MAPPER = (rs, row) ->
            new WebhookSubscription(
                    rs.getObject("subscription_id", UUID.class),
                    rs.getObject("owner_id", UUID.class),
                    URI.create(rs.getString("endpoint_url")),
                    Set.of(),
                    rs.getString("secret_reference"),
                    WebhookSubscriptionStatus.valueOf(rs.getString("status")),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("updated_at").toInstant());

    private static final RowMapper<WebhookEvent> EVENT_MAPPER = (rs, row) ->
            new WebhookEvent(
                    rs.getObject("event_id", UUID.class),
                    rs.getString("event_type"),
                    rs.getInt("schema_version"),
                    rs.getTimestamp("occurred_at").toInstant(),
                    rs.getString("resource_type"),
                    rs.getString("resource_id"),
                    rs.getBytes("payload"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcWebhookPersistenceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    @Transactional
    public void saveSubscription(WebhookSubscription subscription) {
        Objects.requireNonNull(subscription, "subscription must not be null");
        try {
            jdbcTemplate.update("""
                    insert into webhook_subscription (
                        subscription_id, owner_id, endpoint_url, secret_reference,
                        status, created_at, updated_at, version
                    ) values (?, ?, ?, ?, ?, ?, ?, 0)
                    """,
                    subscription.id(), subscription.ownerId(), subscription.endpoint().toString(),
                    subscription.secretReference(), subscription.status().name(),
                    Timestamp.from(subscription.createdAt()), Timestamp.from(subscription.updatedAt()));

            jdbcTemplate.batchUpdate("""
                    insert into webhook_subscription_event_type (subscription_id, event_type)
                    values (?, ?)
                    """, subscription.eventTypes(), subscription.eventTypes().size(),
                    (statement, eventType) -> {
                        statement.setObject(1, subscription.id());
                        statement.setString(2, eventType);
                    });
        } catch (DuplicateKeyException exception) {
            throw new WebhookPersistenceConflictException(
                    "Webhook subscription identity or owner endpoint already exists", exception);
        }
    }

    @Transactional(readOnly = true)
    public Optional<WebhookSubscription> findSubscription(UUID subscriptionId) {
        Objects.requireNonNull(subscriptionId, "subscriptionId must not be null");
        List<WebhookSubscription> rows = jdbcTemplate.query("""
                select subscription_id, owner_id, endpoint_url, secret_reference,
                       status, created_at, updated_at
                from webhook_subscription
                where subscription_id = ?
                """, SUBSCRIPTION_MAPPER, subscriptionId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        WebhookSubscription stored = rows.getFirst();
        Set<String> eventTypes = new LinkedHashSet<>(jdbcTemplate.queryForList("""
                select event_type
                from webhook_subscription_event_type
                where subscription_id = ?
                order by event_type
                """, String.class, subscriptionId));
        return Optional.of(new WebhookSubscription(
                stored.id(), stored.ownerId(), stored.endpoint(), eventTypes, stored.secretReference(),
                stored.status(), stored.createdAt(), stored.updatedAt()));
    }

    @Transactional
    public void saveEvent(WebhookEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        try {
            jdbcTemplate.update("""
                    insert into webhook_event (
                        event_id, event_type, schema_version, occurred_at,
                        resource_type, resource_id, payload
                    ) values (?, ?, ?, ?, ?, ?, ?)
                    """,
                    event.id(), event.eventType(), event.schemaVersion(),
                    Timestamp.from(event.occurredAt()), event.resourceType(),
                    event.resourceId(), event.payload());
        } catch (DuplicateKeyException exception) {
            throw new WebhookPersistenceConflictException(
                    "Webhook event identifier has already been persisted", exception);
        }
    }

    @Transactional(readOnly = true)
    public Optional<WebhookEvent> findEvent(UUID eventId) {
        Objects.requireNonNull(eventId, "eventId must not be null");
        return jdbcTemplate.query("""
                select event_id, event_type, schema_version, occurred_at,
                       resource_type, resource_id, payload
                from webhook_event
                where event_id = ?
                """, EVENT_MAPPER, eventId).stream().findFirst();
    }
}
