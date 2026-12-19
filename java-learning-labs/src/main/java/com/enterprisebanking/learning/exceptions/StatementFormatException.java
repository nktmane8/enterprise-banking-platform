package com.enterprisebanking.learning.exceptions;

/**
 * Checked exception for a malformed synthetic statement record.
 */
public final class StatementFormatException extends Exception {

    private final long lineNumber;

    public StatementFormatException(String message, long lineNumber) {
        super(message);
        this.lineNumber = lineNumber;
    }

    public StatementFormatException(String message, long lineNumber, Throwable cause) {
        super(message, cause);
        this.lineNumber = lineNumber;
    }

    public long lineNumber() {
        return lineNumber;
    }
}
