package com.enterprisebanking.transfer.api;

import com.enterprisebanking.transfer.domain.Transfer;
import com.enterprisebanking.transfer.application.TransferExecutionResult;

import java.time.Instant;
import java.util.UUID;

public record TransferResponse(
        UUID transferId,
        String status,
        boolean replayed,
        Instant createdAt,
        Instant updatedAt) {

    public static TransferResponse from(TransferExecutionResult result) {
        Transfer transfer = result.transfer();
        return new TransferResponse(
                transfer.id().value(),
                transfer.status().name(),
                result.replayed(),
                transfer.createdAt(),
                transfer.updatedAt());
    }
}
