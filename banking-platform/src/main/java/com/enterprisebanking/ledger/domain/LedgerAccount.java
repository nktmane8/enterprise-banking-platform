package com.enterprisebanking.ledger.domain;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable chart-of-accounts entry.
 *
 * The account category determines its normal balance. Closing an account
 * returns a new instance; posting workflows must call assertPostingAllowed()
 * before accepting journal lines for the account.
 */
public final class LedgerAccount {
    private static final int MAX_CODE_LENGTH = 32;
    private static final int MAX_NAME_LENGTH = 120;
    private static final String CODE_PATTERN = "[A-Z0-9][A-Z0-9._-]{0,31}";

    private final LedgerId ledgerId;
    private final LedgerAccountId id;
    private final String code;
    private final String name;
    private final LedgerAccountCategory category;
    private final LedgerAccountStatus status;
    private final Instant openedAt;
    private final Instant closedAt;

    private LedgerAccount(
            LedgerId ledgerId,
            LedgerAccountId id,
            String code,
            String name,
            LedgerAccountCategory category,
            LedgerAccountStatus status,
            Instant openedAt,
            Instant closedAt) {
        this.ledgerId = Objects.requireNonNull(ledgerId, "ledger id must not be null");
        this.id = Objects.requireNonNull(id, "ledger account id must not be null");
        this.code = normalizeCode(code);
        this.name = normalizeName(name);
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.openedAt = Objects.requireNonNull(openedAt, "openedAt must not be null");
        this.closedAt = closedAt;
        if (status == LedgerAccountStatus.ACTIVE && closedAt != null) {
            throw new IllegalArgumentException("An active ledger account cannot have a closedAt timestamp");
        }
        if (status == LedgerAccountStatus.CLOSED) {
            Objects.requireNonNull(closedAt, "closedAt must not be null");
            if (closedAt.isBefore(openedAt)) {
                throw new IllegalArgumentException("closedAt must not be before openedAt");
            }
        }
    }

    public static LedgerAccount open(
            LedgerId ledgerId,
            LedgerAccountId id,
            String code,
            String name,
            LedgerAccountCategory category,
            Instant openedAt) {
        return new LedgerAccount(
                ledgerId, id, code, name, category, LedgerAccountStatus.ACTIVE, openedAt, null);
    }

    public LedgerAccount close(Instant closedAt) {
        if (status != LedgerAccountStatus.ACTIVE) {
            throw new IllegalStateException("Only an active ledger account can be closed");
        }
        return new LedgerAccount(
                ledgerId, id, code, name, category, LedgerAccountStatus.CLOSED, openedAt,
                Objects.requireNonNull(closedAt, "closedAt must not be null"));
    }

    public void assertPostingAllowed() {
        if (status != LedgerAccountStatus.ACTIVE) {
            throw new IllegalStateException("A closed ledger account cannot accept new postings");
        }
    }

    public EntrySide normalBalance() {
        return category.normalBalance();
    }

    private static String normalizeCode(String value) {
        Objects.requireNonNull(value, "account code must not be null");
        String normalized = value.strip().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > MAX_CODE_LENGTH
                || !normalized.matches(CODE_PATTERN)) {
            throw new IllegalArgumentException(
                    "Account code must be 1-32 characters: letters, digits, dot, underscore or hyphen");
        }
        return normalized;
    }

    private static String normalizeName(String value) {
        Objects.requireNonNull(value, "account name must not be null");
        String normalized = value.strip();
        if (normalized.isEmpty() || normalized.length() > MAX_NAME_LENGTH
                || normalized.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    "Account name must contain 1-120 characters and no control characters");
        }
        return normalized;
    }

    public LedgerId ledgerId() { return ledgerId; }
    public LedgerAccountId id() { return id; }
    public String code() { return code; }
    public String name() { return name; }
    public LedgerAccountCategory category() { return category; }
    public LedgerAccountStatus status() { return status; }
    public Instant openedAt() { return openedAt; }
    public Instant closedAt() { return closedAt; }
}
