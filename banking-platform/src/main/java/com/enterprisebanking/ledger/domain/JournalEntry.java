package com.enterprisebanking.ledger.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Double-entry journal aggregate.
 *
 * Lines are immutable from construction. Posting validates that every
 * currency represented in the journal has equal debit and credit totals.
 * Persistence must enforce unique references and append-only posted rows.
 */
public final class JournalEntry {
    private static final int MAX_REFERENCE_LENGTH = 128;
    private static final int MAX_DESCRIPTION_LENGTH = 512;

    private final JournalEntryId id;
    private final String reference;
    private final String description;
    private final Instant createdAt;
    private final List<JournalLine> lines;
    private final JournalEntryId reversalOf;
    private JournalEntryStatus status;

    private JournalEntry(
            JournalEntryId id,
            String reference,
            String description,
            Instant createdAt,
            List<JournalLine> lines,
            JournalEntryId reversalOf) {
        this.id = Objects.requireNonNull(id, "journal entry id must not be null");
        this.reference = requireText(reference, "reference", MAX_REFERENCE_LENGTH);
        this.description = requireText(description, "description", MAX_DESCRIPTION_LENGTH);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.lines = List.copyOf(Objects.requireNonNull(lines, "lines must not be null"));
        this.reversalOf = reversalOf;
        this.status = JournalEntryStatus.DRAFT;
    }

    public static JournalEntry draft(
            String reference, String description, Instant createdAt, List<JournalLine> lines) {
        return new JournalEntry(
                JournalEntryId.generate(), reference, description, createdAt, lines, null);
    }

    public void post() {
        if (status != JournalEntryStatus.DRAFT) {
            throw new IllegalStateException("Only a draft journal entry can be posted");
        }
        validateBalanced();
        status = JournalEntryStatus.POSTED;
    }

    /**
     * Returns a validated posted copy without changing this draft. Persistence
     * can therefore fail without making the caller's draft appear posted.
     */
    public JournalEntry postedCopy() {
        JournalEntry copy = new JournalEntry(
                id, reference, description, createdAt, lines, reversalOf);
        copy.post();
        return copy;
    }

    /**
     * Reconstitutes a posted journal from durable storage and rechecks its
     * financial invariants before exposing it to callers.
     */
    public static JournalEntry restorePosted(
            JournalEntryId id,
            String reference,
            String description,
            Instant createdAt,
            List<JournalLine> lines,
            JournalEntryId reversalOf) {
        JournalEntry restored = new JournalEntry(
                id, reference, description, createdAt, lines, reversalOf);
        restored.post();
        return restored;
    }

    /**
     * Creates and posts a compensating entry. A repository must additionally
     * prevent more than one successful reversal of the same original entry.
     */
    public JournalEntry reverse(String reversalReference, Instant reversedAt) {
        if (status != JournalEntryStatus.POSTED) {
            throw new IllegalStateException("Only a posted journal entry can be reversed");
        }
        if (reversalOf != null) {
            throw new IllegalStateException("A reversal entry cannot itself be reversed");
        }
        List<JournalLine> reversedLines = lines.stream().map(JournalLine::reversed).toList();
        JournalEntry reversal = new JournalEntry(
                JournalEntryId.generate(),
                reversalReference,
                "Reversal of " + reference,
                reversedAt,
                reversedLines,
                id);
        reversal.post();
        return reversal;
    }

    private void validateBalanced() {
        if (lines.size() < 2) {
            throw new IllegalStateException("A journal entry requires at least two lines");
        }

        Map<Currency, BigDecimal> debits = new HashMap<>();
        Map<Currency, BigDecimal> credits = new HashMap<>();
        for (JournalLine line : lines) {
            Map<Currency, BigDecimal> totals =
                    line.side() == EntrySide.DEBIT ? debits : credits;
            totals.merge(line.amount().currency(), line.amount().value(), BigDecimal::add);
        }

        if (debits.isEmpty() || credits.isEmpty()) {
            throw new IllegalStateException("A journal entry requires debit and credit lines");
        }

        java.util.Set<Currency> currencies = new java.util.HashSet<>(debits.keySet());
        currencies.addAll(credits.keySet());
        for (Currency currency : currencies) {
            BigDecimal debitTotal = debits.getOrDefault(currency, BigDecimal.ZERO);
            BigDecimal creditTotal = credits.getOrDefault(currency, BigDecimal.ZERO);
            if (debitTotal.compareTo(creditTotal) != 0) {
                throw new IllegalStateException(
                        "Journal entry is not balanced for " + currency.getCurrencyCode()
                                + ": debits=" + debitTotal + ", credits=" + creditTotal);
            }
        }
    }

    private static String requireText(String value, String field, int maximumLength) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank() || value.length() > maximumLength) {
            throw new IllegalArgumentException(
                    field + " must contain between 1 and " + maximumLength + " characters");
        }
        return value;
    }

    public JournalEntryId id() { return id; }
    public String reference() { return reference; }
    public String description() { return description; }
    public Instant createdAt() { return createdAt; }
    public List<JournalLine> lines() { return lines; }
    public JournalEntryId reversalOf() { return reversalOf; }
    public JournalEntryStatus status() { return status; }
}
