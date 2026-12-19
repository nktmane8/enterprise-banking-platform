# Lesson 01 — Money and Currency Precision

## Learning outcome

Explain why banking systems use `BigDecimal` rather than `double` for money, and implement a value object that rejects invalid transfer amounts.

## 1. Business problem: why does precision matter?

A transfer amount is not an approximate measurement. If a customer transfers 100.10, the system must preserve that decimal value exactly according to the currency's supported minor units.

Binary floating-point types such as `double` cannot represent many decimal fractions exactly. Small representation errors can accumulate and create reconciliation differences.

## 2. What should represent money?

- `BigDecimal`: decimal arithmetic with explicit precision and rounding.
- `Currency`: ISO currency metadata, including the default number of fraction digits.
- A domain value object: combines amount and currency and enforces business invariants at construction.

Do not silently round a transfer amount. Rounding policy is a business decision and should be explicit.

## 3. Where is this used?

The transfer, account, payment and ledger modules need consistent monetary rules. This first lesson introduces only the amount boundary; it does not implement a transfer or post a ledger entry.

## 4. Inspect the implementation

Open `banking-platform/src/main/java/com/enterprisebanking/account/domain/TransferAmount.java`.

The record enforces:
- amount and currency are not null;
- amount is strictly greater than zero;
- decimal precision does not exceed the currency's supported fraction digits;
- extra trailing zeros do not cause a false precision rejection.

Examples:
- USD 125.50 — valid.
- USD 10.001 — invalid.
- JPY 10.5 — invalid because JPY has zero default fraction digits.
- KWD 12.345 — valid because KWD supports three fraction digits.

## 5. Test the rules

Inspect `TransferAmountTest.java`. Tests cover valid values, zero, negative values, excessive precision, currencies with different scales and null inputs.

Run from the repository root:

```bash
mvn -f banking-platform/pom.xml test
```

## 6. Important production caveats

- Currency fraction digits are not a complete substitute for product-specific rules. Some payment rails and products impose additional limits.
- Do not use `double` or `float` for monetary values.
- Define rounding mode and rounding point explicitly for interest, FX, fees and tax calculations.
- Validate currency compatibility before adding or comparing amounts across currencies.
- A valid amount is not proof that an account has sufficient available balance.

## 7. Check your understanding

1. Why can `new BigDecimal(0.1)` be surprising, and why is `new BigDecimal("0.1")` safer?
2. Why should a transfer amount not be rounded automatically?
3. Why is currency part of the value object rather than a separate optional field?
4. Why does a valid amount not guarantee that a transfer is allowed?

## Senior interview follow-up

Design a money type for a multi-currency ledger. Explain precision, scale, rounding, currency compatibility, serialization, database mapping and how you would test invariants.

### Suggested answer

Use an immutable value containing `BigDecimal` and a required currency, constructed from decimal text or exact decimal input. Validate positivity and permitted scale without silent rounding; make rounding mode and point explicit for operations that require it. Reject arithmetic/comparison across currencies unless an explicit FX operation supplies the rate and policy. Serialize the decimal as a canonical string plus currency code, and persist it in a fixed-precision `NUMERIC` column rather than floating point. Test nulls, signs, scale (including trailing zeroes), supported currency precision, currency mismatch, serialization round trips and boundary values.

## Completion checklist

- [ ] Explain floating-point representation risk.
- [ ] Explain BigDecimal scale and rounding.
- [ ] Read the TransferAmount implementation.
- [ ] Run all unit tests and record the actual result.
- [ ] Explain the production caveats without confusing amount validation with balance validation.
