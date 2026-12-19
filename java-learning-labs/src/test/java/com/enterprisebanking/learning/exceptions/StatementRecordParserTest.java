package com.enterprisebanking.learning.exceptions;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatementRecordParserTest {

    private final StatementRecordParser parser = new StatementRecordParser();

    @Test
    void parsesValidSyntheticStatementLine() throws StatementFormatException {
        StatementRecord record = parser.parse("SIM-REF-1001|125.50", 7);

        assertEquals("SIM-REF-1001", record.reference());
        assertEquals(new BigDecimal("125.50"), record.amount());
        assertEquals(7, record.lineNumber());
    }

    @Test
    void rejectsBlankLineWithCheckedFormatException() {
        StatementFormatException error = assertThrows(StatementFormatException.class,
                () -> parser.parse("  ", 3));

        assertEquals(3, error.lineNumber());
        assertTrue(error.getMessage().contains("blank"));
        assertNull(error.getCause());
    }

    @Test
    void rejectsMalformedFieldCount() {
        StatementFormatException error = assertThrows(StatementFormatException.class,
                () -> parser.parse("SIM-REF-1002|10.00|EXTRA", 4));

        assertEquals(4, error.lineNumber());
        assertTrue(error.getMessage().contains("format"));
    }

    @Test
    void wrapsNumericParsingFailureAndPreservesCause() {
        StatementFormatException error = assertThrows(StatementFormatException.class,
                () -> parser.parse("SIM-REF-1003|not-a-number", 5));

        assertTrue(error.getCause() instanceof NumberFormatException);
        assertEquals(5, error.lineNumber());
    }

    @Test
    void rejectsNonPositiveAmount() {
        StatementFormatException error = assertThrows(StatementFormatException.class,
                () -> parser.parse("SIM-REF-1004|0.00", 6));

        assertTrue(error.getMessage().contains("positive"));
        assertNull(error.getCause());
    }

    @Test
    void doesNotEchoUntrustedInputInExceptionMessage() {
        String rawInput = "PRIVATE-SYNTHETIC-DETAIL|not-a-number";

        StatementFormatException error = assertThrows(StatementFormatException.class,
                () -> parser.parse(rawInput, 9));

        assertFalse(error.getMessage().contains(rawInput));
    }

    @Test
    void statementRecordEnforcesItsOwnInvariants() {
        assertThrows(NullPointerException.class,
                () -> new StatementRecord(null, BigDecimal.ONE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new StatementRecord("  ", BigDecimal.ONE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new StatementRecord("SIM-REF-1006", BigDecimal.ZERO, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new StatementRecord("SIM-REF-1007", BigDecimal.ONE, 0));
    }

    @Test
    void rejectsNullLineAndInvalidLineNumberAsProgrammingErrors() {
        assertThrows(NullPointerException.class, () -> parser.parse(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("SIM-REF-1005|1.00", 0));
    }
}
