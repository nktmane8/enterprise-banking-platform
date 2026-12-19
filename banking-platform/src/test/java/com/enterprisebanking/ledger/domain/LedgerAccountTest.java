package com.enterprisebanking.ledger.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LedgerAccountTest {
    private static final Instant OPENED_AT = Instant.parse("2026-12-19T09:00:00Z");
    private static final LedgerId LEDGER =
            new LedgerId(UUID.fromString("20000000-0000-0000-0000-000000000001"));
    private static final LedgerAccountId ID =
            new LedgerAccountId(UUID.fromString("30000000-0000-0000-0000-000000000001"));

    @Test
    void assetAndExpenseAccountsHaveDebitNormalBalance() {
        assertEquals(EntrySide.DEBIT, open(LedgerAccountCategory.ASSET).normalBalance());
        assertEquals(EntrySide.DEBIT, open(LedgerAccountCategory.EXPENSE).normalBalance());
    }

    @Test
    void liabilityEquityAndIncomeAccountsHaveCreditNormalBalance() {
        assertEquals(EntrySide.CREDIT, open(LedgerAccountCategory.LIABILITY).normalBalance());
        assertEquals(EntrySide.CREDIT, open(LedgerAccountCategory.EQUITY).normalBalance());
        assertEquals(EntrySide.CREDIT, open(LedgerAccountCategory.INCOME).normalBalance());
    }

    @Test
    void normalizesAccountCodeAndName() {
        LedgerAccount account = LedgerAccount.open(
                LEDGER, ID, "  cash-001 ", "  Cash at bank  ", LedgerAccountCategory.ASSET, OPENED_AT);

        assertEquals("CASH-001", account.code());
        assertEquals("Cash at bank", account.name());
    }

    @Test
    void rejectsNullIdentity() {
        assertThrows(NullPointerException.class, () -> LedgerAccount.open(
                LEDGER, null, "CASH-001", "Cash", LedgerAccountCategory.ASSET, OPENED_AT));
        assertThrows(NullPointerException.class, () -> LedgerAccount.open(
                null, ID, "CASH-001", "Cash", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsBlankAccountCode() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "  ", "Cash", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsInvalidAccountCodeCharacters() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH/001", "Cash", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsAccountCodeLongerThan32Characters() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "A".repeat(33), "Cash", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsBlankAccountName() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH-001", " ", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsAccountNameLongerThan120Characters() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH-001", "A".repeat(121), LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsNullCategoryAndOpeningTime() {
        assertThrows(NullPointerException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH-001", "Cash", null, OPENED_AT));
        assertThrows(NullPointerException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH-001", "Cash", LedgerAccountCategory.ASSET, null));
    }

    @Test
    void newlyOpenedAccountCanAcceptPostings() {
        LedgerAccount account = open(LedgerAccountCategory.ASSET);

        assertEquals(LedgerAccountStatus.ACTIVE, account.status());
        assertNull(account.closedAt());
        assertDoesNotThrow(account::assertPostingAllowed);
    }

    @Test
    void closingAccountReturnsClosedCopyAndPreservesOriginal() {
        LedgerAccount active = open(LedgerAccountCategory.ASSET);
        Instant closedAt = OPENED_AT.plusSeconds(60);

        LedgerAccount closed = active.close(closedAt);

        assertEquals(LedgerAccountStatus.ACTIVE, active.status());
        assertEquals(LedgerAccountStatus.CLOSED, closed.status());
        assertEquals(closedAt, closed.closedAt());
        assertDoesNotThrow(active::assertPostingAllowed);
        assertThrows(IllegalStateException.class, closed::assertPostingAllowed);
    }

    @Test
    void cannotCloseAccountBeforeItWasOpened() {
        LedgerAccount account = open(LedgerAccountCategory.ASSET);

        assertThrows(IllegalArgumentException.class,
                () -> account.close(OPENED_AT.minusSeconds(1)));
    }

    @Test
    void cannotCloseAlreadyClosedAccount() {
        LedgerAccount closed = open(LedgerAccountCategory.ASSET).close(OPENED_AT.plusSeconds(1));

        assertThrows(IllegalStateException.class,
                () -> closed.close(OPENED_AT.plusSeconds(2)));
    }

    @Test
    void rejectsControlCharactersInAccountName() {
        assertThrows(IllegalArgumentException.class, () -> LedgerAccount.open(
                LEDGER, ID, "CASH-001", "Cash\nInjected", LedgerAccountCategory.ASSET, OPENED_AT));
    }

    @Test
    void rejectsNullClosingTimestamp() {
        LedgerAccount account = open(LedgerAccountCategory.ASSET);

        assertThrows(NullPointerException.class, () -> account.close(null));
    }

    @Test
    void allowsClosingAtTheOpeningInstant() {
        LedgerAccount account = open(LedgerAccountCategory.ASSET);

        LedgerAccount closed = account.close(OPENED_AT);

        assertEquals(LedgerAccountStatus.CLOSED, closed.status());
        assertEquals(OPENED_AT, closed.closedAt());
    }

    private static LedgerAccount open(LedgerAccountCategory category) {
        return LedgerAccount.open(LEDGER, ID, "CASH-001", "Cash at bank", category, OPENED_AT);
    }
}
