package com.enterprisebanking.transfer.domain;

import com.enterprisebanking.account.domain.TransferAmount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferDebitAuthorizationTest {
    private static final Currency INR = Currency.getInstance("INR");
    private static final Currency USD = Currency.getInstance("USD");
    private final TransferDebitAuthorization authorization = new TransferDebitAuthorization();

    @Test
    void authorizesWhenAvailableFundsExactlyMatchTransferAmount() {
        assertDoesNotThrow(() -> authorization.authorize(
                transferAmount("100.00", INR), availableFunds("100.00", INR)));
    }

    @Test
    void authorizesWhenAvailableFundsExceedTransferAmount() {
        assertDoesNotThrow(() -> authorization.authorize(
                transferAmount("99.99", INR), availableFunds("100.00", INR)));
    }

    @Test
    void rejectsTransferWhenAvailableFundsAreInsufficient() {
        assertThrows(InsufficientFundsException.class, () -> authorization.authorize(
                transferAmount("100.01", INR), availableFunds("100.00", INR)));
    }

    @Test
    void rejectsAnyPositiveTransferWhenAvailableFundsAreZero() {
        assertThrows(InsufficientFundsException.class, () -> authorization.authorize(
                transferAmount("0.01", INR), availableFunds("0.00", INR)));
    }

    @Test
    void rejectsCurrencyMismatchInsteadOfComparingUnlikeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> authorization.authorize(
                transferAmount("100.00", INR), availableFunds("100.00", USD)));
    }

    @Test
    void availableFundsCannotBeNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> availableFunds("-0.01", INR));
    }

    @Test
    void availableFundsMustRespectCurrencyPrecision() {
        assertThrows(IllegalArgumentException.class,
                () -> availableFunds("10.001", USD));
    }

    @Test
    void availableFundsMustFitMonetaryPersistencePrecision() {
        assertThrows(IllegalArgumentException.class,
                () -> availableFunds("1000000000000000.00", INR));
    }

    @Test
    void rejectsNullAuthorizationInputs() {
        assertThrows(NullPointerException.class,
                () -> authorization.authorize(null, availableFunds("10.00", INR)));
        assertThrows(NullPointerException.class,
                () -> authorization.authorize(transferAmount("1.00", INR), null));
    }

    private static TransferAmount transferAmount(String amount, Currency currency) {
        return new TransferAmount(new BigDecimal(amount), currency);
    }

    private static AvailableFunds availableFunds(String amount, Currency currency) {
        return new AvailableFunds(new BigDecimal(amount), currency);
    }
}
