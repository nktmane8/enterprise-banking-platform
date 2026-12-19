package com.enterprisebanking.transfer.persistence;

import com.enterprisebanking.account.domain.AccountId;
import com.enterprisebanking.account.domain.AccountStatus;
import com.enterprisebanking.account.domain.AccountType;
import com.enterprisebanking.account.domain.TransferAmount;
import com.enterprisebanking.customer.domain.CustomerId;
import com.enterprisebanking.ledger.domain.LedgerAccountId;
import com.enterprisebanking.ledger.domain.LedgerAccountStatus;
import com.enterprisebanking.transfer.application.TransferAccountNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Repository
public class JdbcTransferAccountRepository {
    private static final RowMapper<TransferAccountSnapshot> ROW_MAPPER = (resultSet, rowNumber) ->
            new TransferAccountSnapshot(
                    new AccountId((UUID) resultSet.getObject("account_id")),
                    new CustomerId((UUID) resultSet.getObject("customer_id")),
                    AccountType.valueOf(resultSet.getString("account_type")),
                    Currency.getInstance(resultSet.getString("currency")),
                    AccountStatus.valueOf(resultSet.getString("account_status")),
                    new LedgerAccountId((UUID) resultSet.getObject("ledger_account_id")),
                    LedgerAccountStatus.valueOf(resultSet.getString("ledger_account_status")),
                    resultSet.getBigDecimal("available_balance"),
                    resultSet.getLong("version"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcTransferAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate must not be null");
    }

    /**
     * Locks both account and linked ledger-account rows in stable account-id order.
     * The locks serialize transfers touching either account and prevent account
     * freeze/close or ledger-account close from racing the authorization check.
     */
    public Map<UUID, TransferAccountSnapshot> lockForTransfer(
            AccountId sourceAccountId,
            AccountId destinationAccountId) {
        List<TransferAccountSnapshot> accounts = jdbcTemplate.query("""
                select ba.id as account_id,
                       ba.customer_id,
                       ba.account_type,
                       ba.currency,
                       ba.status as account_status,
                       ba.ledger_account_id,
                       la.status as ledger_account_status,
                       ba.available_balance,
                       ba.version
                from bank_account ba
                join ledger_account la on la.id = ba.ledger_account_id
                where ba.id in (?, ?)
                order by ba.id
                for update of ba, la
                """, ROW_MAPPER, sourceAccountId.value(), destinationAccountId.value());

        if (accounts.size() != 2) {
            throw new TransferAccountNotFoundException(
                    "Source or destination account does not exist");
        }
        Map<UUID, TransferAccountSnapshot> byId = new HashMap<>();
        for (TransferAccountSnapshot account : accounts) {
            byId.put(account.accountId().value(), account);
        }
        return Map.copyOf(byId);
    }

    public void debitAndCredit(
            TransferAccountSnapshot source,
            TransferAccountSnapshot destination,
            TransferAmount amount) {
        BigDecimal debit = source.availableBalance().subtract(amount.value());
        BigDecimal credit = destination.availableBalance().add(amount.value());

        int debited = jdbcTemplate.update("""
                update bank_account
                set available_balance = ?, version = version + 1
                where id = ? and version = ? and status = 'ACTIVE'
                  and available_balance >= ?
                """, debit, source.accountId().value(), source.version(), amount.value());
        if (debited != 1) {
            throw new com.enterprisebanking.transfer.application.InsufficientFundsException(
                    "Source account balance changed or is insufficient");
        }

        int credited = jdbcTemplate.update("""
                update bank_account
                set available_balance = ?, version = version + 1
                where id = ? and version = ? and status = 'ACTIVE'
                """, credit, destination.accountId().value(), destination.version());
        if (credited != 1) {
            throw new IllegalStateException(
                    "Destination account changed while the transfer locks were held");
        }
    }
}
