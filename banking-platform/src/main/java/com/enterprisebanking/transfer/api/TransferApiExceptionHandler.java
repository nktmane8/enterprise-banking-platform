package com.enterprisebanking.transfer.api;

import com.enterprisebanking.transfer.application.IdempotencyConflictException;
import com.enterprisebanking.transfer.application.InsufficientFundsException;
import com.enterprisebanking.transfer.application.TransferAccountNotFoundException;
import com.enterprisebanking.transfer.application.TransferAccountUnavailableException;
import com.enterprisebanking.transfer.application.TransferAuthorizationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TransferApiExceptionHandler {

    @ExceptionHandler(UnauthenticatedRequestException.class)
    ResponseEntity<ApiError> unauthenticated(UnauthenticatedRequestException exception) {
        return error(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", exception.getMessage());
    }

    @ExceptionHandler(TransferAuthorizationException.class)
    ResponseEntity<ApiError> forbidden(TransferAuthorizationException exception) {
        return error(HttpStatus.FORBIDDEN, "TRANSFER_FORBIDDEN", exception.getMessage());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    ResponseEntity<ApiError> idempotencyConflict(IdempotencyConflictException exception) {
        return error(HttpStatus.CONFLICT, "IDEMPOTENCY_CONFLICT", exception.getMessage());
    }

    @ExceptionHandler(TransferAccountUnavailableException.class)
    ResponseEntity<ApiError> accountUnavailable(TransferAccountUnavailableException exception) {
        return error(HttpStatus.CONFLICT, "ACCOUNT_UNAVAILABLE", exception.getMessage());
    }

    @ExceptionHandler(TransferAccountNotFoundException.class)
    ResponseEntity<ApiError> accountNotFound(TransferAccountNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    ResponseEntity<ApiError> insufficientFunds(InsufficientFundsException exception) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_FUNDS", exception.getMessage());
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class
    })
    ResponseEntity<ApiError> invalidRequest(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "The transfer request is invalid");
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message));
    }
}
