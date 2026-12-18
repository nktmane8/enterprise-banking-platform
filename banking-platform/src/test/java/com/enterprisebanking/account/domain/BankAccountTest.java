package com.enterprisebanking.account.domain;

import com.enterprisebanking.customer.domain.CustomerId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {

    private static final CustomerId CUSTOMER_ID = CustomerId.generate();
    private static final Instant OPENED_AT = Instant.parse("2026-01-01T10:15:30Z");
    private static final Currency INR = Currency.getInstance("INR");

    @Test
    void opensAnActiveAccountForTheCustomer() {
        BankAccount account = BankAccount.open(
                CUSTOMER_ID, AccountType.SAVINGS, INR, OPENED_AT);

        assertNotNull(account.id());
        assertEquals(CUSTOMER_ID, account.customerId());
        assertEquals(AccountType.SAVINGS, account.type());
        assertEquals(INR, account.currency());
        assertEquals(OPENED_AT, account.openedAt());
        assertEquals(AccountStatus.ACTIVE, account.status());
    }

    @Test
    void generatesDifferentIdsForDifferentAccounts() {
        BankAccount first = BankAccount.open(
                CUSTOMER_ID, AccountType.SAVINGS, INR, OPENED_AT);
        BankAccount second = BankAccount.open(
                CUSTOMER_ID, AccountType.CURRENT, INR, OPENED_AT);

        assertNotEquals(first.id(), second.id());
    }

    @Test
    void freezesAnActiveAccount() {
        BankAccount account = openSavingsAccount();

        account.freeze();

        assertEquals(AccountStatus.FROZEN, account.status());
    }

    @Test
    void reactivatesAFrozenAccount() {
        BankAccount account = openSavingsAccount();
        account.freeze();

        account.unfreeze();

        assertEquals(AccountStatus.ACTIVE, account.status());
    }

    @Test
    void rejectsFreezingAnAlreadyFrozenAccount() {
        BankAccount account = openSavingsAccount();
        account.freeze();

        assertThrows(IllegalStateException.class, account::freeze);
    }

    @Test
    void rejectsReactivatingAnActiveAccount() {
        BankAccount account = openSavingsAccount();

        assertThrows(IllegalStateException.class, account::unfreeze);
    }

    @Test
    void closesAnActiveAccount() {
        BankAccount account = openSavingsAccount();

        account.close();

        assertEquals(AccountStatus.CLOSED, account.status());
    }

    @Test
    void closesAFrozenAccount() {
        BankAccount account = openSavingsAccount();
        account.freeze();

        account.close();

        assertEquals(AccountStatus.CLOSED, account.status());
    }

    @Test
    void rejectsReactivatingAClosedAccount() {
        BankAccount account = openSavingsAccount();
        account.close();

        assertThrows(IllegalStateException.class, account::unfreeze);
    }

    @Test
    void rejectsFreezingAClosedAccount() {
        BankAccount account = openSavingsAccount();
        account.close();

        assertThrows(IllegalStateException.class, account::freeze);
    }

    @Test
    void rejectsClosingAnAlreadyClosedAccount() {
        BankAccount account = openSavingsAccount();
        account.close();

        assertThrows(IllegalStateException.class, account::close);
    }

    @Test
    void rejectsMissingAccountAttributes() {
        assertThrows(NullPointerException.class,
                () -> BankAccount.open(null, AccountType.SAVINGS, INR, OPENED_AT));
        assertThrows(NullPointerException.class,
                () -> BankAccount.open(CUSTOMER_ID, null, INR, OPENED_AT));
        assertThrows(NullPointerException.class,
                () -> BankAccount.open(CUSTOMER_ID, AccountType.SAVINGS, null, OPENED_AT));
        assertThrows(NullPointerException.class,
                () -> BankAccount.open(CUSTOMER_ID, AccountType.SAVINGS, INR, null));
    }

    private BankAccount openSavingsAccount() {
        return BankAccount.open(CUSTOMER_ID, AccountType.SAVINGS, INR, OPENED_AT);
    }
}
