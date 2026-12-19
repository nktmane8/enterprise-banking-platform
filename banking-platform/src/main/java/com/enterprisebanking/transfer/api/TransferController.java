package com.enterprisebanking.transfer.api;

import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.transfer.application.TransferExecutionResult;
import com.enterprisebanking.transfer.application.TransferOrchestrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

/**
 * Thin HTTP adapter. Customer identity comes exclusively from the authenticated
 * servlet Principal; a caller cannot select another customer in the JSON body.
 */
@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferOrchestrationService orchestrationService;

    public TransferController(TransferOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create(
            Principal principal,
            @Valid @RequestBody CreateTransferRequest request) {
        if (principal == null) {
            throw new UnauthenticatedRequestException();
        }

        final CustomerId customerId;
        try {
            customerId = new CustomerId(UUID.fromString(principal.getName()));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new UnauthenticatedRequestException();
        }

        TransferExecutionResult result =
                orchestrationService.execute(request.toCommand(customerId));
        return ResponseEntity.status(result.replayed() ? HttpStatus.OK : HttpStatus.CREATED)
                .body(TransferResponse.from(result));
    }
}
