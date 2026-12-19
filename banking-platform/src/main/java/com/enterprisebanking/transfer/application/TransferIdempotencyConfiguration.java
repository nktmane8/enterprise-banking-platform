package com.enterprisebanking.transfer.application;

import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.persistence.TransferIdempotencyRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class TransferIdempotencyConfiguration {
    @Bean
    public Clock transferIdempotencyClock() {
        return Clock.systemUTC();
    }

    @Bean
    public TransferIdempotencyService transferIdempotencyService(
            TransferIdempotencyRepository repository,
            Clock transferIdempotencyClock) {
        return new TransferIdempotencyService(
                repository,
                transferIdempotencyClock,
                TransferId::generate);
    }
}
