package com.enterprisebanking.learning.exceptions;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Parses a deliberately small synthetic statement format: REFERENCE|AMOUNT.
 */
public final class StatementRecordParser {

    public StatementRecord parse(String line, long lineNumber) throws StatementFormatException {
        Objects.requireNonNull(line, "line must not be null");
        if (lineNumber < 1) {
            throw new IllegalArgumentException("lineNumber must be positive");
        }
        if (line.isBlank()) {
            throw new StatementFormatException(
                    "Statement line is blank", lineNumber,
                    new IllegalArgumentException("blank input"));
        }

        String[] fields = line.split("\\|", -1);
        if (fields.length != 2 || fields[0].isBlank() || fields[1].isBlank()) {
            throw new StatementFormatException(
                    "Statement line has an invalid format", lineNumber);
        }

        final BigDecimal amount;
        try {
            amount = new BigDecimal(fields[1].trim());
        } catch (NumberFormatException exception) {
            throw new StatementFormatException(
                    "Statement amount is not numeric", lineNumber, exception);
        }

        if (amount.signum() <= 0) {
            throw new StatementFormatException(
                    "Statement amount must be positive", lineNumber);
        }

        return new StatementRecord(fields[0].trim(), amount, lineNumber);
    }
}
