# Java 17 — Records, Sealed Types and Pattern Matching

## Why this matters

Enterprise code frequently models immutable commands, events and outcomes. Plain classes can represent them, but they often require repetitive constructors, accessors, equality and type-dispatch code. Java 17 provides records, sealed classes/interfaces and pattern matching for `instanceof` to make these models more explicit.

The examples use synthetic payment data. They are isolated learning exercises, not production payment contracts.

## Records: concise value-based data carriers

A record declares its state in the header. The compiler provides a private final field for each component, a canonical constructor, accessors, `equals`, `hashCode` and `toString`.

~~~java
public record PaymentInstruction(
        String reference,
        BigDecimal amount,
        Currency currency,
        List<String> tags) {

    public PaymentInstruction {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        tags = List.copyOf(Objects.requireNonNull(tags, "tags must not be null"));
    }
}
~~~

A compact canonical constructor validates and normalizes components. Assigning to the constructor parameter (as with `tags`) changes the value assigned to the implicit field. Use an explicit canonical constructor when assignment or initialization needs more control.

### Important record semantics

- Records are implicitly final and extend `java.lang.Record`; they cannot extend another class.
- Component fields are final, but immutability is shallow. A record containing a mutable list can still expose mutation unless it copies the input and protects the accessor.
- Generated equality compares component values using their equality contracts. A record is not automatically a good domain key if one component has unsuitable equality semantics.
- Records are intended for transparent data carriers, not as a replacement for every entity or service.
- The generated `toString()` includes component values. Do not put secrets, credentials or sensitive personal data in record components if objects may be logged.
- Records can declare static members, instance methods and additional constructors, subject to record-specific restrictions.

## Sealed classes and interfaces: a controlled subtype set

A sealed type explicitly lists its permitted direct subtypes:

~~~java
public sealed interface PaymentOutcome
        permits AcceptedPayment, RejectedPayment, PendingPayment {
    String reference();
}
~~~

Each direct permitted subtype must be `final`, `sealed` or `non-sealed`. The three outcome records are implicitly final, so they satisfy the rule. A sealed hierarchy is useful when the domain has a deliberately bounded set of alternatives and callers should reason about those alternatives explicitly.

Do not seal a type merely to prevent extension by default. Sealing constrains extension and creates an evolution contract: adding a new permitted outcome may require callers to handle a new case.

## Pattern matching for instanceof (Java 17)

Java 17 supports type patterns with `instanceof`:

~~~java
if (outcome instanceof RejectedPayment rejected) {
    return rejected.reasonCode();
}
~~~

The runtime type check and cast are combined, and the pattern variable is available only where the compiler can prove the match. This removes repetitive casts and makes flow-scoped use safer.

**Version boundary:** pattern matching for `instanceof` is a final feature in Java 16 and is available in Java 17. Pattern matching for `switch` was still a preview feature in Java 17; this lesson does not rely on preview flags or Java 21 syntax. Java 17 switch expressions are final, but they are not the same as pattern matching for switch.

## Where the lab uses these features

- `PaymentInstruction` is a record with constructor validation and a defensive copy of its tags.
- `PaymentOutcome` is a sealed interface with accepted, rejected and pending record variants.
- `PaymentOutcomeFormatter` uses Java 17 `instanceof` patterns to format each permitted outcome.

The formatter includes a defensive unsupported-type guard. The hierarchy is closed at compile time within the permitted-subtype rules, but a later code change can add another permitted type; callers should be revisited when the hierarchy evolves.

## Failure scenarios and tests

Run the isolated Java 17 lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

The focused tests verify:

- Record value equality, matching hash codes and component accessors.
- Constructor validation for blank references, null components and non-positive amounts.
- Defensive copying of mutable input collections and an unmodifiable accessor result.
- Formatting of all permitted outcome variants.
- Rejection of null outcomes and invalid outcome component values.

A unit test can prove these local contracts. It does not prove that a database, payment provider or distributed workflow behaves correctly.

## Trade-offs and production guidance

Use records for immutable request/response values, event payloads and small domain values when their value semantics are appropriate. Prefer ordinary classes for mutable lifecycle entities, objects with identity independent of their fields, framework-managed objects requiring proxying, or types with complex invariants and behaviour.

Use sealed hierarchies for closed domain alternatives such as a finite result model. Keep them open when third parties or independent modules must add implementations. Consider module/package placement and permitted-subtype rules when evolving the hierarchy.

Defensive copying is still required for mutable components. Records do not make arrays, lists or maps immutable. Also consider generated `toString()` output before logging record instances.

## Senior-level design discussion

For a payment outcome, a sealed interface with explicit accepted, rejected and pending variants prevents callers from treating an unknown provider outcome as a rejection. The pending variant can preserve an `UNKNOWN`-style state for later reconciliation rather than encouraging a blind retry. A record is suitable for the immutable data carried by each outcome, while the orchestration service remains a normal class responsible for transitions and side effects.

When a new outcome is added, compilation and tests should identify call sites that need review. This is a useful correctness advantage, but it is also a compatibility cost for consumers that depend on the closed hierarchy. In Java 17, use `instanceof` patterns for type-specific handling; do not teach preview pattern-switch syntax as if it were final.

## Exercises

1. Add a `ReversedPayment` outcome and update the sealed permits clause and formatter.
2. Explain why a record containing `List<String>` is not deeply immutable without defensive copying.
3. Compare a record with a mutable JPA entity and explain why generated value equality may be inappropriate for entity identity.
4. Explain the Java 17 version boundary between `instanceof` patterns and pattern matching for `switch`.
5. Decide whether a payment-provider SDK should expose a sealed result hierarchy or an extensible interface. Defend the choice.

**Completion criteria:** implement a validated record, protect mutable components, model a finite outcome set with a sealed interface, use pattern matching for `instanceof`, and explain version and compatibility trade-offs.
