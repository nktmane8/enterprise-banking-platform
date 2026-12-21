package com.enterprisebanking.messaging;

import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountCategory;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import com.enterprisebanking.ledger.persistence.JdbcJournalEntryRepository;
import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.application.TransferExecutionResult;
import com.enterprisebanking.transfer.application.TransferOrchestrationService;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.TransferRequest;
import com.enterprisebanking.reconciliation.ReconciliationResult;
import com.enterprisebanking.reconciliation.ReconciliationService;
import com.enterprisebanking.inbox.InboxProcessingService;
import com.enterprisebanking.inbox.InboxMessageConflictException;
import com.enterprisebanking.outbox.DispatchBatchResult;
import com.enterprisebanking.outbox.OutboxDispatchService;
import com.enterprisebanking.outbox.OutboxEvent;
import com.enterprisebanking.outbox.OutboxEventPublisher;
import com.enterprisebanking.outbox.OutboxRetryPolicy;
import com.enterprisebanking.outbox.JdbcOutboxRepository;
import com.enterprisebanking.messaging.kafka.KafkaOutboxEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PostgresMessagingReconciliationTest {
    private static final Instant NOW = Instant.parse("2026-12-19T07:00:00Z");
    private static final Currency INR = Currency.getInstance("INR");
    private static final UUID BANK_ACCOUNT_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000401");
    private static final LedgerAccountId CASH_LEDGER =
            new LedgerAccountId(UUID.fromString("00000000-0000-0000-0000-000000000402"));
    private static final LedgerAccountId CUSTOMER_LEDGER =
            new LedgerAccountId(UUID.fromString("00000000-0000-0000-0000-000000000403"));

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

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
    private JdbcJournalEntryRepository journalRepository;

    @Autowired
    private JdbcOutboxRepository outboxRepository;

    @Autowired
    private InboxProcessingService inboxProcessingService;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private TransferOrchestrationService transferOrchestrationService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void resetAndSeedLedger() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE inbox_message, reconciliation_exception, reconciliation_run,
                    outbox_event, bank_account, ledger_account, transfer_lifecycle,
                    transfer_idempotency, journal_line, journal_entry CASCADE
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS inbox_test_effect (
                    event_id uuid PRIMARY KEY
                )
                """);
        jdbcTemplate.execute("TRUNCATE TABLE inbox_test_effect");

        insertLedgerAccount(CASH_LEDGER, "RECON-CASH", "ASSET");
        insertLedgerAccount(CUSTOMER_LEDGER, "RECON-CUSTOMER", "LIABILITY");
        jdbcTemplate.update("""
                insert into bank_account (
                    id, customer_id, account_type, currency, status,
                    ledger_account_id, available_balance, version, opened_at
                ) values (?, ?, 'SAVINGS', 'INR', 'ACTIVE', ?, 100.00, 1, ?)
                """, BANK_ACCOUNT_ID,
                UUID.fromString("00000000-0000-0000-0000-000000000404"),
                CUSTOMER_LEDGER.value(), Timestamp.from(NOW));

        JournalEntry opening = JournalEntry.draft(
                "RECON-OPENING-001",
                "Reconciliation opening balance",
                NOW,
                List.of(
                        new JournalLine(CASH_LEDGER, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("100.00"), INR)),
                        new JournalLine(CUSTOMER_LEDGER, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("100.00"), INR))));
        opening.post();
        journalRepository.savePosted(opening);
    }

    @Test
    void outboxDispatcherPublishesAndMarksTheEventPublished() {
        UUID eventId = insertOutboxEvent("OutboxPublished");
        AtomicInteger published = new AtomicInteger();
        OutboxEventPublisher publisher = event -> published.incrementAndGet();
        OutboxDispatchService dispatcher = dispatcher(publisher, 3);

        DispatchBatchResult result = dispatcher.dispatchBatch(
                "worker-publish", 10, Duration.ofSeconds(30));

        assertEquals(1, result.claimedCount());
        assertEquals(1, result.publishedCount());
        assertEquals(0, result.retryScheduledCount());
        assertEquals(1, published.get());
        assertEquals("PUBLISHED", outboxStatus(eventId));
    }

    @Test
    void postgresOutboxAndKafkaRedeliverWhenBrokerAcknowledgementIsLost() throws Exception {
        try (KafkaContainer kafka = new KafkaContainer(
                DockerImageName.parse("apache/kafka-native:3.8.0"))) {
            kafka.start();
            String topic = "banking.outbox.e2e";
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
                KafkaOutboxEventPublisher brokerPublisher =
                        new KafkaOutboxEventPublisher(template, topic, Duration.ofSeconds(10));
                UUID eventId = insertOutboxEvent("OutboxKafkaRedelivery");
                AtomicInteger attempts = new AtomicInteger();
                OutboxEventPublisher lostAcknowledgement = event -> {
                    brokerPublisher.publish(event);
                    if (attempts.incrementAndGet() == 1) {
                        throw new IllegalStateException(
                                "simulated acknowledgement loss after broker accepted the record");
                    }
                };

                OutboxDispatchService firstAttempt = new OutboxDispatchService(
                        outboxRepository, lostAcknowledgement, Clock.fixed(NOW, ZoneOffset.UTC),
                        new OutboxRetryPolicy(Duration.ofSeconds(5), Duration.ofMinutes(1)), 3);
                DispatchBatchResult firstResult = firstAttempt.dispatchBatch(
                        "worker-kafka-e2e", 10, Duration.ofSeconds(30));
                assertEquals(1, firstResult.retryScheduledCount());
                assertEquals("PENDING", outboxStatus(eventId));

                OutboxDispatchService redelivery = new OutboxDispatchService(
                        outboxRepository, brokerPublisher,
                        Clock.fixed(NOW.plusSeconds(5), ZoneOffset.UTC),
                        new OutboxRetryPolicy(Duration.ofSeconds(5), Duration.ofMinutes(1)), 3);
                DispatchBatchResult retryResult = redelivery.dispatchBatch(
                        "worker-kafka-e2e", 10, Duration.ofSeconds(30));
                assertEquals(1, retryResult.publishedCount());
                assertEquals("PUBLISHED", outboxStatus(eventId));

                Properties consumerProperties = new Properties();
                consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                        kafka.getBootstrapServers());
                consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG,
                        "banking-outbox-e2e-test");
                consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
                consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
                consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);
                consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                        StringDeserializer.class);
                try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProperties)) {
                    consumer.assign(List.of(new TopicPartition(topic, 0)));
                    long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
                    List<org.apache.kafka.clients.consumer.ConsumerRecord<String, String>> received =
                            new java.util.ArrayList<>();
                    while (System.nanoTime() < deadline && received.size() < 2) {
                        var records = consumer.poll(Duration.ofMillis(250));
                        records.records(topic).forEach(received::add);
                    }
                    assertEquals(2, received.size(),
                            "A broker-accepted event with a lost acknowledgement must be redelivered");
                    for (var record : received) {
                        assertEquals(eventId.toString(), new String(
                                record.headers().lastHeader("event-id").value(),
                                java.nio.charset.StandardCharsets.UTF_8));
                        assertEquals(new ObjectMapper().readTree("{\"test\":true}"),
                                new ObjectMapper().readTree(record.value()));
                    }
                }
            } finally {
                producerFactory.destroy();
            }
        }
    }

    @Test
    void publisherFailureSchedulesRetryWithoutLosingTheOutboxEvent() {
        UUID eventId = insertOutboxEvent("OutboxRetry");
        OutboxEventPublisher publisher = event -> {
            throw new IllegalStateException("simulated broker outage");
        };
        OutboxDispatchService dispatcher = dispatcher(publisher, 3);

        DispatchBatchResult result = dispatcher.dispatchBatch(
                "worker-retry", 10, Duration.ofSeconds(30));

        assertEquals(1, result.claimedCount());
        assertEquals(1, result.retryScheduledCount());
        assertEquals("PENDING", outboxStatus(eventId));
        assertEquals(1, outboxAttemptCount(eventId));
        assertEquals(Timestamp.from(NOW.plusSeconds(5)),
                jdbcTemplate.queryForObject(
                        "select next_attempt_at from outbox_event where event_id = ?",
                        Timestamp.class, eventId));
        assertEquals("IllegalStateException", jdbcTemplate.queryForObject(
                "select last_error from outbox_event where event_id = ?",
                String.class, eventId));
    }

    @Test
    void exhaustedOutboxRetriesMoveEventToTerminalFailedState() {
        UUID eventId = insertOutboxEvent("OutboxDeadLetter");
        OutboxEventPublisher publisher = event -> {
            throw new IllegalStateException("simulated broker outage");
        };
        OutboxDispatchService dispatcher = dispatcher(publisher, 1);

        DispatchBatchResult result = dispatcher.dispatchBatch(
                "worker-dead-letter", 10, Duration.ofSeconds(30));

        assertEquals(1, result.deadLetteredCount());
        assertEquals("FAILED", outboxStatus(eventId));
        assertEquals(1, outboxAttemptCount(eventId));
    }

    @Test
    void expiredOutboxLeaseCanBeReclaimedByAnotherWorker() {
        UUID eventId = insertOutboxEvent("OutboxLeaseRecovery");

        List<OutboxEvent> firstClaim = outboxRepository.claimDue(
                "worker-crashed", NOW, Duration.ofSeconds(10), 10);
        List<OutboxEvent> recovered = outboxRepository.claimDue(
                "worker-recovery", NOW.plusSeconds(11), Duration.ofSeconds(10), 10);

        assertEquals(1, firstClaim.size());
        assertEquals(1, recovered.size());
        assertEquals(eventId, recovered.get(0).eventId());
        assertEquals(2, recovered.get(0).attemptCount());
        assertEquals("worker-recovery", jdbcTemplate.queryForObject(
                "select lock_owner from outbox_event where event_id = ?",
                String.class, eventId));
    }

    @Test
    void concurrentOutboxWorkersClaimDisjointEvents() throws Exception {
        insertOutboxEvent("OutboxConcurrentA");
        insertOutboxEvent("OutboxConcurrentB");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<List<OutboxEvent>> first = executor.submit(() -> claimAfterBarrier(
                    "worker-a", ready, start));
            Future<List<OutboxEvent>> second = executor.submit(() -> claimAfterBarrier(
                    "worker-b", ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();
            UUID firstId = first.get(20, TimeUnit.SECONDS).get(0).eventId();
            UUID secondId = second.get(20, TimeUnit.SECONDS).get(0).eventId();
            assertFalse(firstId.equals(secondId));
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void inboxProcessesAnEventOnlyOncePerConsumer() {
        UUID eventId = UUID.randomUUID();
        String payload = "{\"type\":\"AccountChanged\"}";

        boolean first = inboxProcessingService.processOnce(
                "account-projection", eventId, payload,
                () -> jdbcTemplate.update(
                        "insert into inbox_test_effect(event_id) values (?)", eventId));
        boolean replay = inboxProcessingService.processOnce(
                "account-projection", eventId, payload,
                () -> jdbcTemplate.update(
                        "insert into inbox_test_effect(event_id) values (?)", eventId));

        assertTrue(first);
        assertFalse(replay);
        assertEquals(1L, count("inbox_message"));
        assertEquals(1L, count("inbox_test_effect"));
        assertEquals("PROCESSED", jdbcTemplate.queryForObject(
                "select status from inbox_message where consumer_name = ? and event_id = ?",
                String.class, "account-projection", eventId));
    }

    @Test
    void inboxRejectsReuseOfAnEventIdWithDifferentPayload() {
        UUID eventId = UUID.randomUUID();
        String originalPayload = "{\"type\":\"AccountChanged\"}";

        boolean first = inboxProcessingService.processOnce(
                "account-projection", eventId, originalPayload,
                () -> jdbcTemplate.update(
                        "insert into inbox_test_effect(event_id) values (?)", eventId));
        assertTrue(first);

        org.junit.jupiter.api.Assertions.assertThrows(
                InboxMessageConflictException.class,
                () -> inboxProcessingService.processOnce(
                        "account-projection", eventId, "{\"type\":\"AccountDeleted\"}",
                        () -> jdbcTemplate.update(
                                "insert into inbox_test_effect(event_id) values (?)", eventId)));

        assertEquals(1L, count("inbox_message"));
        assertEquals(1L, count("inbox_test_effect"));
    }

    @Test
    void inboxRegistrationAndHandlerEffectsRollbackTogetherOnFailure() {
        UUID eventId = UUID.randomUUID();

        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> inboxProcessingService.processOnce(
                        "account-projection", eventId, "{\"type\":\"AccountChanged\"}",
                        () -> {
                            jdbcTemplate.update(
                                    "insert into inbox_test_effect(event_id) values (?)", eventId);
                            throw new IllegalStateException("simulated consumer failure");
                        }));

        assertEquals(0L, count("inbox_message"));
        assertEquals(0L, count("inbox_test_effect"));
    }

    @Test
    void reconciliationCompletesWithoutDifferencesForConsistentLedgerAndProjection() {
        ReconciliationResult result = reconciliationService.reconcile();

        assertNotNull(result.runId());
        assertEquals(1, result.accountCount());
        assertEquals(0, result.discrepancyCount());
        assertEquals("COMPLETED", jdbcTemplate.queryForObject(
                "select status from reconciliation_run where run_id = ?",
                String.class, result.runId()));
        assertEquals(0L, count("reconciliation_exception"));
    }

    @Test
    void reconciliationRecordsProjectionDriftWithoutSilentlyChangingTheBalance() {
        jdbcTemplate.update("update bank_account set available_balance = 99.00 where id = ?",
                BANK_ACCOUNT_ID);

        ReconciliationResult result = reconciliationService.reconcile();

        assertEquals(1, result.discrepancyCount());
        assertEquals(1L, count("reconciliation_exception"));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select difference from reconciliation_exception where run_id = ?",
                BigDecimal.class, result.runId()).compareTo(new BigDecimal("-1.00")));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select available_balance from bank_account where id = ?",
                BigDecimal.class, BANK_ACCOUNT_ID).compareTo(new BigDecimal("99.00")));
    }

    @Test
    void reconciliationIsolatesLedgerBalanceByCurrencyForSameSubledger() {
        Currency usd = Currency.getInstance("USD");
        JournalEntry usdOpening = JournalEntry.draft(
                "RECON-USD-OPENING-001",
                "USD opening balance on the same customer subledger",
                NOW,
                List.of(
                        new JournalLine(CASH_LEDGER, EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("50.00"), usd)),
                        new JournalLine(CUSTOMER_LEDGER, EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("50.00"), usd))));
        usdOpening.post();
        journalRepository.savePosted(usdOpening);

        ReconciliationResult result = reconciliationService.reconcile();

        assertEquals(1, result.accountCount());
        assertEquals(0, result.discrepancyCount(),
                "USD ledger lines must not be added to the INR bank-account balance");
        assertEquals(0L, count("reconciliation_exception"));
    }

    @Test
    void reconciliationUsesTheNormalBalanceSideForEveryLedgerCategory() {
        for (LedgerAccountCategory category : LedgerAccountCategory.values()) {
            LedgerAccountId accountLedger = new LedgerAccountId(UUID.randomUUID());
            LedgerAccountCategory contraCategory =
                    category.normalBalance() == EntrySide.DEBIT
                            ? LedgerAccountCategory.LIABILITY
                            : LedgerAccountCategory.ASSET;
            LedgerAccountId contraLedger = new LedgerAccountId(UUID.randomUUID());
            insertLedgerAccount(accountLedger,
                    "RECON-CATEGORY-" + category.name(), category.name());
            insertLedgerAccount(contraLedger,
                    "RECON-CONTRA-" + category.name(), contraCategory.name());

            UUID bankAccountId = UUID.randomUUID();
            jdbcTemplate.update("""
                    insert into bank_account (
                        id, customer_id, account_type, currency, status,
                        ledger_account_id, available_balance, version, opened_at
                    ) values (?, ?, 'SAVINGS', 'INR', 'ACTIVE', ?, 10.00, 1, ?)
                    """, bankAccountId, UUID.randomUUID(),
                    accountLedger.value(), Timestamp.from(NOW));

            JournalEntry entry = JournalEntry.draft(
                    "RECON-CATEGORY-OPENING-" + category.name(),
                    "Synthetic normal-balance verification for " + category.name(),
                    NOW,
                    List.of(
                            new JournalLine(accountLedger, category.normalBalance(),
                                    new LedgerAmount(new BigDecimal("10.00"), INR)),
                            new JournalLine(contraLedger, category.normalBalance().opposite(),
                                    new LedgerAmount(new BigDecimal("10.00"), INR))));
            entry.post();
            journalRepository.savePosted(entry);
        }

        ReconciliationResult result = reconciliationService.reconcile();

        assertEquals(6, result.accountCount());
        assertEquals(0, result.discrepancyCount(),
                "Debit-normal and credit-normal categories must reconcile to positive balances");
        assertEquals(0L, count("reconciliation_exception"));
    }

    @Test
    void reconciliationUsesOneRepeatableReadSnapshotWhileTransferCommitsConcurrently() throws Exception {
        LedgerAccountId destinationLedger = new LedgerAccountId(
                UUID.fromString("00000000-0000-0000-0000-000000000410"));
        UUID destinationAccount = UUID.fromString(
                "00000000-0000-0000-0000-000000000409");
        UUID destinationCustomer = UUID.fromString(
                "00000000-0000-0000-0000-000000000408");
        insertLedgerAccount(destinationLedger, "RECON-DESTINATION", "LIABILITY");
        jdbcTemplate.update("""
                insert into bank_account (
                    id, customer_id, account_type, currency, status,
                    ledger_account_id, available_balance, version, opened_at
                ) values (?, ?, 'SAVINGS', 'INR', 'ACTIVE', ?, 0.00, 1, ?)
                """, destinationAccount, destinationCustomer,
                destinationLedger.value(), Timestamp.from(NOW));

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            jdbcTemplate.execute("""
                    CREATE OR REPLACE FUNCTION delay_reconciliation_snapshot_test()
                    RETURNS trigger LANGUAGE plpgsql
                    AS 'BEGIN PERFORM pg_sleep(3); RETURN NEW; END;';
                    """);
            jdbcTemplate.execute("""
                    CREATE TRIGGER trg_delay_reconciliation_snapshot_test
                    BEFORE INSERT ON reconciliation_run
                    FOR EACH ROW EXECUTE FUNCTION delay_reconciliation_snapshot_test();
                    """);

            Future<ReconciliationResult> reconciliation = executor.submit(
                    reconciliationService::reconcile);
            // Wait until PostgreSQL confirms the reconciliation INSERT trigger is
            // sleeping. The INSERT statement has already acquired the repeatable-read
            // snapshot before the concurrent transfer is allowed to start.
            long snapshotDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            boolean snapshotHeld = false;
            while (System.nanoTime() < snapshotDeadline) {
                Long sleepingReconciliation = jdbcTemplate.queryForObject("""
                        select count(*)
                        from pg_stat_activity
                        where state = 'active'
                          and wait_event = 'PgSleep'
                          and lower(query) like 'insert into reconciliation_run%'
                        """, Long.class);
                if (sleepingReconciliation != null && sleepingReconciliation > 0) {
                    snapshotHeld = true;
                    break;
                }
                Thread.sleep(25);
            }
            assertTrue(snapshotHeld,
                    "The reconciliation transaction must hold its snapshot before the transfer begins");

            TransferRequest transferRequest = new TransferRequest(
                    new CustomerId(UUID.fromString(
                            "00000000-0000-0000-0000-000000000404")),
                    new IdempotencyKey("reconciliation-concurrent-transfer"),
                    new AccountId(BANK_ACCOUNT_ID),
                    INR,
                    new AccountId(destinationAccount),
                    INR,
                    new TransferAmount(new BigDecimal("20.00"), INR));
            TransferExecutionResult transfer = transferOrchestrationService.execute(transferRequest);
            assertFalse(transfer.replayed());

            ReconciliationResult result = reconciliation.get(10, TimeUnit.SECONDS);
            assertEquals(2, result.accountCount(),
                    "The run must include both accounts from its original snapshot");
            assertEquals(0, result.discrepancyCount(),
                    "The atomic transfer must not appear partially in a repeatable-read snapshot");
            assertEquals(2L, count("bank_account"));
            assertEquals(2L, count("journal_entry"),
                    "The transfer journal must commit even while reconciliation is running");
            assertEquals(1L, jdbcTemplate.queryForObject(
                    "select count(*) from journal_entry where reference like 'TRANSFER:%'", Long.class));
            assertEquals(1L, count("outbox_event"));
            assertEquals(0, jdbcTemplate.queryForObject(
                    "select available_balance from bank_account where id = ?",
                    BigDecimal.class, BANK_ACCOUNT_ID).compareTo(new BigDecimal("80.00")));
            assertEquals(0, jdbcTemplate.queryForObject(
                    "select available_balance from bank_account where id = ?",
                    BigDecimal.class, destinationAccount).compareTo(new BigDecimal("20.00")));
            assertEquals(0L, count("reconciliation_exception"));
        } finally {
            jdbcTemplate.execute(
                    "DROP TRIGGER IF EXISTS trg_delay_reconciliation_snapshot_test ON reconciliation_run");
            jdbcTemplate.execute(
                    "DROP FUNCTION IF EXISTS delay_reconciliation_snapshot_test()");
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private OutboxDispatchService dispatcher(OutboxEventPublisher publisher, int maxAttempts) {
        return new OutboxDispatchService(
                outboxRepository,
                publisher,
                Clock.fixed(NOW, ZoneOffset.UTC),
                new OutboxRetryPolicy(Duration.ofSeconds(5), Duration.ofMinutes(1)),
                maxAttempts);
    }

    private List<OutboxEvent> claimAfterBarrier(
            String worker,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting for concurrent claim start");
        }
        return outboxRepository.claimDue(worker, NOW, Duration.ofSeconds(30), 1);
    }

    private UUID insertOutboxEvent(String eventType) {
        UUID eventId = UUID.randomUUID();
        jdbcTemplate.update("""
                insert into outbox_event (
                    event_id, aggregate_type, aggregate_id, event_type, payload,
                    status, attempt_count, created_at, next_attempt_at
                ) values (?, 'TEST', ?, ?, ?::jsonb, 'PENDING', 0, ?, ?)
                """, eventId, UUID.randomUUID(), eventType, "{\"test\":true}",
                Timestamp.from(NOW), Timestamp.from(NOW));
        return eventId;
    }

    private void insertLedgerAccount(LedgerAccountId id, String code, String category) {
        jdbcTemplate.update("""
                insert into ledger_account (id, ledger_id, code, name, category, status, opened_at)
                values (?, ?, ?, ?, ?, 'ACTIVE', ?)
                """, id.value(), UUID.fromString("00000000-0000-0000-0000-000000000001"), code, code, category, Timestamp.from(NOW));
    }

    private String outboxStatus(UUID eventId) {
        return jdbcTemplate.queryForObject(
                "select status from outbox_event where event_id = ?", String.class, eventId);
    }

    private int outboxAttemptCount(UUID eventId) {
        return jdbcTemplate.queryForObject(
                "select attempt_count from outbox_event where event_id = ?", Integer.class, eventId);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
    }
}
