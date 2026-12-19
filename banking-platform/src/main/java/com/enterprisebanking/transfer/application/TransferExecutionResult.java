package com.enterprisebanking.transfer.application;

import com.enterprisebanking.transfer.domain.Transfer;
import java.util.Objects;

/** Result of an atomic transfer command; replayed=true means no second posting occurred. */
public record TransferExecutionResult(Transfer transfer, boolean replayed) {
    public TransferExecutionResult {
        Objects.requireNonNull(transfer, "transfer must not be null");
    }
}
