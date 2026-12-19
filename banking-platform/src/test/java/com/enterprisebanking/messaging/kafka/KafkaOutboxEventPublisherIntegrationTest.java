package com.enterprisebanking.messaging.kafka;

import com.enterprisebanking.outbox.OutboxEvent;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaOutboxEventPublisherIntegrationTest {
    @Test
    void publishesOutboxEventToKafkaWithStableEnvelopeHeaders() throws Exception {
        try (KafkaContainer kafka = new KafkaContainer(
                DockerImageName.parse("apache/kafka-native:3.8.0"))) {
            kafka.start();
            String topic = "banking.events.integration";
            try (AdminClient admin = AdminClient.create(Map.of(
                    "bootstrap.servers", kafka.getBootstrapServers()))) {
                admin.createTopics(List.of(new NewTopic(topic, 1, (short) 1)))
                        .all().get();
            }

            Map<String, Object> producerProperties = Map.of(
                    ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                    ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                    ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                    ProducerConfig.ACKS_CONFIG, "all",
                    ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
            DefaultKafkaProducerFactory<Object, Object> producerFactory =
                    new DefaultKafkaProducerFactory<>(producerProperties);
            try {
                KafkaTemplate<Object, Object> template = new KafkaTemplate<>(producerFactory);
                KafkaOutboxEventPublisher publisher =
                        new KafkaOutboxEventPublisher(template, topic, Duration.ofSeconds(10));
                UUID eventId = UUID.randomUUID();
                UUID aggregateId = UUID.randomUUID();
                publisher.publish(new OutboxEvent(eventId, "Transfer", aggregateId,
                        "TransferSucceeded", "{\"transferId\":\"transfer-503\"}",
                        1, Instant.parse("2026-12-19T07:00:00Z")));

                Properties consumerProperties = new Properties();
                consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                        kafka.getBootstrapServers());
                consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG, "outbox-integration-test");
                consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
                consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
                consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);
                consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);
                try (KafkaConsumer<String, String> consumer =
                             new KafkaConsumer<>(consumerProperties)) {
                    consumer.assign(List.of(new TopicPartition(topic, 0)));
                    long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
                    org.apache.kafka.clients.consumer.ConsumerRecord<String, String> received = null;
                    while (System.nanoTime() < deadline && received == null) {
                        var records = consumer.poll(Duration.ofMillis(250));
                        if (!records.isEmpty()) {
                            received = records.iterator().next();
                        }
                    }
                    assertNotNull(received, "Kafka should contain the published outbox event");
                    assertEquals(aggregateId.toString(), received.key());
                    assertEquals("{\"transferId\":\"transfer-503\"}", received.value());
                    assertEquals(eventId.toString(), header(received, "event-id"));
                    assertEquals("TransferSucceeded", header(received, "event-type"));
                    assertEquals("Transfer", header(received, "aggregate-type"));
                    assertEquals(aggregateId.toString(), header(received, "aggregate-id"));
                    assertEquals("2026-12-19T07:00:00Z", header(received, "occurred-at"));
                }
            } finally {
                producerFactory.destroy();
            }
        }
    }

    private static String header(
            org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record,
            String name) {
        assertNotNull(record.headers().lastHeader(name), "Missing Kafka header: " + name);
        return new String(record.headers().lastHeader(name).value(),
                java.nio.charset.StandardCharsets.UTF_8);
    }
}
