package com.enterprisebanking.security;

import com.enterprisebanking.transfer.application.TransferOrchestrationService;
import com.enterprisebanking.transfer.domain.TransferRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:p0-security;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.liquibase.enabled=false",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://issuer.invalid",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://issuer.invalid/jwks",
        "spring.security.oauth2.resourceserver.jwt.audiences=banking-api"
})
@AutoConfigureMockMvc
class TransferSecurityFilterChainTest {
    private static final String TRANSFER_JSON = """
            {
              "idempotencyKey": "security-filter-test",
              "sourceAccountId": "00000000-0000-0000-0000-000000000201",
              "destinationAccountId": "00000000-0000-0000-0000-000000000202",
              "sourceCurrency": "INR",
              "destinationCurrency": "INR",
              "amount": "10.00"
            }
            """;
    private static final String CUSTOMER_SUBJECT =
            "00000000-0000-0000-0000-000000000101";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferOrchestrationService orchestrationService;

    @Test
    void unauthenticatedTransferRequestIsRejectedBeforeControllerInvocation() throws Exception {
        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(orchestrationService);
    }

    @Test
    void authenticatedCallerWithoutTransferWriteScopeIsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/transfers")
                        .with(jwt().jwt(token -> token.subject(CUSTOMER_SUBJECT))
                                .authorities(new SimpleGrantedAuthority("SCOPE_transfers.read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(orchestrationService);
    }

    @Test
    void transferWriteScopePassesTheRealSecurityFilterChain() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "synthetic controller response"))
                .when(orchestrationService).execute(any(TransferRequest.class));

        mockMvc.perform(post("/api/v1/transfers")
                        .with(jwt().jwt(token -> token.subject(CUSTOMER_SUBJECT))
                                .authorities(new SimpleGrantedAuthority("SCOPE_transfers.write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON))
                .andExpect(status().isBadRequest());

        verify(orchestrationService).execute(any(TransferRequest.class));
    }

    @Test
    void healthEndpointRemainsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
