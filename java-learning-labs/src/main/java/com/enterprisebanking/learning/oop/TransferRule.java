package com.enterprisebanking.learning.oop;

import java.math.BigDecimal;

/**
 * A replaceable policy in the synthetic transfer-precheck learning exercise.
 */
@FunctionalInterface
public interface TransferRule {

    void validate(BigDecimal amount);
}
