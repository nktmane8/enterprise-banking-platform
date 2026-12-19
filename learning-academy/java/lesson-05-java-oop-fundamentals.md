# Java 17 Topic 1.1 — Object-Oriented Programming

This lesson covers classes, objects, encapsulation, abstraction, polymorphism and composition. It does not cover collections, exceptions or newer Java language features.

## Concept

1. A class defines a type; an object is one instance with its own identity and state.
2. Encapsulation keeps state private and exposes operations that protect business rules.
3. Abstraction gives callers a small contract without exposing implementation details.
4. Polymorphism lets different implementations satisfy the same contract.
5. Composition builds behavior from collaborators; prefer it to inheritance for replaceable policies.

## Internals

1. An instance stores its own fields; instance methods operate on that instance.
2. An instance method call is dispatched using the receiver's runtime class.
3. A field declared as an interface can hold any object that implements that interface.
4. An object uses composition when it keeps references to collaborators and delegates work to them.
5. An abstract class can hold state and shared implementation; Java classes have one direct superclass.

## Banking use case in this repository

`BankAccount` encapsulates lifecycle changes and composes `AccountId`, `CustomerId`, account type and currency. It deliberately does not own a balance. `LedgerAccount` is immutable and returns a closed copy instead of changing its state. A transfer workflow can compose validation policies, but a precheck alone must never authorize a debit or replace the transactional ledger workflow.

## Code — composed transfer prechecks

This Java 17 example composes policies behind an interface. It validates a single transfer amount only; it does not move money or replace idempotency, account authorization, concurrency control or ledger posting.

`TransferRule.java`

```java
package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.TransferAmount;

@FunctionalInterface
public interface TransferRule {
    void validate(TransferAmount amount);
}
```

`TransferPrecheck.java`

```java
package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.TransferAmount;

import java.util.List;
import java.util.Objects;

public final class TransferPrecheck {
    private final List<TransferRule> rules;

    public TransferPrecheck(List<TransferRule> rules) {
        Objects.requireNonNull(rules, "rules must not be null");
        this.rules = List.copyOf(rules);
        if (this.rules.isEmpty()) {
            throw new IllegalArgumentException("At least one transfer rule is required");
        }
    }

    public void validate(TransferAmount amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        for (TransferRule rule : rules) {
            rule.validate(amount);
        }
    }
}
```

The class owns a copied list of rule objects and delegates to them in order. A rule failure propagates; later rules do not run. In a real application, construct this service through dependency injection and implement each rule against authoritative data.

## Unit test — JUnit 5

```java
package com.enterprisebanking.transfer.application;

import com.enterprisebanking.account.domain.TransferAmount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferPrecheckTest {
    private static TransferAmount syntheticAmount() {
        return new TransferAmount(
                new BigDecimal("25.00"), Currency.getInstance("INR"));
    }

    @Test
    void runsComposedRulesInConfiguredOrder() {
        List<String> calls = new ArrayList<>();
        TransferPrecheck precheck = new TransferPrecheck(List.of(
                amount -> calls.add("ownership"),
                amount -> calls.add("single-transfer-limit")));

        precheck.validate(syntheticAmount());

        assertEquals(List.of("ownership", "single-transfer-limit"), calls);
    }

    @Test
    void stopsWhenARuleRejectsTheAmount() {
        AtomicBoolean laterRuleRan = new AtomicBoolean();
        TransferPrecheck precheck = new TransferPrecheck(List.of(
                amount -> {
                    throw new IllegalArgumentException("Synthetic policy rejection");
                },
                amount -> laterRuleRan.set(true)));

        assertThrows(IllegalArgumentException.class,
                () -> precheck.validate(syntheticAmount()));
        assertFalse(laterRuleRan.get());
    }

    @Test
    void rejectsAnEmptyRuleSet() {
        assertThrows(IllegalArgumentException.class,
                () -> new TransferPrecheck(List.of()));
    }
}
```

## Failure case

An empty rule list could accidentally allow every transfer, so construction fails closed. A rule rejection must not be swallowed, and this example must not be treated as a funds check: the authoritative balance and ledger must be protected by the real transaction.

## Trade-offs

- Composition makes policies replaceable and testable, but adds explicit wiring.
- An interface supports unrelated implementations; an abstract class is useful only when subclasses genuinely share state or a stable template.
- Inheritance can reduce duplication, but subclasses can weaken invariants; do not create a base class just to avoid a few repeated lines.

## Interview

**Two-minute answer:** Object-oriented programming groups state and behavior behind types. Encapsulation protects invariants by making state private and exposing meaningful operations. Abstraction defines what callers can ask without tying them to one implementation. Polymorphism allows different implementations to be used through the same contract. In this banking platform, `BankAccount` controls lifecycle transitions and does not duplicate the ledger's financial balance. For variable transfer checks, composition is safer than subclassing a large transfer service: a service owns a set of small rule collaborators and invokes each before the transactional posting workflow. Use an interface when implementations share a capability but not necessarily state. Use an abstract class only when they have real shared state or a stable common algorithm. Keep financial policy explicit, test each rule, and never let object design imply that a precheck alone makes a debit safe.

**Follow-ups with answers**

1. **Why prefer composition over inheritance here?** Transfer rules vary independently. Composing them avoids a subclass hierarchy that couples policy changes to transfer execution and can weaken inherited invariants.
2. **When would an abstract class be better than an interface?** When related implementations need shared instance state or a protected template algorithm. Use an interface when the requirement is a capability contract and implementations can be unrelated.
3. **How do you prevent a polymorphic rule from weakening financial safety?** Keep the contract narrow, fail closed on missing rules, test each implementation and execute authoritative balance checks plus ledger posting inside the concurrency-safe transaction.
