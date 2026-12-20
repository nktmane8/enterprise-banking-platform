# Lesson 13 — Optional and Null-Safety (Java 17)

## Why this matters

A missing customer reference is a normal business outcome, not necessarily a system failure. Returning `null` makes every caller remember an undocumented convention and risks accidental `NullPointerException`. Returning `Optional<T>` makes expected absence visible in the method signature.

All examples use synthetic data. This is a learning exercise, not a production identity implementation.

## What Optional represents

`Optional<T>` is a value-based container holding either one non-null value or no value. It is primarily intended as a return type when a result may be absent.

- `Optional.of(value)` rejects null immediately.
- `Optional.ofNullable(value)` converts a possibly-null value into present or empty.
- `Optional.empty()` represents absence.
- `map` transforms a present value; `flatMap` avoids nested Optional values.
- `filter` retains a present value only when its predicate matches.
- `orElse` evaluates its fallback argument eagerly.
- `orElseGet` invokes its supplier only when empty.
- `orElseThrow` returns the value or throws a chosen exception.

Avoid calling `get()` without a proven presence condition. Prefer a meaningful terminal operation or deliberate branch.

## Where it appears in this repository

The isolated Java 17 lab contains `CustomerReferenceLookup.find`. It returns an Optional because a lookup can legitimately have no match. It uses `ofNullable`, `map`, `filter`, and the Optional returned by `findFirst()`.

## Example

~~~java
Optional<CustomerReference> match =
        CustomerReferenceLookup.find(references, "CORE", "CUST-1001");

CustomerReference reference = match.orElseThrow(
        () -> new IllegalArgumentException("Customer reference not found"));
~~~

The caller chooses what absence means. A screen may show an empty state; a command requiring the reference may translate absence into a domain-specific not-found result. Do not turn every empty Optional into an exception.

## Null-safety guidelines

- Validate required arguments at the boundary with `Objects.requireNonNull` or domain validation.
- Use Optional for optional return values, not as a replacement for every nullable local variable.
- Avoid Optional for entity fields, DTO fields, method parameters and collection elements by default; these complicate persistence, serialization and API contracts.
- Never return null from an Optional-returning method.
- An Optional reference itself must not be null.
- Do not use Optional to hide database outages, authorization failures, malformed data or timeouts as ordinary not-found results.

## Failure and performance

Use empty Optional for expected absence and exceptions for exceptional failures. Optional is not a general error model. In allocation-sensitive hot paths, measure before adding wrappers to every internal operation; optimize based on profiling evidence.

## Tests

Run:

~~~bash
mvn -f java-learning-labs/pom.xml clean verify
~~~

Tests cover a match, no match, null/blank search values, a null collection, and map/filter composition. The lab is isolated from PostgreSQL and Kafka.

## Practice

1. Add a lookup returning `Optional<CustomerReference>`.
2. Use `map` to extract the value and `filter` to enforce a rule.
3. Write one caller that displays a not-found message and one that throws a domain-specific exception.
4. Explain why `orElseGet` is preferable when fallback construction is expensive.
5. Explain why Optional is usually a poor choice for JPA entity fields and JSON request properties.

**Completion criteria:** explain expected absence versus exceptional failure, implement an Optional-returning API, choose a safe terminal operation, and test present and empty paths.

## Senior interview discussion

Optional is an API-level signal for expected absence, not a universal null replacement. The design decision is where absence is interpreted: lookup services may return Optional, while the application boundary decides whether to show an empty state or raise a domain-specific not-found error. Infrastructure failures must remain distinguishable from absence. A lead should keep serialization and persistence contracts explicit and base performance claims on measurement.

**Follow-up:** Why can `orElse(expensiveCall())` behave differently from `orElseGet(this::expensiveCall)`? Java evaluates method arguments eagerly; the supplier passed to `orElseGet` runs only when the Optional is empty.
