package com.enterprisebanking.transfer.api;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.ledger.domain.EntrySide;
import com.enterprisebanking.ledger.domain.JournalEntry;
import com.enterprisebanking.ledger.domain.JournalLine;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAmount;
import com.enterprisebanking.ledger.persistence.JdbcJournalEntryRepository;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.servlet.Filter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://issuer.invalid",
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://issuer.invalid/jwks",
                "spring.security.oauth2.resourceserver.jwt.audiences=banking-api"
        })
class PostgresTransferHttpUncertainCommitTest {
    private static final Currency INR = Currency.getInstance("INR");
    private static final Instant OPENED_AT = Instant.parse("2026-12-19T06:00:00Z");
    private static final UUID SOURCE_CUSTOMER =
            UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID SOURCE_ACCOUNT =
            UUID.fromString("00000000-0000-0000-0000-000000000201");
    private static final UUID DESTINATION_ACCOUNT =
            UUID.fromString("00000000-0000-0000-0000-000000000202");
    private static final UUID CASH_LEDGER =
            UUID.fromString("00000000-0000-0000-0000-000000000301");
    private static final UUID SOURCE_LEDGER =
            UUID.fromString("00000000-0000-0000-0000-000000000302");
    private static final UUID DESTINATION_LEDGER =
            UUID.fromString("00000000-0000-0000-0000-000000000303");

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
    private WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @BeforeEach
    void resetAndSeedAccounts() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE outbox_event, bank_account, ledger_account,
                    transfer_lifecycle, transfer_idempotency, journal_line, journal_entry CASCADE
                """);
        insertLedgerAccount(CASH_LEDGER, "CASH-CONTROL", "ASSET");
        insertLedgerAccount(SOURCE_LEDGER, "CUSTOMER-SOURCE-001", "LIABILITY");
        insertLedgerAccount(DESTINATION_LEDGER, "CUSTOMER-DESTINATION-001", "LIABILITY");
        insertBankAccount(SOURCE_ACCOUNT, SOURCE_CUSTOMER, SOURCE_LEDGER, "500.00");
        insertBankAccount(DESTINATION_ACCOUNT,
                UUID.fromString("00000000-0000-0000-0000-000000000102"),
                DESTINATION_LEDGER, "0.00");

        JournalEntry opening = JournalEntry.draft(
                "OPENING-" + SOURCE_ACCOUNT,
                "Opening customer deposit balance",
                OPENED_AT,
                List.of(
                        new JournalLine(new LedgerAccountId(CASH_LEDGER), EntrySide.DEBIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR)),
                        new JournalLine(new LedgerAccountId(SOURCE_LEDGER), EntrySide.CREDIT,
                                new LedgerAmount(new BigDecimal("500.00"), INR))));
        opening.post();
        journalRepository.savePosted(opening);

        AtomicBoolean loseFirstResponse = new AtomicBoolean(true);
        Filter responseLoss = (request, response, chain) -> {
            chain.doFilter(request, response);
            if (loseFirstResponse.compareAndSet(true, false)) {
                throw new IOException("simulated client connection loss after database commit");
            }
        };
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .addFilters(responseLoss)
                .build();
    }

    @Test
    void lostHttpResponseAfterCommitCanBeSafelyRetriedWithoutDuplicatePosting() throws Exception {
        String requestBody = """
                {
                  "idempotencyKey": "http-uncertain-commit-001",
                  "sourceAccountId": "%s",
                  "destinationAccountId": "%s",
                  "sourceCurrency": "INR",
                  "destinationCurrency": "INR",
                  "amount": "100.00"
                }
                """.formatted(SOURCE_ACCOUNT, DESTINATION_ACCOUNT);

        assertThrows(Exception.class, () -> mvc.perform(post("/api/v1/transfers")
                .principal(() -> SOURCE_CUSTOMER.toString())
                .contentType("application/json")
                .content(requestBody)));

        // The response was lost, but the service transaction committed before the
        // filter simulated the transport failure.
        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, count("transfer_lifecycle"));
        assertEquals(1L, count("transfer_idempotency"));
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));

        mvc.perform(post("/api/v1/transfers")
                        .principal(() -> SOURCE_CUSTOMER.toString())
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.replayed").value(true));

        assertBalance(SOURCE_ACCOUNT, "400.00");
        assertBalance(DESTINATION_ACCOUNT, "100.00");
        assertEquals(1L, count("transfer_lifecycle"));
        assertEquals(1L, count("transfer_idempotency"));
        assertEquals(1L, countWhere("journal_entry", "reference like 'TRANSFER:%'"));
        assertEquals(1L, count("outbox_event"));
    }

    private void insertLedgerAccount(UUID id, String code, String category) {
        jdbcTemplate.update("""
                insert into ledger_account (id, ledger_id, code, name, category, status, opened_at)
                values (?, ?, ?, ?, ?, 'ACTIVE', ?)
                """, id, UUID.fromString("00000000-0000-0000-0000-000000000001"),
                code, code, category, Timestamp.from(OPENED_AT));
    }

    private void insertBankAccount(
            UUID id, UUID customerId, UUID ledgerAccountId, String balance) {
        jdbcTemplate.update("""
                insert into bank_account (
                    id, customer_id, account_type, currency, status,
                    ledger_account_id, available_balance, version, opened_at
                ) values (?, ?, 'SAVINGS', 'INR', 'ACTIVE', ?, ?, 1, ?)
                """, id, customerId, ledgerAccountId,
                new BigDecimal(balance), Timestamp.from(OPENED_AT));
    }

    private void assertBalance(UUID accountId, String expected) {
        BigDecimal actual = jdbcTemplate.queryForObject(
                "select available_balance from bank_account where id = ?",
                BigDecimal.class, accountId);
        assertEquals(0, actual.compareTo(new BigDecimal(expected)));
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
    }

    private long countWhere(String table, String condition) {
        return jdbcTemplate.queryForObject(
                "select count(*) from " + table + " where " + condition, Long.class);
    }
}
