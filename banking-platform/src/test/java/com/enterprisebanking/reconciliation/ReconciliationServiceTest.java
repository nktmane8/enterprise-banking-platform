package com.enterprisebanking.reconciliation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReconciliationServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-20T00:00:00Z");
    private static final UUID BANK_ACCOUNT_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID LEDGER_ACCOUNT_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000102");

    @Mock
    private JdbcTemplate jdbcTemplate;

    private ReconciliationService service;

    @BeforeEach
    void setUp() {
        service = new ReconciliationService(
                jdbcTemplate, Clock.fixed(NOW, ZoneOffset.UTC));
        when(jdbcTemplate.queryForObject(
                "select count(*) from bank_account", Integer.class)).thenReturn(2);
        when(jdbcTemplate.update(anyString(), any(Object[].class))).thenReturn(1);
    }

    @Test
    void completesRunWhenEveryProjectionMatchesPostedLedgerBalance() throws SQLException {
        stubDifferences(List.of());

        ReconciliationResult result = service.reconcile();

        assertEquals(2, result.accountCount());
        assertEquals(0, result.discrepancyCount());
        assertEquals(NOW, result.startedAt());
        assertEquals(NOW, result.completedAt());
        verify(jdbcTemplate, never()).update(
                contains("insert into reconciliation_exception"), any(Object[].class));
        verify(jdbcTemplate).update(
                contains("set status = 'COMPLETED'"), any(Object[].class));
    }

    @Test
    void recordsExactPositiveAndNegativeProjectionDifferencesWithoutCorrectingBalances() throws SQLException {
        stubDifferences(List.of(
                new DifferenceRow(BANK_ACCOUNT_ID, LEDGER_ACCOUNT_ID, "INR",
                        new BigDecimal("125.00"), new BigDecimal("100.00")),
                new DifferenceRow(
                        UUID.fromString("00000000-0000-0000-0000-000000000201"),
                        UUID.fromString("00000000-0000-0000-0000-000000000202"),
                        "INR", new BigDecimal("94.75"), new BigDecimal("100.00"))));

        ReconciliationResult result = service.reconcile();

        assertEquals(2, result.accountCount());
        assertEquals(2, result.discrepancyCount());

        ArgumentCaptor<Object[]> exceptionArguments = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate, org.mockito.Mockito.times(2)).update(
                contains("insert into reconciliation_exception"), exceptionArguments.capture());

        List<Object[]> recorded = exceptionArguments.getAllValues();
        assertEquals(new BigDecimal("125.00"), recorded.get(0)[5]);
        assertEquals(new BigDecimal("100.00"), recorded.get(0)[6]);
        assertEquals(new BigDecimal("25.00"), recorded.get(0)[7]);
        assertEquals(new BigDecimal("94.75"), recorded.get(1)[5]);
        assertEquals(new BigDecimal("100.00"), recorded.get(1)[6]);
        assertEquals(new BigDecimal("-5.25"), recorded.get(1)[7]);
        assertEquals(Timestamp.from(NOW), recorded.get(0)[8]);
        assertEquals(Timestamp.from(NOW), recorded.get(1)[8]);

        verify(jdbcTemplate, never()).update(
                startsWith("update bank_account"), any(Object[].class));
        verify(jdbcTemplate, never()).update(
                startsWith("update ledger_account"), any(Object[].class));
    }

    @Test
    void refusesToCompleteRunWhenRunningStateWasNotUpdated() throws SQLException {
        stubDifferences(List.of());
        doReturn(0).when(jdbcTemplate).update(
                contains("set status = 'COMPLETED'"), any(Object[].class));

        assertThrows(IllegalStateException.class, service::reconcile);
    }

    @Test
    void propagatesDifferenceQueryFailureAndDoesNotMarkRunCompleted() {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class)))
                .thenThrow(new IllegalStateException("simulated query failure"));

        assertThrows(IllegalStateException.class, service::reconcile);

        verify(jdbcTemplate, never()).update(
                contains("set status = 'COMPLETED'"), any(Object[].class));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void stubDifferences(List<DifferenceRow> rows) throws SQLException {
        doAnswer(invocation -> {
            RowMapper mapper = invocation.getArgument(1);
            List<Object> mapped = new ArrayList<>();
            int rowNumber = 0;
            for (DifferenceRow row : rows) {
                ResultSet resultSet = mock(ResultSet.class);
                when(resultSet.getObject("bank_account_id")).thenReturn(row.bankAccountId());
                when(resultSet.getObject("ledger_account_id")).thenReturn(row.ledgerAccountId());
                when(resultSet.getString("currency")).thenReturn(row.currency());
                when(resultSet.getBigDecimal("projection_balance"))
                        .thenReturn(row.projectionBalance());
                when(resultSet.getBigDecimal("ledger_balance")).thenReturn(row.ledgerBalance());
                mapped.add(mapper.mapRow(resultSet, rowNumber++));
            }
            return mapped;
        }).when(jdbcTemplate).query(anyString(), any(RowMapper.class));
    }

    private record DifferenceRow(
            UUID bankAccountId,
            UUID ledgerAccountId,
            String currency,
            BigDecimal projectionBalance,
            BigDecimal ledgerBalance) {
    }
}
