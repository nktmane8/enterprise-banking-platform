# Lesson 13 — Optional and Null-Safety (Java 17)

## Why this matters

A missing customer reference is a normal business outcome; it is not necessarily an exceptional system failure. Returning `null` forces every caller to remember a convention and creates a risk of accidental `NullPointerException`. Returning `Optional<T>` makes the possibility of absence visible in the method signature.

The example uses synthetic customer references only. It is a learning exercise, not a production identity or customer-data implementation.

## What Optional represents

`Optional<T>` is a value-based container that contains either one non-null value or no value. It is primarily intended as a method return type when the result may be absent.

- `Optional.of(value)` requires a non-null value and throws immediately otherwise.
- `Optional.ofNullable(value)` converts a possibly-null value into present or empty.
- `Optional.empty()` represents absence.
- `map` transforms a present value and wraps a non-null result.
- `flatMap` is used when the mapping function already returns an Optional; it avoids nested `Optional<Optional<T>>`.
- `filter` keeps a present value only when the predicate matches.
- `orElse` evaluates its fallback argument before the call.
- `orElseGet` evaluates a supplier only when the Optional is empty.
- `orElseThrow` returns the value or throws the supplied exception.

Do not call `get()` without first proving presence. Prefer a meaningful `orElseThrow`, `ifPresent`, `map`, `filter`, or a deliberate branch using `isPresent`/ `isEmpty`.

## Where it appears in this repository

The isolated Java 17 lab is under `java-learning-labs`. The example `CustomerReferenceLookup.find` returns an Optional because a lookup can legitimately have no match. It normalizes nullable input with `ofNullable`, `map`, and `filter`, then returns the result of `findFirst()`.

## Implementation

~~~java
Optional<CustomerReference> match =
        CustomerReferenceLookup.find(references, "CORE", "CUST-1001");

CustomerReference reference = match.orElseThrow(
        () -> new IllegalArgumentException("Customer reference not found"));
~~~

The caller chooses the policy for absence. A display screen might show an empty state; a command that requires the reference might translate absence into a domain-specific not-found result. Do not turn every empty Optional into an exception.

## Null-safety boundaries

- Validate required method arguments at the boundary with `Objects.requireNonNull` or explicit domain validation.
- Use Optional for an optional return value, not as a replacement for every nullable variable.
- Do not use Optional for entity fields, DTO fields, method parameters, or collection elements by default; these often complicate serialization, persistence and APIs.
- Do not return `null` from an Optional-returning method.
- Avoid `Optional.ofNullable(...).get()`; it only hides the original null problem.
- Avoid deeply nested Optional chains that make control flow harder to understand.
- An Optional itself must not be null.

## Failure and performance considerations

Optional is a small API abstraction, not a substitute for validation or a full error model. Use exceptions for exceptional failures, and use an empty Optional for expected absence. Do not use Optional to swallow database outages, authorization failures, malformed data or timeouts as though they were ordinary not-found results.

For hot, allocation-sensitive loops, measure before introducing Optional wrappers into every internal operation. Keep APIs clear first; use profiling evidence for performance changes.

## Tests

Run the isolated Java 17 lab:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

The tests cover a successful match, no match, null/blank search values, a null collection, and mapping/filtering. The repository CI also compiles the banking application and runs its test gates; this lesson's lab does not require PostgreSQL or Kafka.

## Practice

1. Add a lookup that returns `Optional<CustomerReference>` for a reference value and issuer.
2. Use `map` to extract the value and `filter` to enforce a simple rule.
3. Write one caller that displays a not-found message and another that throws a domain-appropriate exception.
4. Explain why `orElseGet` is preferable when the fallback is expensive.
5. Explain why Optional is usually a poor choice for JPA entity fields and JSON request properties.

**Completion criteria:** you can explain expected absence versus exceptional failure, implement an Optional-returning API, choose a safe terminal operation, and test both present and empty paths.

## Senior interview discussion

A senior developer should describe Optional as an API-level signal for expected absence, not as a universal null replacement. The important design decision is where absence is interpreted: repositories and lookup services can return Optional, while the application boundary decides whether to show an empty state or raise a domain-specific not-found error. A lead should also ensure that infrastructure failures remain distinguishable from absence, that serialization and persistence contracts stay explicit, and that performance claims are backed by measurement rather than assumptions.

**Follow-up:** Why can `orElse(expensiveCall())` behave differently from `orElseGet(this::expensiveCall)`? Because Java evaluates method arguments eagerly; the supplier passed to `orElseGet` is invoked only for an empty Optional.
