package com.enterprisebanking.messaging.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.consumer.Consumer;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.util.backoff.FixedBackOff;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaMessagingConfigurationTest {

    @Test
    void deadLetterInfrastructureIsDisabledByDefault() {
        contextRunner().run(context -> {
            assertNull(context.getBeanProvider(CommonErrorHandler.class).getIfAvailable());
            assertNull(context.getBeanProvider(DeadLetterPublishingRecoverer.class).getIfAvailable());
        });
    }

    @Test
    void createsRetryAndDeadLetterInfrastructureOnlyWhenKafkaIsEnabled() {
        contextRunner()
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.kafka.retry-interval=250",
                        "banking.messaging.kafka.max-retries=4",
                        "banking.messaging.kafka.dlt-suffix=.DLT")
                .run(context -> {
                    assertNotNull(context.getBean(DeadLetterPublishingRecoverer.class));
                    CommonErrorHandler handler = context.getBean(CommonErrorHandler.class);
                    assertInstanceOf(DefaultErrorHandler.class, handler);
                });
    }

    @Test
    void routesFailedRecordToConfiguredDeadLetterTopicAndPreservesKeyAndPayload() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> acknowledgement =
                CompletableFuture.completedFuture(mock(SendResult.class));
        when(template.send(any(ProducerRecord.class))).thenReturn(acknowledgement);

        contextRunner(template)
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.kafka.dlt-suffix=.DLQ")
                .run(context -> {
                    DeadLetterPublishingRecoverer recoverer =
                            context.getBean(DeadLetterPublishingRecoverer.class);
                    ConsumerRecord<String, String> original =
                            new ConsumerRecord<>("banking.events", 2, 42L, "transfer-42", "{\"transferId\":42}");

                    recoverer.accept(original, new IllegalArgumentException("invalid synthetic event"));

                    var captor = org.mockito.ArgumentCaptor.forClass(ProducerRecord.class);
                    verify(template).send(captor.capture());
                    ProducerRecord<?, ?> deadLetter = captor.getValue();
                    assertEquals("banking.events.DLQ", deadLetter.topic());
                    assertEquals("transfer-42", deadLetter.key());
                    assertEquals("{\"transferId\":42}", deadLetter.value());
                });
    }

    @Test
    void routesNonRetryableIllegalArgumentExceptionToDltOnFirstFailure() {
        DeadLetterPublishingRecoverer recoverer = mock(DeadLetterPublishingRecoverer.class);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1_000L, 5L));
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "banking.events", 0, 12L, "transfer-12", "{\"invalid\":true}");
        IllegalArgumentException failure = new IllegalArgumentException("invalid event envelope");
        @SuppressWarnings("unchecked")
        Consumer<String, String> consumer = mock(Consumer.class);
        MessageListenerContainer container = mock(MessageListenerContainer.class);

        handler.handleOne(failure, record, consumer, container);

        verify(recoverer).accept(record, consumer, failure);
    }

    @Test
    void rejectsInvalidRetryConfiguration() {
        contextRunner()
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.kafka.retry-interval=0")
                .run(context -> assertNotNull(context.getStartupFailure()));
    }


    @Test
    void propagatesDeadLetterPublishFailureInsteadOfAcknowledgingOriginalRecord() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<Object, Object>> failedAcknowledgement =
                new CompletableFuture<>();
        failedAcknowledgement.completeExceptionally(new IllegalStateException("synthetic DLT unavailable"));
        when(template.send(any(ProducerRecord.class))).thenReturn(failedAcknowledgement);

        contextRunner(template)
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.kafka.dlt-send-timeout-ms=1000")
                .run(context -> {
                    DeadLetterPublishingRecoverer recoverer =
                            context.getBean(DeadLetterPublishingRecoverer.class);
                    ConsumerRecord<String, String> original =
                            new ConsumerRecord<>("banking.events", 0, 5L, "transfer-5", "{\"transferId\":5}");

                    assertThrows(KafkaException.class,
                            () -> recoverer.accept(original, new IllegalStateException("handler failed")));
                });
    }

    private ApplicationContextRunner contextRunner() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<Object, Object> template = mock(KafkaTemplate.class);
        return contextRunner(template);
    }

    private ApplicationContextRunner contextRunner(KafkaTemplate<Object, Object> template) {
        return new ApplicationContextRunner()
                .withUserConfiguration(KafkaMessagingConfiguration.class)
                .withBean(KafkaTemplate.class, () -> template);
    }
}
