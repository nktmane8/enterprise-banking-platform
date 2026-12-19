package com.enterprisebanking.learning.text;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/**
 * Small Java 17 string exercises using synthetic reference text.
 *
 * Search canonicalization is deliberately not an identity or authorization rule.
 */
public final class TextUtilities {

    private TextUtilities() {
    }

    /**
     * Counts Unicode code points, not UTF-16 code units.
     */
    public static int codePointCount(String value) {
        Objects.requireNonNull(value, "value must not be null");
        return value.codePointCount(0, value.length());
    }

    /**
     * Truncates at a Unicode code-point boundary without splitting a surrogate pair.
     *
     * @param value input text
     * @param maxCodePoints maximum number of code points to retain
     * @return the original value when it already fits, otherwise a prefix
     */
    public static String truncateByCodePoints(String value, int maxCodePoints) {
        Objects.requireNonNull(value, "value must not be null");
        if (maxCodePoints < 0) {
            throw new IllegalArgumentException("maxCodePoints must not be negative");
        }

        int count = value.codePointCount(0, value.length());
        if (count <= maxCodePoints) {
            return value;
        }

        int endOffset = value.offsetByCodePoints(0, maxCodePoints);
        return value.substring(0, endOffset);
    }

    /**
     * Produces locale-independent NFC-normalized lowercase text for search matching.
     *
     * This is not suitable as a universal identifier, authentication, or authorization
     * normalization policy. Domain-specific identity rules must be explicit.
     */
    public static String canonicalizeForSearch(String value) {
        Objects.requireNonNull(value, "value must not be null");

        String normalized = Normalizer.normalize(value, Normalizer.Form.NFC);
        String lowerCase = normalized.toLowerCase(Locale.ROOT);
        return Normalizer.normalize(lowerCase, Normalizer.Form.NFC);
    }

    /**
     * Uses String.isBlank semantics (Unicode whitespace as defined by the JDK).
     */
    public static boolean isBlank(String value) {
        Objects.requireNonNull(value, "value must not be null");
        return value.isBlank();
    }
}
