package com.enterprisebanking.webhook.persistence;

import com.enterprisebanking.webhook.domain.WebhookEvent;
import com.enterprisebanking.webhook.domain.WebhookSubscription;
import com.enterprisebanking.webhook.domain.WebhookSubscriptionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresWebhookPersistenceRepositoryTest {
    private static final Instant NOW = Instant.parse("2026-12-19T10:00:00Z");

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
        registry.add("spring.liquibase.enabled", () -> true);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcWebhookPersistenceRepository repository;

    @BeforeEach
    void cleanWebhookTables() {
        jdbcTemplate.execute("TRUNCATE TABLE webhook_event, webhook_subscription_event_type, webhook_subscription CASCADE");
    }

    @Test
    void persistsSubscriptionAndItsEventTypesAtomically() {
        WebhookSubscription subscription = subscription(UUID.randomUUID());

        repository.saveSubscription(subscription);

        WebhookSubscription stored = repository.findSubscription(subscription.id()).orElseThrow();
        assertEquals(subscription.id(), stored.id());
        assertEquals(subscription.ownerId(), stored.ownerId());
        assertEquals(subscription.endpoint(), stored.endpoint());
        assertEquals(subscription.eventTypes(), stored.eventTypes());
        assertEquals(subscription.secretReference(), stored.secretReference());
        assertEquals(WebhookSubscriptionStatus.ACTIVE, stored.status());
        assertEquals(0L, stored.version());
    }

    @Test
    void persistsDisableTransitionWithOptimisticConcurrencyControl() {
        WebhookSubscription subscription = subscription(UUID.randomUUID());
        repository.saveSubscription(subscription);

        WebhookSubscription disabled = subscription.disable(NOW.plusSeconds(5));
        repository.updateSubscription(disabled);

        WebhookSubscription stored = repository.findSubscription(subscription.id()).orElseThrow();
        assertEquals(WebhookSubscriptionStatus.DISABLED, stored.status());
        assertEquals(1L, stored.version());
        assertThrows(WebhookPersistenceConflictException.class,
                () -> repository.updateSubscription(subscription.disable(NOW.plusSeconds(6))));
    }

    @Test
    void persistsAndReadsEventPayloadWithoutChangingSignedBytes() {
        byte[] payload = "{\"id\":\"evt-1\",\"type\":\"payment.succeeded\"}"
                .getBytes(StandardCharsets.UTF_8);
        WebhookEvent event = WebhookEvent.create(
                UUID.randomUUID(), "payment.succeeded", 1, NOW, "payment", "payment-123", payload);

        repository.saveEvent(event);

        WebhookEvent stored = repository.findEvent(event.id()).orElseThrow();
        assertEquals(event.id(), stored.id());
        assertEquals(event.eventType(), stored.eventType());
        assertEquals(event.schemaVersion(), stored.schemaVersion());
        assertArrayEquals(payload, stored.payload());
    }

    @Test
    void duplicateEventIdIsRejectedWithoutReplacingOriginalPayload() {
        UUID id = UUID.randomUUID();
        WebhookEvent first = WebhookEvent.create(
                id, "payment.succeeded", 1, NOW, "payment", "payment-123",
                "{\"amount\":\"10.00\"}".getBytes(StandardCharsets.UTF_8));
        WebhookEvent conflicting = WebhookEvent.create(
                id, "payment.failed", 1, NOW, "payment", "payment-123",
                "{\"amount\":\"10.00\"}".getBytes(StandardCharsets.UTF_8));

        repository.saveEvent(first);

        assertThrows(WebhookPersistenceConflictException.class, () -> repository.saveEvent(conflicting));
        assertEquals("payment.succeeded", repository.findEvent(id).orElseThrow().eventType());
    }

    private static WebhookSubscription subscription(UUID id) {
        return WebhookSubscription.create(
                id, UUID.randomUUID(), URI.create("https://merchant.example.com/hooks"),
                Set.of("payment.succeeded", "payment.failed"),
                "secret://webhooks/merchant-123/current", NOW);
    }
}
