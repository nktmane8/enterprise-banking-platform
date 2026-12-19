package com.enterprisebanking.outbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(prefix = "banking.messaging.kafka", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "banking.messaging.outbox", name = "enabled", havingValue = "true")
public class OutboxSchedulingConfiguration {

    @Bean
    OutboxDispatchScheduler outboxDispatchScheduler(
            OutboxDispatchService service,
            @Value("${banking.messaging.outbox.worker-id:${HOSTNAME:local-outbox-worker}}") String workerIdPrefix,
            @Value("${banking.messaging.outbox.batch-size:100}") int batchSize,
            @Value("${banking.messaging.outbox.lease-duration:30s}") String leaseDuration) {
        return new OutboxDispatchScheduler(
                service, workerIdPrefix, batchSize, DurationStyle.detectAndParse(leaseDuration));
    }
}
