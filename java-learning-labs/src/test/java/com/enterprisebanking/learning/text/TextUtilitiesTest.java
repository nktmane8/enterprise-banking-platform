package com.enterprisebanking.learning.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextUtilitiesTest {

    @Test
    void countsUnicodeCodePointsRatherThanUtf16CodeUnits() {
        String value = "A\uD83D\uDE00B";

        assertEquals(4, value.length());
        assertEquals(3, TextUtilities.codePointCount(value));
    }

    @Test
    void countsCombiningMarkAsSeparateCodePointBeforeNormalization() {
        assertEquals(2, TextUtilities.codePointCount("e\u0301"));
        assertEquals(1, TextUtilities.codePointCount("é"));
    }

    @Test
    void truncatesWithoutSplittingSupplementaryCharacters() {
        assertEquals("A\uD83D\uDE00",
                TextUtilities.truncateByCodePoints("A\uD83D\uDE00B", 2));
    }

    @Test
    void truncationHandlesZeroAndValuesLongerThanInput() {
        String value = "BANK-REF-1001";

        assertEquals("", TextUtilities.truncateByCodePoints(value, 0));
        assertSame(value, TextUtilities.truncateByCodePoints(value, 100));
    }

    @Test
    void rejectsNegativeTruncationLimitAndNullInput() {
        assertThrows(IllegalArgumentException.class,
                () -> TextUtilities.truncateByCodePoints("ABC", -1));
        assertThrows(NullPointerException.class,
                () -> TextUtilities.truncateByCodePoints(null, 1));
    }

    @Test
    void canonicalizesEquivalentUnicodeSearchText() {
        String composed = "Caf\u00E9";
        String decomposed = "Cafe\u0301";

        assertEquals("café", TextUtilities.canonicalizeForSearch(composed));
        assertEquals(TextUtilities.canonicalizeForSearch(composed),
                TextUtilities.canonicalizeForSearch(decomposed));
    }

    @Test
    void searchCanonicalizationUsesLocaleIndependentCaseMapping() {
        assertEquals("i", TextUtilities.canonicalizeForSearch("I"));
    }

    @Test
    void blankCheckUsesJavaWhitespaceSemantics() {
        assertTrue(TextUtilities.isBlank(" \t\n"));
        assertTrue(TextUtilities.isBlank("\u2003"));
        assertFalse(TextUtilities.isBlank("A"));
        // Non-breaking space is not considered whitespace by Character.isWhitespace.
        assertFalse(TextUtilities.isBlank("\u00A0"));
    }

    @Test
    void rejectsNullForSearchAndBlankOperations() {
        assertThrows(NullPointerException.class,
                () -> TextUtilities.canonicalizeForSearch(null));
        assertThrows(NullPointerException.class,
                () -> TextUtilities.isBlank(null));
        assertThrows(NullPointerException.class,
                () -> TextUtilities.codePointCount(null));
    }
}
