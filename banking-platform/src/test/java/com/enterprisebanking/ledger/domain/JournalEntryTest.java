package com.enterprisebanking.ledger.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JournalEntryTest {
    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Instant NOW = Instant.parse("2026-12-19T00:00:00Z");
    private static final LedgerAccountId CASH = LedgerAccountId.generate();
    private static final LedgerAccountId CUSTOMER_DEPOSIT = LedgerAccountId.generate();

    private JournalLine debit(String amount, Currency currency) {
        return new JournalLine(CASH, EntrySide.DEBIT,
                new LedgerAmount(new BigDecimal(amount), currency));
    }

    private JournalLine credit(String amount, Currency currency) {
        return new JournalLine(CUSTOMER_DEPOSIT, EntrySide.CREDIT,
                new LedgerAmount(new BigDecimal(amount), currency));
    }

    @Test
    void postsBalancedJournal() {
        JournalEntry entry = balancedEntry("TX-1");
        entry.post();
        assertEquals(JournalEntryStatus.POSTED, entry.status());
    }

    @Test
    void createsAPostedCopyWithoutChangingTheDraft() {
        JournalEntry draft = balancedEntry("TX-1-COPY");

        JournalEntry posted = draft.postedCopy();

        assertEquals(JournalEntryStatus.DRAFT, draft.status());
        assertEquals(JournalEntryStatus.POSTED, posted.status());
        assertEquals(draft.id(), posted.id());
        assertEquals(draft.lines(), posted.lines());
    }

    @Test
    void restoresOnlyBalancedPersistedJournalEntriesAsPosted() {
        JournalEntry draft = balancedEntry("TX-1-RESTORE");

        JournalEntry restored = JournalEntry.restorePosted(
                draft.id(), draft.reference(), draft.description(), draft.createdAt(),
                draft.lines(), draft.reversalOf());

        assertEquals(JournalEntryStatus.POSTED, restored.status());
        assertEquals(draft.id(), restored.id());
        assertThrows(IllegalStateException.class, restored::post);
    }

    @Test
    void refusesToCreateAPostedCopyOfAnUnbalancedDraft() {
        JournalEntry draft = JournalEntry.draft(
                "TX-1-UNBALANCED-COPY", "Unbalanced",
                NOW, List.of(debit("10.00", USD), credit("9.00", USD)));

        assertThrows(IllegalStateException.class, draft::postedCopy);
        assertEquals(JournalEntryStatus.DRAFT, draft.status());
    }

    @Test
    void rejectsUnbalancedJournal() {
        JournalEntry entry = JournalEntry.draft("TX-2", "Incorrect deposit", NOW,
                List.of(debit("100.00", USD), credit("99.00", USD)));
        assertThrows(IllegalStateException.class, entry::post);
        assertEquals(JournalEntryStatus.DRAFT, entry.status());
    }

    @Test
    void rejectsSingleLineJournal() {
        JournalEntry entry = JournalEntry.draft("TX-3", "Single line", NOW,
                List.of(debit("10.00", USD)));
        assertThrows(IllegalStateException.class, entry::post);
    }

    @Test
    void rejectsJournalWithoutDebitOrCreditSide() {
        JournalEntry entry = JournalEntry.draft("TX-4", "Debit only", NOW,
                List.of(debit("10.00", USD), debit("10.00", USD)));
        assertThrows(IllegalStateException.class, entry::post);
    }

    @Test
    void balancesEachCurrencyIndependently() {
        JournalEntry entry = JournalEntry.draft("TX-5", "Multi-currency journal", NOW,
                List.of(debit("10.00", USD), credit("10.00", USD),
                        debit("20.00", EUR), credit("20.00", EUR)));
        assertDoesNotThrow(entry::post);
    }

    @Test
    void rejectsCurrencyImbalanceEvenWhenOverallNumericTotalsMatch() {
        JournalEntry entry = JournalEntry.draft("TX-6", "Cross currency mismatch", NOW,
                List.of(debit("10.00", USD), credit("10.00", EUR)));
        assertThrows(IllegalStateException.class, entry::post);
    }

    @Test
    void refusesToPostTwice() {
        JournalEntry entry = balancedEntry("TX-7");
        entry.post();
        assertThrows(IllegalStateException.class, entry::post);
    }

    @Test
    void reversesPostedEntryUsingOppositeSides() {
        JournalEntry original = balancedEntry("TX-8");
        original.post();
        JournalEntry reversal = original.reverse("TX-8-REV", NOW.plusSeconds(1));

        assertEquals(JournalEntryStatus.POSTED, reversal.status());
        assertEquals(original.id(), reversal.reversalOf());
        assertEquals(EntrySide.CREDIT, reversal.lines().get(0).side());
        assertEquals(EntrySide.DEBIT, reversal.lines().get(1).side());
        assertEquals(new BigDecimal("100.00"), reversal.lines().get(0).amount().value());
    }

    @Test
    void cannotReverseDraftEntry() {
        JournalEntry entry = balancedEntry("TX-9");
        assertThrows(IllegalStateException.class,
                () -> entry.reverse("TX-9-REV", NOW.plusSeconds(1)));
    }

    @Test
    void cannotReverseAReversalEntry() {
        JournalEntry original = balancedEntry("TX-9A");
        original.post();
        JournalEntry reversal = original.reverse("TX-9A-REV", NOW.plusSeconds(1));
        assertThrows(IllegalStateException.class,
                () -> reversal.reverse("TX-9A-REV-REV", NOW.plusSeconds(2)));
    }

    @Test
    void postedLinesCannotBeChangedThroughReturnedList() {
        JournalEntry entry = balancedEntry("TX-10");
        entry.post();
        assertThrows(UnsupportedOperationException.class,
                () -> entry.lines().add(debit("1.00", USD)));
    }

    @Test
    void rejectsZeroLedgerAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new LedgerAmount(BigDecimal.ZERO, USD));
    }

    @Test
    void rejectsNegativeLedgerAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new LedgerAmount(new BigDecimal("-1.00"), USD));
    }

    @Test
    void rejectsExcessCurrencyPrecision() {
        assertThrows(IllegalArgumentException.class,
                () -> new LedgerAmount(new BigDecimal("1.001"), USD));
    }

    @Test
    void allowsTrailingZerosWithinCurrencyPrecision() {
        assertDoesNotThrow(() -> new LedgerAmount(new BigDecimal("1.2300"), USD));
    }

    @Test
    void rejectsBlankReference() {
        assertThrows(IllegalArgumentException.class,
                () -> JournalEntry.draft(" ", "Deposit", NOW,
                        List.of(debit("1.00", USD), credit("1.00", USD))));
    }

    @Test
    void enforcesReferenceAndDescriptionStorageLimits() {
        List<JournalLine> lines = List.of(debit("1.00", USD), credit("1.00", USD));

        assertThrows(IllegalArgumentException.class,
                () -> JournalEntry.draft("R".repeat(129), "Deposit", NOW, lines));
        assertThrows(IllegalArgumentException.class,
                () -> JournalEntry.draft("TX-LIMIT", "D".repeat(513), NOW, lines));
    }

    private JournalEntry balancedEntry(String reference) {
        return JournalEntry.draft(reference, "Test journal", NOW,
                List.of(debit("100.00", USD), credit("100.00", USD)));
    }
}
