package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.transfer.domain.TransferId;

public final class OptimisticLockConflictException extends RuntimeException {
    public OptimisticLockConflictException(TransferId transferId, long expectedVersion) {
        super("Transfer " + transferId.value()
                + " changed; expected version " + expectedVersion);
    }
}
