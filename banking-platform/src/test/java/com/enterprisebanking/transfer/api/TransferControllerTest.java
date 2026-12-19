package com.enterprisebanking.transfer.api;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.application.IdempotencyConflictException;
import com.enterprisebanking.transfer.application.InsufficientFundsException;
import com.enterprisebanking.transfer.application.TransferAuthorizationException;
import com.enterprisebanking.transfer.application.TransferAccountNotFoundException;
import com.enterprisebanking.transfer.application.TransferAccountUnavailableException;
import com.enterprisebanking.transfer.application.TransferExecutionResult;
import com.enterprisebanking.transfer.application.TransferOrchestrationService;
import com.enterprisebanking.transfer.domain.IdempotencyKey;
import com.enterprisebanking.transfer.domain.Transfer;
import com.enterprisebanking.transfer.domain.TransferId;
import com.enterprisebanking.transfer.domain.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TransferControllerTest {
    private static final UUID CUSTOMER_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID SOURCE_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000201");
    private static final UUID DESTINATION_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000202");
    private static final Instant NOW = Instant.parse("2026-12-19T08:00:00Z");

    private TransferOrchestrationService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(TransferOrchestrationService.class);
        mvc = standaloneSetup(new TransferController(service))
                .setControllerAdvice(new TransferApiExceptionHandler())
                .build();
    }

    @Test
    void createsTransferUsingAuthenticatedPrincipalRatherThanRequestBody() throws Exception {
        when(service.execute(any())).thenReturn(result(false));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUCCEEDED"))
                .andExpect(jsonPath("$.replayed").value(false));

        verify(service).execute(org.mockito.ArgumentMatchers.argThat(request ->
                request.initiatedBy().equals(new CustomerId(CUSTOMER_ID))));
    }

    @Test
    void returnsOkForIdempotentReplay() throws Exception {
        when(service.execute(any())).thenReturn(result(true));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.replayed").value(true));
    }

    @Test
    void rejectsMissingAuthenticatedPrincipal() throws Exception {
        mvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void rejectsMissingAmountWithHttp400BeforeCallingApplicationService() throws Exception {
        String invalid = validRequest().replace(",\n  \"amount\": \"100.00\"", "");

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsAmountBeyondDatabasePrecisionBeforeCallingApplicationService() throws Exception {
        String invalid = validRequest().replace("\"100.00\"", "\"1000000000000000.00\"");

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(service);
    }

    @Test
    void mapsIdempotencyPayloadConflictToHttp409() throws Exception {
        when(service.execute(any())).thenThrow(
                new IdempotencyConflictException("Idempotency key payload conflict"));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT"));
    }

    @Test
    void mapsInsufficientFundsToHttp422() throws Exception {
        when(service.execute(any())).thenThrow(
                new InsufficientFundsException("Insufficient available balance"));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"));
    }

    @Test
    void mapsMissingAccountToHttp404WithoutLeakingInternalDetails() throws Exception {
        when(service.execute(any())).thenThrow(
                new TransferAccountNotFoundException("Internal account identifier 123 was not found"));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("One or more accounts were not found"));
    }

    @Test
    void mapsUnavailableAccountToHttp409WithoutLeakingAccountState() throws Exception {
        when(service.execute(any())).thenThrow(
                new TransferAccountUnavailableException("The destination ledger account is CLOSED"));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("One or more accounts cannot process this transfer"));
    }

    @Test
    void mapsSourceAccountOwnershipFailureToHttp403() throws Exception {
        when(service.execute(any())).thenThrow(
                new TransferAuthorizationException("Source account ownership check failed"));

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("TRANSFER_FORBIDDEN"));
    }

    @Test
    void rejectsInvalidAmountWithHttp400BeforeCallingApplicationService() throws Exception {
        String invalid = validRequest().replace("\"100.00\"", "\"0.00\"");

        mvc.perform(post("/api/v1/transfers")
                        .with(authenticatedAs(CUSTOMER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    private TransferExecutionResult result(boolean replayed) {
        Currency inr = Currency.getInstance("INR");
        TransferRequest request = new TransferRequest(
                new CustomerId(CUSTOMER_ID),
                new IdempotencyKey("api-transfer-test"),
                new AccountId(SOURCE_ID),
                inr,
                new AccountId(DESTINATION_ID),
                inr,
                new TransferAmount(new BigDecimal("100.00"), inr));
        Transfer transfer = Transfer.initiate(TransferId.generate(), request, NOW)
                .startProcessing(NOW.plusSeconds(1))
                .markSucceeded(NOW.plusSeconds(2));
        return new TransferExecutionResult(transfer, replayed);
    }

    private static RequestPostProcessor authenticatedAs(UUID customerId) {
        return request -> {
            request.setUserPrincipal(() -> customerId.toString());
            return request;
        };
    }

    private static String validRequest() {
        return """
                {
                  "idempotencyKey": "api-transfer-test",
                  "sourceAccountId": "%s",
                  "destinationAccountId": "%s",
                  "sourceCurrency": "INR",
                  "destinationCurrency": "INR",
                  "amount": "100.00"
                }
                """.formatted(SOURCE_ID, DESTINATION_ID);
    }
}
