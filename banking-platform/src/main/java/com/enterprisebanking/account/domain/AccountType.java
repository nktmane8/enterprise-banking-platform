package com.enterprisebanking.account.domain;

/**
 * Initial account product types. Product-specific rules belong in policies,
 * not in callers that inspect enum names.
 */
public enum AccountType {
    SAVINGS,
    CURRENT
}
