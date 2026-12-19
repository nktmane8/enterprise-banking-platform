package com.enterprisebanking.outbox;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxWorkerConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(OutboxWorkerConfiguration.class)
            .withBean(JdbcOutboxRepository.class, () -> mock(JdbcOutboxRepository.class))
            .withBean(OutboxEventPublisher.class, () -> mock(OutboxEventPublisher.class));

    @Test
    void workerIsDisabledByDefault() {
        contextRunner.run(context -> {
            assertNull(context.getBeanProvider(OutboxDispatchService.class).getIfAvailable());
            assertNull(context.getBeanProvider(OutboxDispatchScheduler.class).getIfAvailable());
            assertNull(context.getBeanProvider(Clock.class).getIfAvailable());
        });
    }

    @Test
    void workerDoesNotStartUnlessKafkaAndOutboxAreBothExplicitlyEnabled() {
        contextRunner
                .withPropertyValues("banking.messaging.outbox.enabled=true")
                .run(context -> {
                    assertNull(context.getBeanProvider(OutboxDispatchService.class).getIfAvailable());
                    assertNull(context.getBeanProvider(OutboxDispatchScheduler.class).getIfAvailable());
                });
    }

    @Test
    void createsOptInWorkerAndDispatchesOneBatch() {
        contextRunner
                .withPropertyValues(
                        "banking.messaging.kafka.enabled=true",
                        "banking.messaging.outbox.enabled=true",
                        "banking.messaging.outbox.worker-id=test-worker",
                        "banking.messaging.outbox.batch-size=17",
                        "banking.messaging.outbox.lease-duration=45s",
                        "banking.messaging.outbox.maximum-attempts=4",
                        "banking.messaging.outbox.initial-retry-delay=2s",
                        "banking.messaging.outbox.maximum-retry-delay=1m",
                        "banking.messaging.outbox.poll-interval=1h")
                .run(context -> {
                    assertNotNull(context.getBean(Clock.class));
                    OutboxDispatchService service = context.getBean(OutboxDispatchService.class);
                    OutboxDispatchScheduler scheduler =
                            context.getBean(OutboxDispatchScheduler.class);
                    assertNotNull(service);

                    JdbcOutboxRepository repository = context.getBean(JdbcOutboxRepository.class);
                    when(repository.claimDue(
                            org.mockito.ArgumentMatchers.eq("test-worker"),
                            org.mockito.ArgumentMatchers.any(),
                            org.mockito.ArgumentMatchers.eq(java.time.Duration.ofSeconds(45)),
                            org.mockito.ArgumentMatchers.eq(17))).thenReturn(List.of());

                    DispatchBatchResult result = scheduler.dispatchOnce();

                    assertEquals(0, result.claimedCount());
                    assertEquals(0, result.publishedCount());
                    verify(repository).claimDue(
                            org.mockito.ArgumentMatchers.eq("test-worker"),
                            org.mockito.ArgumentMatchers.any(),
                            org.mockito.ArgumentMatchers.eq(java.time.Duration.ofSeconds(45)),
                            org.mockito.ArgumentMatchers.eq(17));
                });
    }
}
