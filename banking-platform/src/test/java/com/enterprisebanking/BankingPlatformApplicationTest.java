package com.enterprisebanking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BankingPlatformApplicationTest {

    @Autowired
    private HealthEndpoint healthEndpoint;

    @Test
    void applicationContextStartsAndHealthIsUp() {
        assertEquals(Status.UP, healthEndpoint.health().getStatus());
    }
}
