package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.transfer.domain.Transfer;

import java.util.Objects;

public record TransferLifecycleRecord(Transfer transfer, long version) {
    public TransferLifecycleRecord {
        Objects.requireNonNull(transfer, "transfer must not be null");
        if (version < 1) {
            throw new IllegalArgumentException("lifecycle version must be positive");
        }
    }
}
