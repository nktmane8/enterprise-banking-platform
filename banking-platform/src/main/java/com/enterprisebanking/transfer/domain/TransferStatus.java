package com.enterprisebanking.transfer.domain;

/**
 * Business lifecycle of a transfer instruction.
 * UNKNOWN means an external outcome cannot yet be established; it is not FAILED.
 */
public enum TransferStatus {
    INITIATED,
    PROCESSING,
    PENDING,
    UNKNOWN,
    SUCCEEDED,
    FAILED,
    REVERSED
}
