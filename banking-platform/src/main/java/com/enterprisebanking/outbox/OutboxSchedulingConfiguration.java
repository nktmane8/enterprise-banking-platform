package com.enterprisebanking.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(prefix = "banking.outbox.dispatch", name = "enabled", havingValue = "true")
public class OutboxSchedulingConfiguration {

    @Bean
    OutboxDispatchScheduler outboxDispatchScheduler(
            OutboxDispatchService service,
            @Value("${banking.outbox.dispatch.worker-id:${HOSTNAME:local-outbox-worker}}") String workerIdPrefix,
            @Value("${banking.outbox.dispatch.batch-size:100}") int batchSize,
            @Value("${banking.outbox.dispatch.lease-duration:30s}") Duration leaseDuration) {
        return new OutboxDispatchScheduler(service, workerIdPrefix, batchSize, leaseDuration);
    }
}
