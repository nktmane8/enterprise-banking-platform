package com.enterprisebanking.outbox;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class OutboxDispatchConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(OutboxDispatchConfiguration.class)
                    .withBean(JdbcOutboxRepository.class, () -> mock(JdbcOutboxRepository.class))
                    .withBean(OutboxEventPublisher.class, () -> mock(OutboxEventPublisher.class));

    @Test
    void doesNotRegisterDispatcherWhenKafkaTransportIsDisabled() {
        contextRunner.run(context -> {
            assertFalse(context.containsBean("outboxDispatchService"));
            assertFalse(context.containsBean("outboxClock"));
        });
    }

    @Test
    void doesNotRegisterDispatcherWhenOnlyKafkaOrOnlyOutboxIsEnabled() {
        contextRunner.withPropertyValues("banking.messaging.kafka.enabled=true")
                .run(context -> assertFalse(context.containsBean("outboxDispatchService")));
        contextRunner.withPropertyValues("banking.messaging.outbox.enabled=true")
                .run(context -> assertFalse(context.containsBean("outboxDispatchService")));
    }

    @Test
    void doesNotRegisterScheduledWorkerByDefault() {
        new ApplicationContextRunner()
                .withUserConfiguration(OutboxSchedulingConfiguration.class)
                .withBean(OutboxDispatchService.class, () -> mock(OutboxDispatchService.class))
                .run(context -> assertFalse(context.containsBean("outboxDispatchScheduler")));
    }

    @Test
    void scheduledWorkerRequiresBothKafkaAndOutboxFlags() {
        new ApplicationContextRunner()
                .withUserConfiguration(OutboxSchedulingConfiguration.class)
                .withBean(OutboxDispatchService.class, () -> mock(OutboxDispatchService.class))
                .withPropertyValues("banking.messaging.outbox.enabled=true")
                .run(context -> assertFalse(context.containsBean("outboxDispatchScheduler")));
        new ApplicationContextRunner()
                .withUserConfiguration(OutboxSchedulingConfiguration.class)
                .withBean(OutboxDispatchService.class, () -> mock(OutboxDispatchService.class))
                .withPropertyValues("banking.messaging.kafka.enabled=true")
                .run(context -> assertFalse(context.containsBean("outboxDispatchScheduler")));
    }

    @Test
    void registersScheduledWorkerWhenBothFeatureFlagsAreEnabled() {
        new ApplicationContextRunner()
                .withUserConfiguration(OutboxSchedulingConfiguration.class)
                .withBean(OutboxDispatchService.class, () -> mock(OutboxDispatchService.class))
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.outbox.enabled=true",
                        "banking.messaging.outbox.poll-interval=3600000")
                .run(context -> assertTrue(context.containsBean("outboxDispatchScheduler")));
    }

    @Test
    void registersDispatcherAndDefaultsWhenKafkaTransportIsEnabled() {
        contextRunner.withPropertyValues(
                "banking.messaging.kafka.enabled=true",
                "banking.messaging.outbox.enabled=true")
                .run(context -> {
                    assertTrue(context.containsBean("outboxDispatchService"));
                    assertNotNull(context.getBean(OutboxDispatchService.class));
                    assertNotNull(context.getBean(OutboxRetryPolicy.class));
                    assertNotNull(context.getBean(java.time.Clock.class));
                });
    }
}
