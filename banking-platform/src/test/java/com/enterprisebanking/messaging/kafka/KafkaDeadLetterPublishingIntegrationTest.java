package com.enterprisebanking.messaging.kafka;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaDeadLetterPublishingIntegrationTest {

    @Test
    void publishesFailedRecordToRealDeadLetterTopicAndPreservesKeyAndPayload() throws Exception {
        try (KafkaContainer kafka = new KafkaContainer(
                DockerImageName.parse("apache/kafka-native:3.8.0"))) {
            kafka.start();
            String sourceTopic = "banking.events.integration";
            String deadLetterTopic = sourceTopic + ".DLT";

            try (AdminClient admin = AdminClient.create(Map.of(
                    "bootstrap.servers", kafka.getBootstrapServers()))) {
                admin.createTopics(List.of(
                        new NewTopic(sourceTopic, 1, (short) 1),
                        new NewTopic(deadLetterTopic, 1, (short) 1))).all().get();
            }

            Map<String, Object> producerProperties = Map.of(
                    ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                    ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                    org.apache.kafka.common.serialization.StringSerializer.class,
                    ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                    org.apache.kafka.common.serialization.StringSerializer.class,
                    ProducerConfig.ACKS_CONFIG, "all",
                    ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
            DefaultKafkaProducerFactory<Object, Object> producerFactory =
                    new DefaultKafkaProducerFactory<>(producerProperties);
            try {
                KafkaTemplate<Object, Object> template = new KafkaTemplate<>(producerFactory);
                DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                        template,
                        (record, failure) -> new TopicPartition(deadLetterTopic, -1));
                recoverer.setFailIfSendResultIsError(true);
                recoverer.setWaitForSendResultTimeout(Duration.ofSeconds(10));

                ConsumerRecord<String, String> failed = new ConsumerRecord<>(
                        sourceTopic, 0, 19L, "synthetic-transfer-19",
                        "{\"transferId\":\"synthetic-transfer-19\",\"status\":\"FAILED\"}");
                recoverer.accept(failed, new IllegalArgumentException("synthetic invalid event"));

                Properties consumerProperties = new Properties();
                consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                        kafka.getBootstrapServers());
                consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG,
                        "banking-dlt-integration-test");
                consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
                consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
                consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);
                consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);

                try (KafkaConsumer<String, String> consumer =
                             new KafkaConsumer<>(consumerProperties)) {
                    consumer.assign(List.of(new TopicPartition(deadLetterTopic, 0)));
                    long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
                    ConsumerRecord<String, String> received = null;
                    while (System.nanoTime() < deadline && received == null) {
                        var records = consumer.poll(Duration.ofMillis(250));
                        if (!records.isEmpty()) {
                            received = records.iterator().next();
                        }
                    }

                    assertNotNull(received, "The failed record should be published to the DLT");
                    assertEquals(deadLetterTopic, received.topic());
                    assertEquals("synthetic-transfer-19", received.key());
                    assertEquals(
                            "{\"transferId\":\"synthetic-transfer-19\",\"status\":\"FAILED\"}",
                            received.value());
                    assertNotNull(received.headers().lastHeader("kafka_dlt-original-topic"));
                }
            } finally {
                producerFactory.destroy();
            }
        }
    }
}
