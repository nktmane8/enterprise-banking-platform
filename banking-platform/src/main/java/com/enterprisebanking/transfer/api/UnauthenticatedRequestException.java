package com.enterprisebanking.transfer.api;

public final class UnauthenticatedRequestException extends RuntimeException {
    public UnauthenticatedRequestException() {
        super("An authenticated customer principal is required");
    }
}
